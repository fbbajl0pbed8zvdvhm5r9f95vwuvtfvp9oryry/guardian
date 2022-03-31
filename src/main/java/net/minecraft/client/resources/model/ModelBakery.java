package net.minecraft.client.resources.model;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.math.Transformation;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.io.Closeable;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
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
import net.minecraft.client.renderer.blockentity.BellRenderer;
import net.minecraft.client.renderer.blockentity.ConduitRenderer;
import net.minecraft.client.renderer.blockentity.EnchantTableRenderer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.AtlasSet;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.tuple.Triple;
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
    private static final Set<Material> UNREFERENCED_TEXTURES;
    static final int SINGLETON_MODEL_GROUP = -1;
    private static final int INVISIBLE_MODEL_GROUP = 0;
    private static final Logger LOGGER;
    private static final String BUILTIN_SLASH = "builtin/";
    private static final String BUILTIN_SLASH_GENERATED = "builtin/generated";
    private static final String BUILTIN_BLOCK_ENTITY = "builtin/entity";
    private static final String MISSING_MODEL_NAME = "missing";
    public static final ModelResourceLocation MISSING_MODEL_LOCATION;
    private static final String MISSING_MODEL_LOCATION_STRING;
    @VisibleForTesting
    public static final String MISSING_MODEL_MESH;
    private static final Map<String, String> BUILTIN_MODELS;
    private static final Splitter COMMA_SPLITTER;
    private static final Splitter EQUAL_SPLITTER;
    public static final BlockModel GENERATION_MARKER;
    public static final BlockModel BLOCK_ENTITY_MARKER;
    private static final StateDefinition<Block, BlockState> ITEM_FRAME_FAKE_DEFINITION;
    private static final ItemModelGenerator ITEM_MODEL_GENERATOR;
    private static final Map<ResourceLocation, StateDefinition<Block, BlockState>> STATIC_DEFINITIONS;
    private final ResourceManager resourceManager;
    @Nullable
    private AtlasSet atlasSet;
    private final BlockColors blockColors;
    private final Set<ResourceLocation> loadingStack = Sets.newHashSet();
    private final BlockModelDefinition.Context context = new BlockModelDefinition.Context();
    private final Map<ResourceLocation, UnbakedModel> unbakedCache = Maps.newHashMap();
    private final Map<Triple<ResourceLocation, Transformation, Boolean>, BakedModel> bakedCache = Maps.newHashMap();
    private final Map<ResourceLocation, UnbakedModel> topLevelModels = Maps.newHashMap();
    private final Map<ResourceLocation, BakedModel> bakedTopLevelModels = Maps.newHashMap();
    private final Map<ResourceLocation, Pair<TextureAtlas, TextureAtlas.Preparations>> atlasPreparations;
    private int nextModelGroup = 1;
    private final Object2IntMap<BlockState> modelGroups = (Object2IntMap)Util.make(new Object2IntOpenHashMap(), (object2IntOpenHashMap) -> {
        object2IntOpenHashMap.defaultReturnValue(-1);
    });

    public ModelBakery(ResourceManager resourceManager, BlockColors blockColors, ProfilerFiller profilerFiller, int i) {
        this.resourceManager = resourceManager;
        this.blockColors = blockColors;
        profilerFiller.push("missing_model");

        try {
            this.unbakedCache.put(MISSING_MODEL_LOCATION, this.loadBlockModel(MISSING_MODEL_LOCATION));
            this.loadTopLevel(MISSING_MODEL_LOCATION);
        } catch (IOException var12) {
            LOGGER.error((String)"Error loading missing model, should never happen :(", (Throwable)var12);
            throw new RuntimeException(var12);
        }

        profilerFiller.popPush("static_definitions");
        STATIC_DEFINITIONS.forEach((resourceLocationx, stateDefinition) -> {
            stateDefinition.getPossibleStates().forEach((blockState) -> {
                this.loadTopLevel(BlockModelShaper.stateToModelLocation(resourceLocationx, blockState));
            });
        });
        profilerFiller.popPush("blocks");
        Iterator var5 = Registry.BLOCK.iterator();

        while(var5.hasNext()) {
            Block block = (Block)var5.next();
            block.getStateDefinition().getPossibleStates().forEach((blockState) -> {
                this.loadTopLevel(BlockModelShaper.stateToModelLocation(blockState));
            });
        }

        profilerFiller.popPush("items");
        var5 = Registry.ITEM.keySet().iterator();

        while(var5.hasNext()) {
            ResourceLocation resourceLocation = (ResourceLocation)var5.next();
            this.loadTopLevel(new ModelResourceLocation(resourceLocation, "inventory"));
        }

        profilerFiller.popPush("special");
        this.loadTopLevel(new ModelResourceLocation("minecraft:trident_in_hand#inventory"));
        this.loadTopLevel(new ModelResourceLocation("minecraft:spyglass_in_hand#inventory"));
        profilerFiller.popPush("textures");
        Set<Pair<String, String>> set = Sets.newLinkedHashSet();
        Set<Material> set2 = (Set)this.topLevelModels.values().stream().flatMap((unbakedModel) -> {
            return unbakedModel.getMaterials(this::getModel, set).stream();
        }).collect(Collectors.toSet());
        set2.addAll(UNREFERENCED_TEXTURES);
        set.stream().filter((pair) -> {
            return !((String)pair.getSecond()).equals(MISSING_MODEL_LOCATION_STRING);
        }).forEach((pair) -> {
            LOGGER.warn("Unable to resolve texture reference: {} in {}", pair.getFirst(), pair.getSecond());
        });
        Map<ResourceLocation, List<Material>> map = (Map)set2.stream().collect(Collectors.groupingBy(Material::atlasLocation));
        profilerFiller.popPush("stitching");
        this.atlasPreparations = Maps.newHashMap();
        Iterator var8 = map.entrySet().iterator();

        while(var8.hasNext()) {
            Map.Entry<ResourceLocation, List<Material>> entry = (Map.Entry)var8.next();
            TextureAtlas textureAtlas = new TextureAtlas((ResourceLocation)entry.getKey());
            TextureAtlas.Preparations preparations = textureAtlas.prepareToStitch(this.resourceManager, ((List)entry.getValue()).stream().map(Material::texture), profilerFiller, i);
            this.atlasPreparations.put((ResourceLocation)entry.getKey(), Pair.of(textureAtlas, preparations));
        }

        profilerFiller.pop();
    }

    public AtlasSet uploadTextures(TextureManager textureManager, ProfilerFiller profilerFiller) {
        profilerFiller.push("atlas");
        Iterator var3 = this.atlasPreparations.values().iterator();

        while(var3.hasNext()) {
            Pair<TextureAtlas, TextureAtlas.Preparations> pair = (Pair)var3.next();
            TextureAtlas textureAtlas = (TextureAtlas)pair.getFirst();
            TextureAtlas.Preparations preparations = (TextureAtlas.Preparations)pair.getSecond();
            textureAtlas.reload(preparations);
            textureManager.register((ResourceLocation)textureAtlas.location(), (AbstractTexture)textureAtlas);
            textureManager.bindForSetup(textureAtlas.location());
            textureAtlas.updateFilter(preparations);
        }

        this.atlasSet = new AtlasSet((Collection)this.atlasPreparations.values().stream().map(Pair::getFirst).collect(Collectors.toList()));
        profilerFiller.popPush("baking");
        this.topLevelModels.keySet().forEach((resourceLocation) -> {
            BakedModel bakedModel = null;

            try {
                bakedModel = this.bake(resourceLocation, BlockModelRotation.X0_Y0);
            } catch (Exception var4) {
                LOGGER.warn((String)"Unable to bake model: '{}': {}", (Object)resourceLocation, (Object)var4);
            }

            if (bakedModel != null) {
                this.bakedTopLevelModels.put(resourceLocation, bakedModel);
            }

        });
        profilerFiller.pop();
        return this.atlasSet;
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
            ResourceLocation resourceLocation3;
            if (Objects.equals(modelResourceLocation.getVariant(), "inventory")) {
                resourceLocation3 = new ResourceLocation(resourceLocation.getNamespace(), "item/" + resourceLocation.getPath());
                BlockModel blockModel = this.loadBlockModel(resourceLocation3);
                this.cacheAndQueueDependencies(modelResourceLocation, blockModel);
                this.unbakedCache.put(resourceLocation3, blockModel);
            } else {
                resourceLocation3 = new ResourceLocation(resourceLocation.getNamespace(), resourceLocation.getPath());
                StateDefinition<Block, BlockState> stateDefinition = (StateDefinition)Optional.ofNullable((StateDefinition)STATIC_DEFINITIONS.get(resourceLocation3)).orElseGet(() -> {
                    return ((Block)Registry.BLOCK.get(resourceLocation3)).getStateDefinition();
                });
                this.context.setDefinition(stateDefinition);
                List<Property<?>> list = ImmutableList.copyOf((Collection)this.blockColors.getColoringProperties((Block)stateDefinition.getOwner()));
                ImmutableList<BlockState> immutableList = stateDefinition.getPossibleStates();
                Map<ModelResourceLocation, BlockState> map = Maps.newHashMap();
                immutableList.forEach((blockState) -> {
                    map.put(BlockModelShaper.stateToModelLocation(resourceLocation3, blockState), blockState);
                });
                Map<BlockState, Pair<UnbakedModel, Supplier<ModelGroupKey>>> map2 = Maps.newHashMap();
                ResourceLocation resourceLocation4 = new ResourceLocation(resourceLocation.getNamespace(), "blockstates/" + resourceLocation.getPath() + ".json");
                UnbakedModel unbakedModel = (UnbakedModel)this.unbakedCache.get(MISSING_MODEL_LOCATION);
                ModelGroupKey modelGroupKey = new ModelGroupKey(ImmutableList.of(unbakedModel), ImmutableList.of());
                Pair pair = Pair.of(unbakedModel, () -> {
                    return modelGroupKey;
                });
                boolean var25 = false;

                label97: {
                    try {
                        label112: {
                            List list3;
                            try {
                                var25 = true;
                                list3 = (List)this.resourceManager.getResourceStack(resourceLocation4).stream().map((resourceThunk) -> {
                                    try {
                                        Resource resource = resourceThunk.open();

                                        Pair var5;
                                        try {
                                            InputStream inputStream = resource.getInputStream();

                                            try {
                                                var5 = Pair.of(resourceThunk.sourcePackId(), BlockModelDefinition.fromStream(this.context, new InputStreamReader(inputStream, StandardCharsets.UTF_8)));
                                            } catch (Throwable var9) {
                                                if (inputStream != null) {
                                                    try {
                                                        inputStream.close();
                                                    } catch (Throwable var8) {
                                                        var9.addSuppressed(var8);
                                                    }
                                                }

                                                throw var9;
                                            }

                                            if (inputStream != null) {
                                                inputStream.close();
                                            }
                                        } catch (Throwable var10) {
                                            if (resource != null) {
                                                try {
                                                    resource.close();
                                                } catch (Throwable var7) {
                                                    var10.addSuppressed(var7);
                                                }
                                            }

                                            throw var10;
                                        }

                                        if (resource != null) {
                                            resource.close();
                                        }

                                        return var5;
                                    } catch (Exception var11) {
                                        throw new BlockStateDefinitionException(String.format("Exception loading blockstate definition: '%s' in resourcepack: '%s': %s", resourceLocation4, resourceThunk.sourcePackId(), var11.getMessage()));
                                    }
                                }).collect(Collectors.toList());
                            } catch (IOException var26) {
                                LOGGER.warn((String)"Exception loading blockstate definition: {}: {}", (Object)resourceLocation4, (Object)var26);
                                var25 = false;
                                break label112;
                            }

                            Iterator var14 = list3.iterator();

                            while(var14.hasNext()) {
                                Pair<String, BlockModelDefinition> pair2 = (Pair)var14.next();
                                BlockModelDefinition blockModelDefinition = (BlockModelDefinition)pair2.getSecond();
                                Map<BlockState, Pair<UnbakedModel, Supplier<ModelGroupKey>>> map4 = Maps.newIdentityHashMap();
                                MultiPart multiPart2;
                                if (blockModelDefinition.isMultiPart()) {
                                    multiPart2 = blockModelDefinition.getMultiPart();
                                    immutableList.forEach((blockState) -> {
                                        map4.put(blockState, Pair.of(multiPart2, () -> {
                                            return ModelBakery.ModelGroupKey.create(blockState, (MultiPart)multiPart2, list);
                                        }));
                                    });
                                } else {
                                    multiPart2 = null;
                                }

                                blockModelDefinition.getVariants().forEach((string, multiVariant) -> {
                                    try {
                                        immutableList.stream().filter(predicate(stateDefinition, string)).forEach((blockState) -> {
                                            Pair<UnbakedModel, Supplier<ModelGroupKey>> pair2 = (Pair)map4.put(blockState, Pair.of(multiVariant, () -> {
                                                return ModelBakery.ModelGroupKey.create(blockState, (UnbakedModel)multiVariant, list);
                                            }));
                                            if (pair2 != null && pair2.getFirst() != multiPart2) {
                                                map4.put(blockState, pair);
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
                                map2.putAll(map4);
                            }

                            var25 = false;
                            break label97;
                        }
                    } catch (BlockStateDefinitionException var27) {
                        throw var27;
                    } catch (Exception var28) {
                        throw new BlockStateDefinitionException(String.format("Exception loading blockstate definition: '%s': %s", resourceLocation4, var28));
                    } finally {
                        if (var25) {
                            HashMap map6 = Maps.newHashMap();
                            map.forEach((modelResourceLocationx, blockState) -> {
                                Pair<UnbakedModel, Supplier<ModelGroupKey>> pair2 = (Pair)map2.get(blockState);
                                if (pair2 == null) {
                                    LOGGER.warn((String)"Exception loading blockstate definition: '{}' missing model for variant: '{}'", (Object)resourceLocation4, (Object)modelResourceLocationx);
                                    pair2 = pair;
                                }

                                this.cacheAndQueueDependencies(modelResourceLocationx, (UnbakedModel)pair2.getFirst());

                                try {
                                    ModelGroupKey modelGroupKey = (ModelGroupKey)((Supplier)pair2.getSecond()).get();
                                    ((Set)map5.computeIfAbsent(modelGroupKey, (modelGroupKeyx) -> {
                                        return Sets.newIdentityHashSet();
                                    })).add(blockState);
                                } catch (Exception var9) {
                                    LOGGER.warn((String)"Exception evaluating model definition: '{}'", (Object)modelResourceLocationx, (Object)var9);
                                }

                            });
                            map6.forEach((modelGroupKeyx, set) -> {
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

                    Map<ModelGroupKey, Set<BlockState>> map3 = Maps.newHashMap();
                    map.forEach((modelResourceLocationx, blockState) -> {
                        Pair<UnbakedModel, Supplier<ModelGroupKey>> pair2 = (Pair)map2.get(blockState);
                        if (pair2 == null) {
                            LOGGER.warn((String)"Exception loading blockstate definition: '{}' missing model for variant: '{}'", (Object)resourceLocation4, (Object)modelResourceLocationx);
                            pair2 = pair;
                        }

                        this.cacheAndQueueDependencies(modelResourceLocationx, (UnbakedModel)pair2.getFirst());

                        try {
                            ModelGroupKey modelGroupKey = (ModelGroupKey)((Supplier)pair2.getSecond()).get();
                            ((Set)map5.computeIfAbsent(modelGroupKey, (modelGroupKeyx) -> {
                                return Sets.newIdentityHashSet();
                            })).add(blockState);
                        } catch (Exception var9) {
                            LOGGER.warn((String)"Exception evaluating model definition: '{}'", (Object)modelResourceLocationx, (Object)var9);
                        }

                    });
                    map3.forEach((modelGroupKeyx, set) -> {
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
                    return;
                }

                Map<ModelGroupKey, Set<BlockState>> map5 = Maps.newHashMap();
                map.forEach((modelResourceLocationx, blockState) -> {
                    Pair<UnbakedModel, Supplier<ModelGroupKey>> pair2 = (Pair)map2.get(blockState);
                    if (pair2 == null) {
                        LOGGER.warn((String)"Exception loading blockstate definition: '{}' missing model for variant: '{}'", (Object)resourceLocation4, (Object)modelResourceLocationx);
                        pair2 = pair;
                    }

                    this.cacheAndQueueDependencies(modelResourceLocationx, (UnbakedModel)pair2.getFirst());

                    try {
                        ModelGroupKey modelGroupKey = (ModelGroupKey)((Supplier)pair2.getSecond()).get();
                        ((Set)map5.computeIfAbsent(modelGroupKey, (modelGroupKeyx) -> {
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

    @Nullable
    public BakedModel bake(ResourceLocation resourceLocation, ModelState modelState) {
        Triple<ResourceLocation, Transformation, Boolean> triple = Triple.of(resourceLocation, modelState.getRotation(), modelState.isUvLocked());
        if (this.bakedCache.containsKey(triple)) {
            return (BakedModel)this.bakedCache.get(triple);
        } else if (this.atlasSet == null) {
            throw new IllegalStateException("bake called too early");
        } else {
            UnbakedModel unbakedModel = this.getModel(resourceLocation);
            if (unbakedModel instanceof BlockModel) {
                BlockModel blockModel = (BlockModel)unbakedModel;
                if (blockModel.getRootModel() == GENERATION_MARKER) {
                    ItemModelGenerator var10000 = ITEM_MODEL_GENERATOR;
                    AtlasSet var10001 = this.atlasSet;
                    Objects.requireNonNull(var10001);
                    BlockModel var7 = var10000.generateBlockModel(var10001::getSprite, blockModel);
                    AtlasSet var10003 = this.atlasSet;
                    Objects.requireNonNull(var10003);
                    return var7.bake(this, blockModel, var10003::getSprite, modelState, resourceLocation, false);
                }
            }

            AtlasSet var10002 = this.atlasSet;
            Objects.requireNonNull(var10002);
            BakedModel bakedModel = unbakedModel.bake(this, var10002::getSprite, modelState, resourceLocation);
            this.bakedCache.put(triple, bakedModel);
            return bakedModel;
        }
    }

    private BlockModel loadBlockModel(ResourceLocation resourceLocation) throws IOException {
        Reader reader = null;
        Resource resource = null;

        BlockModel blockModel;
        try {
            String string = resourceLocation.getPath();
            if (!"builtin/generated".equals(string)) {
                if ("builtin/entity".equals(string)) {
                    blockModel = BLOCK_ENTITY_MARKER;
                    return blockModel;
                }

                if (string.startsWith("builtin/")) {
                    String string2 = string.substring("builtin/".length());
                    String string3 = (String)BUILTIN_MODELS.get(string2);
                    if (string3 == null) {
                        throw new FileNotFoundException(resourceLocation.toString());
                    }

                    reader = new StringReader(string3);
                } else {
                    resource = this.resourceManager.getResource(new ResourceLocation(resourceLocation.getNamespace(), "models/" + resourceLocation.getPath() + ".json"));
                    reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8);
                }

                blockModel = BlockModel.fromStream((Reader)reader);
                blockModel.name = resourceLocation.toString();
                BlockModel var11 = blockModel;
                return var11;
            }

            blockModel = GENERATION_MARKER;
        } finally {
            IOUtils.closeQuietly((Reader)reader);
            IOUtils.closeQuietly((Closeable)resource);
        }

        return blockModel;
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
        BANNER_BASE = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("entity/banner_base"));
        SHIELD_BASE = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("entity/shield_base"));
        NO_PATTERN_SHIELD = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("entity/shield_base_nopattern"));
        DESTROY_STAGES = (List)IntStream.range(0, 10).mapToObj((i) -> {
            return new ResourceLocation("block/destroy_stage_" + i);
        }).collect(Collectors.toList());
        BREAKING_LOCATIONS = (List)DESTROY_STAGES.stream().map((resourceLocation) -> {
            return new ResourceLocation("textures/" + resourceLocation.getPath() + ".png");
        }).collect(Collectors.toList());
        DESTROY_TYPES = (List)BREAKING_LOCATIONS.stream().map(RenderType::crumbling).collect(Collectors.toList());
        UNREFERENCED_TEXTURES = (Set)Util.make(Sets.newHashSet(), (hashSet) -> {
            hashSet.add(WATER_FLOW);
            hashSet.add(LAVA_FLOW);
            hashSet.add(WATER_OVERLAY);
            hashSet.add(FIRE_0);
            hashSet.add(FIRE_1);
            hashSet.add(BellRenderer.BELL_RESOURCE_LOCATION);
            hashSet.add(ConduitRenderer.SHELL_TEXTURE);
            hashSet.add(ConduitRenderer.ACTIVE_SHELL_TEXTURE);
            hashSet.add(ConduitRenderer.WIND_TEXTURE);
            hashSet.add(ConduitRenderer.VERTICAL_WIND_TEXTURE);
            hashSet.add(ConduitRenderer.OPEN_EYE_TEXTURE);
            hashSet.add(ConduitRenderer.CLOSED_EYE_TEXTURE);
            hashSet.add(EnchantTableRenderer.BOOK_LOCATION);
            hashSet.add(BANNER_BASE);
            hashSet.add(SHIELD_BASE);
            hashSet.add(NO_PATTERN_SHIELD);
            Iterator var1 = DESTROY_STAGES.iterator();

            while(var1.hasNext()) {
                ResourceLocation resourceLocation = (ResourceLocation)var1.next();
                hashSet.add(new Material(TextureAtlas.LOCATION_BLOCKS, resourceLocation));
            }

            hashSet.add(new Material(TextureAtlas.LOCATION_BLOCKS, InventoryMenu.EMPTY_ARMOR_SLOT_HELMET));
            hashSet.add(new Material(TextureAtlas.LOCATION_BLOCKS, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE));
            hashSet.add(new Material(TextureAtlas.LOCATION_BLOCKS, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS));
            hashSet.add(new Material(TextureAtlas.LOCATION_BLOCKS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS));
            hashSet.add(new Material(TextureAtlas.LOCATION_BLOCKS, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD));
            Objects.requireNonNull(hashSet);
            Sheets.getAllMaterials(hashSet::add);
        });
        LOGGER = LogUtils.getLogger();
        MISSING_MODEL_LOCATION = new ModelResourceLocation("builtin/missing", "missing");
        MISSING_MODEL_LOCATION_STRING = MISSING_MODEL_LOCATION.toString();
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
}

