package net.minecraft.client.resources.model;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.math.Transformation;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.BlockModelDefinition;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.block.model.multipart.MultiPart;
import net.minecraft.client.renderer.block.model.multipart.Selector;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ModelBakery {
    public static final Material FIRE_0;
    public static final Material FIRE_1;
    public static final Material LAVA_FLOW;
    public static final Material WATER_FLOW;
    public static final Material WATER_OVERLAY;
    public static final Material BANNER_BASE;
    public static final Material SHIELD_BASE;
    public static final Material NO_PATTERN_SHIELD;
    public static final int DESTROY_STAGE_COUNT = 10;
    public static final List<ResourceLocation> DESTROY_STAGES;
    public static final List<ResourceLocation> BREAKING_LOCATIONS;
    public static final List<RenderType> DESTROY_TYPES;
    static final int SINGLETON_MODEL_GROUP = -1;
    private static final int INVISIBLE_MODEL_GROUP = 0;
    private static final Logger LOGGER;
    private static final String BUILTIN_SLASH = "builtin/";
    private static final String BUILTIN_SLASH_GENERATED = "builtin/generated";
    private static final String BUILTIN_BLOCK_ENTITY = "builtin/entity";
    private static final String MISSING_MODEL_NAME = "missing";
    public static final ModelResourceLocation MISSING_MODEL_LOCATION;
    public static final FileToIdConverter BLOCKSTATE_LISTER;
    public static final FileToIdConverter MODEL_LISTER;
    @VisibleForTesting
    public static final String MISSING_MODEL_MESH;
    private static final Map<String, String> BUILTIN_MODELS;
    private static final Splitter COMMA_SPLITTER;
    private static final Splitter EQUAL_SPLITTER;
    public static final BlockModel GENERATION_MARKER;
    public static final BlockModel BLOCK_ENTITY_MARKER;
    private static final StateDefinition<Block, BlockState> ITEM_FRAME_FAKE_DEFINITION;
    static final ItemModelGenerator ITEM_MODEL_GENERATOR;
    private static final Map<ResourceLocation, StateDefinition<Block, BlockState>> STATIC_DEFINITIONS;
    private final BlockColors blockColors;
    private final Map<ResourceLocation, BlockModel> modelResources;
    private final Map<ResourceLocation, List<LoadedJson>> blockStateResources;
    private final Set<ResourceLocation> loadingStack = Sets.newHashSet();
    private final BlockModelDefinition.Context context = new BlockModelDefinition.Context();
    private final Map<ResourceLocation, UnbakedModel> unbakedCache = Maps.newHashMap();
    final Map<BakedCacheKey, BakedModel> bakedCache = Maps.newHashMap();
    private final Map<ResourceLocation, UnbakedModel> topLevelModels = Maps.newHashMap();
    private final Map<ResourceLocation, BakedModel> bakedTopLevelModels = Maps.newHashMap();
    private int nextModelGroup = 1;
    private final Object2IntMap<BlockState> modelGroups = (Object2IntMap)Util.make(new Object2IntOpenHashMap(), (object2IntOpenHashMap) -> {
        object2IntOpenHashMap.defaultReturnValue(-1);
    });

    public ModelBakery(BlockColors blockColors, ProfilerFiller profilerFiller, Map<ResourceLocation, BlockModel> map, Map<ResourceLocation, List<LoadedJson>> map2) {
        this.blockColors = blockColors;
        this.modelResources = map;
        this.blockStateResources = map2;
        profilerFiller.push("missing_model");

        try {
            this.unbakedCache.put(MISSING_MODEL_LOCATION, this.loadBlockModel(MISSING_MODEL_LOCATION));
            this.loadTopLevel(MISSING_MODEL_LOCATION);
        } catch (IOException var7) {
            LOGGER.error((String)"Error loading missing model, should never happen :(", (Throwable)var7);
            throw new RuntimeException(var7);
        }

        profilerFiller.popPush("static_definitions");
        STATIC_DEFINITIONS.forEach((resourceLocationx, stateDefinition) -> {
            stateDefinition.getPossibleStates().forEach((blockState) -> {
                this.loadTopLevel(BlockModelShaper.stateToModelLocation(resourceLocationx, blockState));
            });
        });
        profilerFiller.popPush("blocks");
        Iterator var5 = BuiltInRegistries.BLOCK.iterator();

        while(var5.hasNext()) {
            Block block = (Block)var5.next();
            block.getStateDefinition().getPossibleStates().forEach((blockState) -> {
                this.loadTopLevel(BlockModelShaper.stateToModelLocation(blockState));
            });
        }

        profilerFiller.popPush("items");
        var5 = BuiltInRegistries.ITEM.keySet().iterator();

        while(var5.hasNext()) {
            ResourceLocation resourceLocation = (ResourceLocation)var5.next();
            this.loadTopLevel(new ModelResourceLocation(resourceLocation, "inventory"));
        }

        profilerFiller.popPush("special");
        this.loadTopLevel(ItemRenderer.TRIDENT_IN_HAND_MODEL);
        this.loadTopLevel(ItemRenderer.SPYGLASS_IN_HAND_MODEL);
        this.topLevelModels.values().forEach((unbakedModel) -> {
            unbakedModel.resolveParents(this::getModel);
        });
        profilerFiller.pop();
    }

    public void bakeModels(BiFunction<ResourceLocation, Material, TextureAtlasSprite> biFunction) {
        this.topLevelModels.keySet().forEach((resourceLocation) -> {
            BakedModel bakedModel = null;

            try {
                bakedModel = (new ModelBakerImpl(biFunction, resourceLocation)).bake(resourceLocation, BlockModelRotation.X0_Y0);
            } catch (Exception var5) {
                LOGGER.warn((String)"Unable to bake model: '{}': {}", (Object)resourceLocation, (Object)var5);
            }

            if (bakedModel != null) {
                this.bakedTopLevelModels.put(resourceLocation, bakedModel);
            }

        });
    }

    private static Predicate<BlockState> predicate(StateDefinition<Block, BlockState> stateDefinition, String string) {
        Map<Property<?>, Comparable<?>> map = Maps.newHashMap();
        Iterator var3 = COMMA_SPLITTER.split(string).iterator();

        while(true) {
            while(true) {
                Iterator iterator;
                do {
                    if (!var3.hasNext()) {
                        Block block = (Block)stateDefinition.getOwner();
                        return (blockState) -> {
                            if (blockState != null && blockState.is(block)) {
                                Iterator var3 = map.entrySet().iterator();

                                Map.Entry entry;
                                do {
                                    if (!var3.hasNext()) {
                                        return true;
                                    }

                                    entry = (Map.Entry)var3.next();
                                } while(Objects.equals(blockState.getValue((Property)entry.getKey()), entry.getValue()));

                                return false;
                            } else {
                                return false;
                            }
                        };
                    }

                    String string2 = (String)var3.next();
                    iterator = EQUAL_SPLITTER.split(string2).iterator();
                } while(!iterator.hasNext());

                String string3 = (String)iterator.next();
                Property<?> property = stateDefinition.getProperty(string3);
                if (property != null && iterator.hasNext()) {
                    String string4 = (String)iterator.next();
                    Comparable<?> comparable = getValueHelper(property, string4);
                    if (comparable == null) {
                        throw new RuntimeException("Unknown value: '" + string4 + "' for blockstate property: '" + string3 + "' " + property.getPossibleValues());
                    }

                    map.put(property, comparable);
                } else if (!string3.isEmpty()) {
                    throw new RuntimeException("Unknown blockstate property: '" + string3 + "'");
                }
            }
        }
    }

    @Nullable
    static <T extends Comparable<T>> T getValueHelper(Property<T> property, String string) {
        return (Comparable)property.getValue(string).orElse((Object)null);
    }

    public UnbakedModel getModel(ResourceLocation resourceLocation) {
        if (this.unbakedCache.containsKey(resourceLocation)) {
            return (UnbakedModel)this.unbakedCache.get(resourceLocation);
        } else if (this.loadingStack.contains(resourceLocation)) {
            throw new IllegalStateException("Circular reference while loading " + resourceLocation);
        } else {
            this.loadingStack.add(resourceLocation);
            UnbakedModel unbakedModel = (UnbakedModel)this.unbakedCache.get(MISSING_MODEL_LOCATION);

            while(!this.loadingStack.isEmpty()) {
                ResourceLocation resourceLocation2 = (ResourceLocation)this.loadingStack.iterator().next();

                try {
                    if (!this.unbakedCache.containsKey(resourceLocation2)) {
                        this.loadModel(resourceLocation2);
                    }
                } catch (BlockStateDefinitionException var9) {
                    LOGGER.warn(var9.getMessage());
                    this.unbakedCache.put(resourceLocation2, unbakedModel);
                } catch (Exception var10) {
                    LOGGER.warn("Unable to load model: '{}' referenced from: {}: {}", resourceLocation2, resourceLocation, var10);
                    this.unbakedCache.put(resourceLocation2, unbakedModel);
                } finally {
                    this.loadingStack.remove(resourceLocation2);
                }
            }

            return (UnbakedModel)this.unbakedCache.getOrDefault(resourceLocation, unbakedModel);
        }
    }

    private void loadModel(ResourceLocation resourceLocation) throws Exception {
        if (!(resourceLocation instanceof ModelResourceLocation modelResourceLocation)) {
            this.cacheAndQueueDependencies(resourceLocation, this.loadBlockModel(resourceLocation));
        } else {
            ResourceLocation resourceLocation2;
            if (Objects.equals(modelResourceLocation.getVariant(), "inventory")) {
                resourceLocation2 = resourceLocation.withPrefix("item/");
                BlockModel blockModel = this.loadBlockModel(resourceLocation2);
                this.cacheAndQueueDependencies(modelResourceLocation, blockModel);
                this.unbakedCache.put(resourceLocation2, blockModel);
            } else {
                resourceLocation2 = new ResourceLocation(resourceLocation.getNamespace(), resourceLocation.getPath());
                StateDefinition<Block, BlockState> stateDefinition = (StateDefinition)Optional.ofNullable((StateDefinition)STATIC_DEFINITIONS.get(resourceLocation2)).orElseGet(() -> {
                    return ((Block)BuiltInRegistries.BLOCK.get(resourceLocation2)).getStateDefinition();
                });
                this.context.setDefinition(stateDefinition);
                List<Property<?>> list = ImmutableList.copyOf((Collection)this.blockColors.getColoringProperties((Block)stateDefinition.getOwner()));
                ImmutableList<BlockState> immutableList = stateDefinition.getPossibleStates();
                Map<ModelResourceLocation, BlockState> map = Maps.newHashMap();
                immutableList.forEach((blockState) -> {
                    map.put(BlockModelShaper.stateToModelLocation(resourceLocation2, blockState), blockState);
                });
                Map<BlockState, Pair<UnbakedModel, Supplier<ModelGroupKey>>> map2 = Maps.newHashMap();
                ResourceLocation resourceLocation4 = BLOCKSTATE_LISTER.idToFile(resourceLocation);
                UnbakedModel unbakedModel = (UnbakedModel)this.unbakedCache.get(MISSING_MODEL_LOCATION);
                ModelGroupKey modelGroupKey = new ModelGroupKey(ImmutableList.of(unbakedModel), ImmutableList.of());
                Pair pair = Pair.of(unbakedModel, () -> {
                    return modelGroupKey;
                });
                boolean var24 = false;

                try {
                    var24 = true;
                    List<Pair<String, BlockModelDefinition>> list2 = ((List)this.blockStateResources.getOrDefault(resourceLocation4, List.of())).stream().map((loadedJson) -> {
                        try {
                            return Pair.of(loadedJson.source, BlockModelDefinition.fromJsonElement(this.context, loadedJson.data));
                        } catch (Exception var4) {
                            throw new BlockStateDefinitionException(String.format(Locale.ROOT, "Exception loading blockstate definition: '%s' in resourcepack: '%s': %s", resourceLocation4, loadedJson.source, var4.getMessage()));
                        }
                    }).toList();
                    Iterator var14 = list2.iterator();

                    while(true) {
                        if (!var14.hasNext()) {
                            var24 = false;
                            break;
                        }

                        Pair<String, BlockModelDefinition> pair2 = (Pair)var14.next();
                        BlockModelDefinition blockModelDefinition = (BlockModelDefinition)pair2.getSecond();
                        Map<BlockState, Pair<UnbakedModel, Supplier<ModelGroupKey>>> map3 = Maps.newIdentityHashMap();
                        MultiPart multiPart2;
                        if (blockModelDefinition.isMultiPart()) {
                            multiPart2 = blockModelDefinition.getMultiPart();
                            immutableList.forEach((blockState) -> {
                                map3.put(blockState, Pair.of(multiPart2, () -> {
                                    return ModelBakery.ModelGroupKey.create(blockState, (MultiPart)multiPart2, list);
                                }));
                            });
                        } else {
                            multiPart2 = null;
                        }

                        blockModelDefinition.getVariants().forEach((string, multiVariant) -> {
                            try {
                                immutableList.stream().filter(predicate(stateDefinition, string)).forEach((blockState) -> {
                                    Pair<UnbakedModel, Supplier<ModelGroupKey>> pair2 = (Pair)map3.put(blockState, Pair.of(multiVariant, () -> {
                                        return ModelBakery.ModelGroupKey.create(blockState, (UnbakedModel)multiVariant, list);
                                    }));
                                    if (pair2 != null && pair2.getFirst() != multiPart2) {
                                        map3.put(blockState, pair);
                                        Optional var10002 = blockModelDefinition.getVariants().entrySet().stream().filter((entry) -> {
                                            return entry.getValue() == pair2.getFirst();
                                        }).findFirst();
                                        throw new RuntimeException("Overlapping definition with: " + (String)((Map.Entry)var10002.get()).getKey());
                                    }
                                });
                            } catch (Exception var12) {
                                LOGGER.warn("Exception loading blockstate definition: '{}' in resourcepack: '{}' for variant: '{}': {}", resourceLocation4, pair2.getFirst(), string, var12.getMessage());
                            }

                        });
                        map2.putAll(map3);
                    }
                } catch (BlockStateDefinitionException var25) {
                    throw var25;
                } catch (Exception var26) {
                    throw new BlockStateDefinitionException(String.format(Locale.ROOT, "Exception loading blockstate definition: '%s': %s", resourceLocation4, var26));
                } finally {
                    if (var24) {
                        HashMap map5 = Maps.newHashMap();
                        map.forEach((modelResourceLocationx, blockState) -> {
                            Pair<UnbakedModel, Supplier<ModelGroupKey>> pair2 = (Pair)map2.get(blockState);
                            if (pair2 == null) {
                                LOGGER.warn((String)"Exception loading blockstate definition: '{}' missing model for variant: '{}'", (Object)resourceLocation4, (Object)modelResourceLocationx);
                                pair2 = pair;
                            }

                            this.cacheAndQueueDependencies(modelResourceLocationx, (UnbakedModel)pair2.getFirst());

                            try {
                                ModelGroupKey modelGroupKey = (ModelGroupKey)((Supplier)pair2.getSecond()).get();
                                ((Set)map4.computeIfAbsent(modelGroupKey, (modelGroupKeyx) -> {
                                    return Sets.newIdentityHashSet();
                                })).add(blockState);
                            } catch (Exception var9) {
                                LOGGER.warn((String)"Exception evaluating model definition: '{}'", (Object)modelResourceLocationx, (Object)var9);
                            }

                        });
                        map5.forEach((modelGroupKeyx, set) -> {
                            Iterator<BlockState> iterator = set.iterator();

                            while(iterator.hasNext()) {
                                BlockState blockState = (BlockState)iterator.next();
                                if (blockState.getRenderShape() != RenderShape.MODEL) {
                                    iterator.remove();
                                    this.modelGroups.put(blockState, 0);
                                }
                            }

                            if (set.size() > 1) {
                                this.registerModelGroup(set);
                            }

                        });
                    }
                }

                Map<ModelGroupKey, Set<BlockState>> map4 = Maps.newHashMap();
                map.forEach((modelResourceLocationx, blockState) -> {
                    Pair<UnbakedModel, Supplier<ModelGroupKey>> pair2 = (Pair)map2.get(blockState);
                    if (pair2 == null) {
                        LOGGER.warn((String)"Exception loading blockstate definition: '{}' missing model for variant: '{}'", (Object)resourceLocation4, (Object)modelResourceLocationx);
                        pair2 = pair;
                    }

                    this.cacheAndQueueDependencies(modelResourceLocationx, (UnbakedModel)pair2.getFirst());

                    try {
                        ModelGroupKey modelGroupKey = (ModelGroupKey)((Supplier)pair2.getSecond()).get();
                        ((Set)map4.computeIfAbsent(modelGroupKey, (modelGroupKeyx) -> {
                            return Sets.newIdentityHashSet();
                        })).add(blockState);
                    } catch (Exception var9) {
                        LOGGER.warn((String)"Exception evaluating model definition: '{}'", (Object)modelResourceLocationx, (Object)var9);
                    }

                });
                map4.forEach((modelGroupKeyx, set) -> {
                    Iterator<BlockState> iterator = set.iterator();

                    while(iterator.hasNext()) {
                        BlockState blockState = (BlockState)iterator.next();
                        if (blockState.getRenderShape() != RenderShape.MODEL) {
                            iterator.remove();
                            this.modelGroups.put(blockState, 0);
                        }
                    }

                    if (set.size() > 1) {
                        this.registerModelGroup(set);
                    }

                });
            }

        }
    }

    private void cacheAndQueueDependencies(ResourceLocation resourceLocation, UnbakedModel unbakedModel) {
        this.unbakedCache.put(resourceLocation, unbakedModel);
        this.loadingStack.addAll(unbakedModel.getDependencies());
    }

    private void loadTopLevel(ModelResourceLocation modelResourceLocation) {
        UnbakedModel unbakedModel = this.getModel(modelResourceLocation);
        this.unbakedCache.put(modelResourceLocation, unbakedModel);
        this.topLevelModels.put(modelResourceLocation, unbakedModel);
    }

    private void registerModelGroup(Iterable<BlockState> iterable) {
        int i = this.nextModelGroup++;
        iterable.forEach((blockState) -> {
            this.modelGroups.put(blockState, i);
        });
    }

    private BlockModel loadBlockModel(ResourceLocation resourceLocation) throws IOException {
        String string = resourceLocation.getPath();
        if ("builtin/generated".equals(string)) {
            return GENERATION_MARKER;
        } else if ("builtin/entity".equals(string)) {
            return BLOCK_ENTITY_MARKER;
        } else if (string.startsWith("builtin/")) {
            String string2 = string.substring("builtin/".length());
            String string3 = (String)BUILTIN_MODELS.get(string2);
            if (string3 == null) {
                throw new FileNotFoundException(resourceLocation.toString());
            } else {
                Reader reader = new StringReader(string3);
                BlockModel blockModel = BlockModel.fromStream(reader);
                blockModel.name = resourceLocation.toString();
                return blockModel;
            }
        } else {
            ResourceLocation resourceLocation2 = MODEL_LISTER.idToFile(resourceLocation);
            BlockModel blockModel2 = (BlockModel)this.modelResources.get(resourceLocation2);
            if (blockModel2 == null) {
                throw new FileNotFoundException(resourceLocation2.toString());
            } else {
                blockModel2.name = resourceLocation.toString();
                return blockModel2;
            }
        }
    }

    public Map<ResourceLocation, BakedModel> getBakedTopLevelModels() {
        return this.bakedTopLevelModels;
    }

    public Object2IntMap<BlockState> getModelGroups() {
        return this.modelGroups;
    }

    static {
        FIRE_0 = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("block/fire_0"));
        FIRE_1 = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("block/fire_1"));
        LAVA_FLOW = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("block/lava_flow"));
        WATER_FLOW = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("block/water_flow"));
        WATER_OVERLAY = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("block/water_overlay"));
        BANNER_BASE = new Material(Sheets.BANNER_SHEET, new ResourceLocation("entity/banner_base"));
        SHIELD_BASE = new Material(Sheets.SHIELD_SHEET, new ResourceLocation("entity/shield_base"));
        NO_PATTERN_SHIELD = new Material(Sheets.SHIELD_SHEET, new ResourceLocation("entity/shield_base_nopattern"));
        DESTROY_STAGES = (List)IntStream.range(0, 10).mapToObj((i) -> {
            return new ResourceLocation("block/destroy_stage_" + i);
        }).collect(Collectors.toList());
        BREAKING_LOCATIONS = (List)DESTROY_STAGES.stream().map((resourceLocation) -> {
            return new ResourceLocation("textures/" + resourceLocation.getPath() + ".png");
        }).collect(Collectors.toList());
        DESTROY_TYPES = (List)BREAKING_LOCATIONS.stream().map(RenderType::crumbling).collect(Collectors.toList());
        LOGGER = LogUtils.getLogger();
        MISSING_MODEL_LOCATION = ModelResourceLocation.vanilla("builtin/missing", "missing");
        BLOCKSTATE_LISTER = FileToIdConverter.json("blockstates");
        MODEL_LISTER = FileToIdConverter.json("models");
        MISSING_MODEL_MESH = ("{    'textures': {       'particle': '" + MissingTextureAtlasSprite.getLocation().getPath() + "',       'missingno': '" + MissingTextureAtlasSprite.getLocation().getPath() + "'    },    'elements': [         {  'from': [ 0, 0, 0 ],            'to': [ 16, 16, 16 ],            'faces': {                'down':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'down',  'texture': '#missingno' },                'up':    { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'up',    'texture': '#missingno' },                'north': { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'north', 'texture': '#missingno' },                'south': { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'south', 'texture': '#missingno' },                'west':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'west',  'texture': '#missingno' },                'east':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'east',  'texture': '#missingno' }            }        }    ]}").replace('\'', '"');
        BUILTIN_MODELS = Maps.newHashMap(ImmutableMap.of("missing", MISSING_MODEL_MESH));
        COMMA_SPLITTER = Splitter.on(',');
        EQUAL_SPLITTER = Splitter.on('=').limit(2);
        GENERATION_MARKER = (BlockModel)Util.make(BlockModel.fromString("{\"gui_light\": \"front\"}"), (blockModel) -> {
            blockModel.name = "generation marker";
        });
        BLOCK_ENTITY_MARKER = (BlockModel)Util.make(BlockModel.fromString("{\"gui_light\": \"side\"}"), (blockModel) -> {
            blockModel.name = "block entity marker";
        });
        ITEM_FRAME_FAKE_DEFINITION = (new StateDefinition.Builder(Blocks.AIR)).add(BooleanProperty.create("map")).create(Block::defaultBlockState, BlockState::new);
        ITEM_MODEL_GENERATOR = new ItemModelGenerator();
        STATIC_DEFINITIONS = ImmutableMap.of(new ResourceLocation("item_frame"), ITEM_FRAME_FAKE_DEFINITION, new ResourceLocation("glow_item_frame"), ITEM_FRAME_FAKE_DEFINITION);
    }

    @Environment(EnvType.CLIENT)
    static class BlockStateDefinitionException extends RuntimeException {
        public BlockStateDefinitionException(String string) {
            super(string);
        }
    }

    @Environment(EnvType.CLIENT)
    static class ModelGroupKey {
        private final List<UnbakedModel> models;
        private final List<Object> coloringValues;

        public ModelGroupKey(List<UnbakedModel> list, List<Object> list2) {
            this.models = list;
            this.coloringValues = list2;
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (!(object instanceof ModelGroupKey)) {
                return false;
            } else {
                ModelGroupKey modelGroupKey = (ModelGroupKey)object;
                return Objects.equals(this.models, modelGroupKey.models) && Objects.equals(this.coloringValues, modelGroupKey.coloringValues);
            }
        }

        public int hashCode() {
            return 31 * this.models.hashCode() + this.coloringValues.hashCode();
        }

        public static ModelGroupKey create(BlockState blockState, MultiPart multiPart, Collection<Property<?>> collection) {
            StateDefinition<Block, BlockState> stateDefinition = blockState.getBlock().getStateDefinition();
            List<UnbakedModel> list = (List)multiPart.getSelectors().stream().filter((selector) -> {
                return selector.getPredicate(stateDefinition).test(blockState);
            }).map(Selector::getVariant).collect(ImmutableList.toImmutableList());
            List<Object> list2 = getColoringValues(blockState, collection);
            return new ModelGroupKey(list, list2);
        }

        public static ModelGroupKey create(BlockState blockState, UnbakedModel unbakedModel, Collection<Property<?>> collection) {
            List<Object> list = getColoringValues(blockState, collection);
            return new ModelGroupKey(ImmutableList.of(unbakedModel), list);
        }

        private static List<Object> getColoringValues(BlockState blockState, Collection<Property<?>> collection) {
            Stream var10000 = collection.stream();
            Objects.requireNonNull(blockState);
            return (List)var10000.map(blockState::getValue).collect(ImmutableList.toImmutableList());
        }
    }

    @Environment(EnvType.CLIENT)
    public static record LoadedJson(String source, JsonElement data) {
        public LoadedJson(String string, JsonElement jsonElement) {
            this.source = string;
            this.data = jsonElement;
        }

        public String source() {
            return this.source;
        }

        public JsonElement data() {
            return this.data;
        }
    }

    @Environment(EnvType.CLIENT)
    class ModelBakerImpl implements ModelBaker {
        private final Function<Material, TextureAtlasSprite> modelTextureGetter;

        ModelBakerImpl(BiFunction<ResourceLocation, Material, TextureAtlasSprite> biFunction, ResourceLocation resourceLocation) {
            this.modelTextureGetter = (material) -> {
                return (TextureAtlasSprite)biFunction.apply(resourceLocation, material);
            };
        }

        public UnbakedModel getModel(ResourceLocation resourceLocation) {
            return ModelBakery.this.getModel(resourceLocation);
        }

        public BakedModel bake(ResourceLocation resourceLocation, ModelState modelState) {
            BakedCacheKey bakedCacheKey = new BakedCacheKey(resourceLocation, modelState.getRotation(), modelState.isUvLocked());
            BakedModel bakedModel = (BakedModel)ModelBakery.this.bakedCache.get(bakedCacheKey);
            if (bakedModel != null) {
                return bakedModel;
            } else {
                UnbakedModel unbakedModel = this.getModel(resourceLocation);
                if (unbakedModel instanceof BlockModel) {
                    BlockModel blockModel = (BlockModel)unbakedModel;
                    if (blockModel.getRootModel() == ModelBakery.GENERATION_MARKER) {
                        return ModelBakery.ITEM_MODEL_GENERATOR.generateBlockModel(this.modelTextureGetter, blockModel).bake(this, blockModel, this.modelTextureGetter, modelState, resourceLocation, false);
                    }
                }

                BakedModel bakedModel2 = unbakedModel.bake(this, this.modelTextureGetter, modelState, resourceLocation);
                ModelBakery.this.bakedCache.put(bakedCacheKey, bakedModel2);
                return bakedModel2;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static record BakedCacheKey(ResourceLocation id, Transformation transformation, boolean isUvLocked) {
        BakedCacheKey(ResourceLocation resourceLocation, Transformation transformation, boolean bl) {
            this.id = resourceLocation;
            this.transformation = transformation;
            this.isUvLocked = bl;
        }

        public ResourceLocation id() {
            return this.id;
        }

        public Transformation transformation() {
            return this.transformation;
        }

        public boolean isUvLocked() {
            return this.isUvLocked;
        }
    }
}

