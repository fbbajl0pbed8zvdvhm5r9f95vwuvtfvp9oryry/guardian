package net.minecraft.client.resources.model;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Transformation;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ModelBakery {
    public static final Material FIRE_0 = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("block/fire_0"));
    public static final Material FIRE_1 = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("block/fire_1"));
    public static final Material LAVA_FLOW = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("block/lava_flow"));
    public static final Material WATER_FLOW = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("block/water_flow"));
    public static final Material WATER_OVERLAY = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("block/water_overlay"));
    public static final Material BANNER_BASE = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("entity/banner_base"));
    public static final Material SHIELD_BASE = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("entity/shield_base"));
    public static final Material NO_PATTERN_SHIELD = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("entity/shield_base_nopattern"));
    public static final List<ResourceLocation> DESTROY_STAGES = IntStream.range(0, 10)
        .mapToObj(i -> new ResourceLocation("block/destroy_stage_" + i))
        .collect(Collectors.toList());
    public static final List<ResourceLocation> BREAKING_LOCATIONS = DESTROY_STAGES.stream()
        .map(resourceLocation -> new ResourceLocation("textures/" + resourceLocation.getPath() + ".png"))
        .collect(Collectors.toList());
    public static final List<RenderType> DESTROY_TYPES = BREAKING_LOCATIONS.stream().map(RenderType::crumbling).collect(Collectors.toList());
    private static final Set<Material> UNREFERENCED_TEXTURES = Util.make(Sets.newHashSet(), hashSet -> {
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

        for (ResourceLocation resourceLocation : DESTROY_STAGES) {
            hashSet.add(new Material(TextureAtlas.LOCATION_BLOCKS, resourceLocation));
        }

        hashSet.add(new Material(TextureAtlas.LOCATION_BLOCKS, InventoryMenu.EMPTY_ARMOR_SLOT_HELMET));
        hashSet.add(new Material(TextureAtlas.LOCATION_BLOCKS, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE));
        hashSet.add(new Material(TextureAtlas.LOCATION_BLOCKS, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS));
        hashSet.add(new Material(TextureAtlas.LOCATION_BLOCKS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS));
        hashSet.add(new Material(TextureAtlas.LOCATION_BLOCKS, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD));
        Sheets.getAllMaterials(hashSet::add);
    });
    private static final Logger LOGGER = LogManager.getLogger();
    public static final ModelResourceLocation MISSING_MODEL_LOCATION = new ModelResourceLocation("builtin/missing", "missing");
    private static final String MISSING_MODEL_LOCATION_STRING = MISSING_MODEL_LOCATION.toString();
    @VisibleForTesting
    public static final String MISSING_MODEL_MESH = ("{    'textures': {       'particle': '"
            + MissingTextureAtlasSprite.getLocation().getPath()
            + "',       'missingno': '"
            + MissingTextureAtlasSprite.getLocation().getPath()
            + "'    },    'elements': [         {  'from': [ 0, 0, 0 ],            'to': [ 16, 16, 16 ],            'faces': {                'down':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'down',  'texture': '#missingno' },                'up':    { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'up',    'texture': '#missingno' },                'north': { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'north', 'texture': '#missingno' },                'south': { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'south', 'texture': '#missingno' },                'west':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'west',  'texture': '#missingno' },                'east':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'east',  'texture': '#missingno' }            }        }    ]}")
        .replace('\'', '"');
    private static final Map<String, String> BUILTIN_MODELS = Maps.newHashMap(ImmutableMap.of("missing", MISSING_MODEL_MESH));
    private static final Splitter COMMA_SPLITTER = Splitter.on(',');
    private static final Splitter EQUAL_SPLITTER = Splitter.on('=').limit(2);
    public static final BlockModel GENERATION_MARKER = Util.make(
        BlockModel.fromString("{\"gui_light\": \"front\"}"), blockModel -> blockModel.name = "generation marker"
    );
    public static final BlockModel BLOCK_ENTITY_MARKER = Util.make(
        BlockModel.fromString("{\"gui_light\": \"side\"}"), blockModel -> blockModel.name = "block entity marker"
    );
    private static final StateDefinition<Block, BlockState> ITEM_FRAME_FAKE_DEFINITION = new StateDefinition.Builder<Block, BlockState>(Blocks.AIR)
        .add(BooleanProperty.create("map"))
        .create(Block::defaultBlockState, BlockState::new);
    private static final ItemModelGenerator ITEM_MODEL_GENERATOR = new ItemModelGenerator();
    private static final Map<ResourceLocation, StateDefinition<Block, BlockState>> STATIC_DEFINITIONS = ImmutableMap.of(
        new ResourceLocation("item_frame"), ITEM_FRAME_FAKE_DEFINITION
    );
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
    private final Object2IntMap<BlockState> modelGroups = Util.make(
        new Object2IntOpenHashMap<>(), object2IntOpenHashMap -> object2IntOpenHashMap.defaultReturnValue(-1)
    );

    public ModelBakery(ResourceManager resourceManager, BlockColors blockColors, ProfilerFiller profilerFiller, int i) {
        this.resourceManager = resourceManager;
        this.blockColors = blockColors;
        profilerFiller.push("missing_model");

        try {
            this.unbakedCache.put(MISSING_MODEL_LOCATION, this.loadBlockModel(MISSING_MODEL_LOCATION));
            this.loadTopLevel(MISSING_MODEL_LOCATION);
        } catch (IOException iOException) {
            LOGGER.error("Error loading missing model, should never happen :(", iOException);
            throw new RuntimeException(iOException);
        }

        profilerFiller.popPush("static_definitions");
        STATIC_DEFINITIONS.forEach(
            (resourceLocation, stateDefinition) -> stateDefinition.getPossibleStates()
                .forEach(blockState -> this.loadTopLevel(BlockModelShaper.stateToModelLocation(resourceLocation, blockState)))
        );
        profilerFiller.popPush("blocks");

        for (Block block : Registry.BLOCK) {
            block.getStateDefinition().getPossibleStates().forEach(blockState -> this.loadTopLevel(BlockModelShaper.stateToModelLocation(blockState)));
        }

        profilerFiller.popPush("items");

        for (ResourceLocation resourceLocation : Registry.ITEM.keySet()) {
            this.loadTopLevel(new ModelResourceLocation(resourceLocation, "inventory"));
        }

        profilerFiller.popPush("special");
        this.loadTopLevel(new ModelResourceLocation("minecraft:trident_in_hand#inventory"));
        profilerFiller.popPush("textures");
        Set<Pair<String, String>> set = Sets.newLinkedHashSet();
        Set<Material> set2 = this.topLevelModels
            .values()
            .stream()
            .flatMap(unbakedModel -> unbakedModel.getMaterials(this::getModel, set).stream())
            .collect(Collectors.toSet());
        set2.addAll(UNREFERENCED_TEXTURES);
        set.stream()
            .filter(pair -> !pair.getSecond().equals(MISSING_MODEL_LOCATION_STRING))
            .forEach(pair -> LOGGER.warn("Unable to resolve texture reference: {} in {}", pair.getFirst(), pair.getSecond()));
        Map<ResourceLocation, List<Material>> map = set2.stream().collect(Collectors.groupingBy(Material::atlasLocation));
        profilerFiller.popPush("stitching");
        this.atlasPreparations = Maps.newHashMap();

        for (Entry<ResourceLocation, List<Material>> entry : map.entrySet()) {
            TextureAtlas textureAtlas = new TextureAtlas(entry.getKey());
            TextureAtlas.Preparations preparations = textureAtlas.prepareToStitch(
                this.resourceManager, entry.getValue().stream().map(Material::texture), profilerFiller, i
            );
            this.atlasPreparations.put(entry.getKey(), Pair.of(textureAtlas, preparations));
        }

        profilerFiller.pop();
    }

    public AtlasSet uploadTextures(TextureManager resourceManager, ProfilerFiller profiler) {
        profiler.push("atlas");

        for (Pair<TextureAtlas, TextureAtlas.Preparations> pair : this.atlasPreparations.values()) {
            TextureAtlas textureAtlas = pair.getFirst();
            TextureAtlas.Preparations preparations = pair.getSecond();
            textureAtlas.reload(preparations);
            resourceManager.register(textureAtlas.location(), textureAtlas);
            resourceManager.bind(textureAtlas.location());
            textureAtlas.updateFilter(preparations);
        }

        this.atlasSet = new AtlasSet(this.atlasPreparations.values().stream().map(Pair::getFirst).collect(Collectors.toList()));
        profiler.popPush("baking");
        this.topLevelModels.keySet().forEach(resourceLocation -> {
            BakedModel bakedModel = null;

            try {
                bakedModel = this.bake(resourceLocation, BlockModelRotation.X0_Y0);
            } catch (Exception exception) {
                LOGGER.warn("Unable to bake model: '{}': {}", resourceLocation, exception);
            }

            if (bakedModel != null) {
                this.bakedTopLevelModels.put(resourceLocation, bakedModel);
            }
        });
        profiler.pop();
        return this.atlasSet;
    }

    private static Predicate<BlockState> predicate(StateDefinition<Block, BlockState> container, String variant) {
        Map<Property<?>, Comparable<?>> map = Maps.newHashMap();

        for (String string : COMMA_SPLITTER.split(variant)) {
            Iterator<String> iterator = EQUAL_SPLITTER.split(string).iterator();
            if (iterator.hasNext()) {
                String string2 = iterator.next();
                Property<?> property = container.getProperty(string2);
                if (property != null && iterator.hasNext()) {
                    String string3 = iterator.next();
                    Comparable<?> comparable = getValueHelper((Property<Comparable<?>>)property, string3);
                    if (comparable == null) {
                        throw new RuntimeException(
                            "Unknown value: '" + string3 + "' for blockstate property: '" + string2 + "' " + property.getPossibleValues()
                        );
                    }

                    map.put(property, comparable);
                } else if (!string2.isEmpty()) {
                    throw new RuntimeException("Unknown blockstate property: '" + string2 + "'");
                }
            }
        }

        Block block = container.getOwner();
        return blockState -> {
            if (blockState != null && block == blockState.getBlock()) {
                for (Entry<Property<?>, Comparable<?>> entry : map.entrySet()) {
                    if (!Objects.equals(blockState.getValue(entry.getKey()), entry.getValue())) {
                        return false;
                    }
                }

                return true;
            } else {
                return false;
            }
        };
    }

    @Nullable
    static <T extends Comparable<T>> T getValueHelper(Property<T> property, String value) {
        return property.getValue(value).orElse(null);
    }

    public UnbakedModel getModel(ResourceLocation modelLocation) {
        if (this.unbakedCache.containsKey(modelLocation)) {
            return this.unbakedCache.get(modelLocation);
        }

        if (this.loadingStack.contains(modelLocation)) {
            throw new IllegalStateException("Circular reference while loading " + modelLocation);
        }

        this.loadingStack.add(modelLocation);
        UnbakedModel unbakedModel = this.unbakedCache.get(MISSING_MODEL_LOCATION);

        while (!this.loadingStack.isEmpty()) {
            ResourceLocation resourceLocation = this.loadingStack.iterator().next();

            try {
                if (!this.unbakedCache.containsKey(resourceLocation)) {
                    this.loadModel(resourceLocation);
                }
            } catch (ModelBakery.BlockStateDefinitionException blockStateDefinitionException) {
                LOGGER.warn(blockStateDefinitionException.getMessage());
                this.unbakedCache.put(resourceLocation, unbakedModel);
            } catch (Exception exception) {
                LOGGER.warn("Unable to load model: '{}' referenced from: {}: {}", resourceLocation, modelLocation, exception);
                this.unbakedCache.put(resourceLocation, unbakedModel);
            } finally {
                this.loadingStack.remove(resourceLocation);
            }
        }

        return this.unbakedCache.getOrDefault(modelLocation, unbakedModel);
    }

    private void loadModel(ResourceLocation blockstateLocation) throws Exception {
        if (!(blockstateLocation instanceof ModelResourceLocation)) {
            this.cacheAndQueueDependencies(blockstateLocation, this.loadBlockModel(blockstateLocation));
        } else {
            ModelResourceLocation modelResourceLocation = (ModelResourceLocation)blockstateLocation;
            if (Objects.equals(modelResourceLocation.getVariant(), "inventory")) {
                ResourceLocation resourceLocation = new ResourceLocation(blockstateLocation.getNamespace(), "item/" + blockstateLocation.getPath());
                BlockModel blockModel = this.loadBlockModel(resourceLocation);
                this.cacheAndQueueDependencies(modelResourceLocation, blockModel);
                this.unbakedCache.put(resourceLocation, blockModel);
            } else {
                ResourceLocation resourceLocation2 = new ResourceLocation(blockstateLocation.getNamespace(), blockstateLocation.getPath());
                StateDefinition<Block, BlockState> stateDefinition = Optional.ofNullable(STATIC_DEFINITIONS.get(resourceLocation2))
                    .orElseGet(() -> Registry.BLOCK.get(resourceLocation2).getStateDefinition());
                this.context.setDefinition(stateDefinition);
                List<Property<?>> list = ImmutableList.copyOf(this.blockColors.getColoringProperties(stateDefinition.getOwner()));
                ImmutableList<BlockState> immutableList = stateDefinition.getPossibleStates();
                Map<ModelResourceLocation, BlockState> map = Maps.newHashMap();
                immutableList.forEach(blockState -> {
                    BlockState var10000 = map.put(BlockModelShaper.stateToModelLocation(resourceLocation2, blockState), blockState);
                });
                Map<BlockState, Pair<UnbakedModel, Supplier<ModelBakery.ModelGroupKey>>> map2 = Maps.newHashMap();
                ResourceLocation resourceLocation3 = new ResourceLocation(
                    blockstateLocation.getNamespace(), "blockstates/" + blockstateLocation.getPath() + ".json"
                );
                UnbakedModel unbakedModel = this.unbakedCache.get(MISSING_MODEL_LOCATION);
                ModelBakery.ModelGroupKey modelGroupKey = new ModelBakery.ModelGroupKey(ImmutableList.of(unbakedModel), ImmutableList.of());
                Pair<UnbakedModel, Supplier<ModelBakery.ModelGroupKey>> pair = Pair.of(unbakedModel, () -> modelGroupKey);

                try {
                    List<Pair<String, BlockModelDefinition>> list2;
                    try {
                        list2 = this.resourceManager
                            .getResources(resourceLocation3)
                            .stream()
                            .map(
                                resource -> {
                                    try (InputStream inputStream = resource.getInputStream()) {
                                        return Pair.of(
                                            resource.getSourceName(),
                                            BlockModelDefinition.fromStream(this.context, new InputStreamReader(inputStream, StandardCharsets.UTF_8))
                                        );
                                    } catch (Exception exception) {
                                        throw new ModelBakery.BlockStateDefinitionException(
                                            String.format(
                                                "Exception loading blockstate definition: '%s' in resourcepack: '%s': %s",
                                                resource.getLocation(),
                                                resource.getSourceName(),
                                                exceptionx.getMessage()
                                            )
                                        );
                                    }
                                }
                            )
                            .collect(Collectors.toList());
                    } catch (IOException iOException) {
                        LOGGER.warn("Exception loading blockstate definition: {}: {}", resourceLocation3, iOException);
                        return;
                    }

                    for (Pair<String, BlockModelDefinition> pair2 : list2) {
                        BlockModelDefinition blockModelDefinition = pair2.getSecond();
                        Map<BlockState, Pair<UnbakedModel, Supplier<ModelBakery.ModelGroupKey>>> map4 = Maps.newIdentityHashMap();
                        MultiPart multiPart;
                        if (blockModelDefinition.isMultiPart()) {
                            multiPart = blockModelDefinition.getMultiPart();
                            immutableList.forEach(blockState -> {
                                Pair var10000 = map4.put(blockState, Pair.of(multiPart, () -> ModelBakery.ModelGroupKey.create(blockState, multiPart, list)));
                            });
                        } else {
                            multiPart = null;
                        }

                        blockModelDefinition.getVariants()
                            .forEach(
                                (string, multiVariant) -> {
                                    try {
                                        immutableList.stream()
                                            .filter(predicate(stateDefinition, string))
                                            .forEach(
                                                blockState -> {
                                                    Pair<UnbakedModel, Supplier<ModelBakery.ModelGroupKey>> pair2xx = map4.put(
                                                        blockState,
                                                        Pair.of(multiVariant, () -> ModelBakery.ModelGroupKey.create(blockState, multiVariant, list))
                                                    );
                                                    if (pair2xx != null && pair2xx.getFirst() != multiPart) {
                                                        map4.put(blockState, pair);
                                                        throw new RuntimeException(
                                                            "Overlapping definition with: "
                                                                + blockModelDefinition.getVariants()
                                                                    .entrySet()
                                                                    .stream()
                                                                    .filter(entry -> entry.getValue() == pair2xx.getFirst())
                                                                    .findFirst()
                                                                    .get()
                                                                    .getKey()
                                                        );
                                                    }
                                                }
                                            );
                                    } catch (Exception exception) {
                                        LOGGER.warn(
                                            "Exception loading blockstate definition: '{}' in resourcepack: '{}' for variant: '{}': {}",
                                            resourceLocation3,
                                            pair2.getFirst(),
                                            string,
                                            exceptionx.getMessage()
                                        );
                                    }
                                }
                            );
                        map2.putAll(map4);
                    }
                } catch (ModelBakery.BlockStateDefinitionException blockStateDefinitionException) {
                    throw blockStateDefinitionException;
                } catch (Exception exception) {
                    throw new ModelBakery.BlockStateDefinitionException(
                        String.format("Exception loading blockstate definition: '%s': %s", resourceLocation3, exception)
                    );
                } finally {
                    Map<ModelBakery.ModelGroupKey, Set<BlockState>> map6 = Maps.newHashMap();
                    map.forEach(
                        (modelResourceLocationx, blockState) -> {
                            Pair<UnbakedModel, Supplier<ModelBakery.ModelGroupKey>> pair2x = map2.get(blockState);
                            if (pair2x == null) {
                                LOGGER.warn(
                                    "Exception loading blockstate definition: '{}' missing model for variant: '{}'", resourceLocation3, modelResourceLocationx
                                );
                                pair2x = pair;
                            }

                            this.cacheAndQueueDependencies(modelResourceLocationx, pair2x.getFirst());

                            try {
                                ModelBakery.ModelGroupKey modelGroupKeyx = pair2x.getSecond().get();
                                map6.computeIfAbsent(modelGroupKeyx, modelGroupKeyxx -> Sets.newIdentityHashSet()).add(blockState);
                            } catch (Exception exception) {
                                LOGGER.warn("Exception evaluating model definition: '{}'", modelResourceLocationx, exceptionx);
                            }
                        }
                    );
                    map6.forEach((modelGroupKeyx, set) -> {
                        Iterator<BlockState> iterator = set.iterator();

                        while (iterator.hasNext()) {
                            BlockState blockState = iterator.next();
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
    }

    private void cacheAndQueueDependencies(ResourceLocation location, UnbakedModel model) {
        this.unbakedCache.put(location, model);
        this.loadingStack.addAll(model.getDependencies());
    }

    private void loadTopLevel(ModelResourceLocation location) {
        UnbakedModel unbakedModel = this.getModel(location);
        this.unbakedCache.put(location, unbakedModel);
        this.topLevelModels.put(location, unbakedModel);
    }

    private void registerModelGroup(Iterable<BlockState> blockStates) {
        int i = this.nextModelGroup++;
        blockStates.forEach(blockState -> this.modelGroups.put(blockState, i));
    }

    @Nullable
    public BakedModel bake(ResourceLocation location, ModelState transform) {
        Triple<ResourceLocation, Transformation, Boolean> triple = Triple.of(location, transform.getRotation(), transform.isUvLocked());
        if (this.bakedCache.containsKey(triple)) {
            return this.bakedCache.get(triple);
        }

        if (this.atlasSet == null) {
            throw new IllegalStateException("bake called too early");
        }

        UnbakedModel unbakedModel = this.getModel(location);
        if (unbakedModel instanceof BlockModel) {
            BlockModel blockModel = (BlockModel)unbakedModel;
            if (blockModel.getRootModel() == GENERATION_MARKER) {
                return ITEM_MODEL_GENERATOR.generateBlockModel(this.atlasSet::getSprite, blockModel)
                    .bake(this, blockModel, this.atlasSet::getSprite, transform, location, false);
            }
        }

        BakedModel bakedModel = unbakedModel.bake(this, this.atlasSet::getSprite, transform, location);
        this.bakedCache.put(triple, bakedModel);
        return bakedModel;
    }

    private BlockModel loadBlockModel(ResourceLocation location) throws IOException {
        Reader reader = null;
        Resource resource = null;

        try {
            String string = location.getPath();
            if ("builtin/generated".equals(string)) {
                return GENERATION_MARKER;
            }

            if ("builtin/entity".equals(string)) {
                return BLOCK_ENTITY_MARKER;
            }

            if (string.startsWith("builtin/")) {
                String string2 = string.substring("builtin/".length());
                String string3 = BUILTIN_MODELS.get(string2);
                if (string3 == null) {
                    throw new FileNotFoundException(location.toString());
                }

                reader = new StringReader(string3);
            } else {
                resource = this.resourceManager.getResource(new ResourceLocation(location.getNamespace(), "models/" + location.getPath() + ".json"));
                reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8);
            }

            BlockModel blockModel = BlockModel.fromStream(reader);
            blockModel.name = location.toString();
            return blockModel;
        } finally {
            IOUtils.closeQuietly(reader);
            IOUtils.closeQuietly(resource);
        }
    }

    public Map<ResourceLocation, BakedModel> getBakedTopLevelModels() {
        return this.bakedTopLevelModels;
    }

    public Object2IntMap<BlockState> getModelGroups() {
        return this.modelGroups;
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

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (!(object instanceof ModelBakery.ModelGroupKey)) {
                return false;
            }

            ModelBakery.ModelGroupKey modelGroupKey = (ModelBakery.ModelGroupKey)object;
            return Objects.equals(this.models, modelGroupKey.models) && Objects.equals(this.coloringValues, modelGroupKey.coloringValues);
        }

        @Override
        public int hashCode() {
            return 31 * this.models.hashCode() + this.coloringValues.hashCode();
        }

        public static ModelBakery.ModelGroupKey create(BlockState blockState, MultiPart multipart, Collection<Property<?>> properties) {
            StateDefinition<Block, BlockState> stateDefinition = blockState.getBlock().getStateDefinition();
            List<UnbakedModel> list = multipart.getSelectors()
                .stream()
                .filter(selector -> selector.getPredicate(stateDefinition).test(blockState))
                .map(Selector::getVariant)
                .collect(ImmutableList.toImmutableList());
            List<Object> list2 = getColoringValues(blockState, properties);
            return new ModelBakery.ModelGroupKey(list, list2);
        }

        public static ModelBakery.ModelGroupKey create(BlockState blockState, UnbakedModel model, Collection<Property<?>> properties) {
            List<Object> list = getColoringValues(blockState, properties);
            return new ModelBakery.ModelGroupKey(ImmutableList.of(model), list);
        }

        private static List<Object> getColoringValues(BlockState blockState, Collection<Property<?>> properties) {
            return properties.stream().map(blockState::getValue).collect(ImmutableList.toImmutableList());
        }
    }
}

