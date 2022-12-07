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
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.Function;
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
    public static final Material FIRE_0 = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("block/fire_0"));
    public static final Material FIRE_1 = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("block/fire_1"));
    public static final Material LAVA_FLOW = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("block/lava_flow"));
    public static final Material WATER_FLOW = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("block/water_flow"));
    public static final Material WATER_OVERLAY = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("block/water_overlay"));
    public static final Material BANNER_BASE = new Material(Sheets.BANNER_SHEET, new ResourceLocation("entity/banner_base"));
    public static final Material SHIELD_BASE = new Material(Sheets.SHIELD_SHEET, new ResourceLocation("entity/shield_base"));
    public static final Material NO_PATTERN_SHIELD = new Material(Sheets.SHIELD_SHEET, new ResourceLocation("entity/shield_base_nopattern"));
    public static final int DESTROY_STAGE_COUNT = 10;
    public static final List<ResourceLocation> DESTROY_STAGES = IntStream.range(0, 10)
        .mapToObj(i -> new ResourceLocation("block/destroy_stage_" + i))
        .collect(Collectors.toList());
    public static final List<ResourceLocation> BREAKING_LOCATIONS = DESTROY_STAGES.stream()
        .map(resourceLocation -> new ResourceLocation("textures/" + resourceLocation.getPath() + ".png"))
        .collect(Collectors.toList());
    public static final List<RenderType> DESTROY_TYPES = BREAKING_LOCATIONS.stream().map(RenderType::crumbling).collect(Collectors.toList());
    static final int SINGLETON_MODEL_GROUP = -1;
    private static final int INVISIBLE_MODEL_GROUP = 0;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String BUILTIN_SLASH = "builtin/";
    private static final String BUILTIN_SLASH_GENERATED = "builtin/generated";
    private static final String BUILTIN_BLOCK_ENTITY = "builtin/entity";
    private static final String MISSING_MODEL_NAME = "missing";
    public static final ModelResourceLocation MISSING_MODEL_LOCATION = ModelResourceLocation.vanilla("builtin/missing", "missing");
    public static final FileToIdConverter BLOCKSTATE_LISTER = FileToIdConverter.json("blockstates");
    public static final FileToIdConverter MODEL_LISTER = FileToIdConverter.json("models");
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
    static final ItemModelGenerator ITEM_MODEL_GENERATOR = new ItemModelGenerator();
    private static final Map<ResourceLocation, StateDefinition<Block, BlockState>> STATIC_DEFINITIONS = ImmutableMap.of(
        new ResourceLocation("item_frame"), ITEM_FRAME_FAKE_DEFINITION, new ResourceLocation("glow_item_frame"), ITEM_FRAME_FAKE_DEFINITION
    );
    private final BlockColors blockColors;
    private final Map<ResourceLocation, BlockModel> modelResources;
    private final Map<ResourceLocation, List<ModelBakery.LoadedJson>> blockStateResources;
    private final Set<ResourceLocation> loadingStack = Sets.newHashSet();
    private final BlockModelDefinition.Context context = new BlockModelDefinition.Context();
    private final Map<ResourceLocation, UnbakedModel> unbakedCache = Maps.newHashMap();
    final Map<ModelBakery.BakedCacheKey, BakedModel> bakedCache = Maps.newHashMap();
    private final Map<ResourceLocation, UnbakedModel> topLevelModels = Maps.newHashMap();
    private final Map<ResourceLocation, BakedModel> bakedTopLevelModels = Maps.newHashMap();
    private int nextModelGroup = 1;
    private final Object2IntMap<BlockState> modelGroups = Util.make(
        new Object2IntOpenHashMap<>(), object2IntOpenHashMap -> object2IntOpenHashMap.defaultReturnValue(-1)
    );

    public ModelBakery(
        BlockColors blockColors,
        ProfilerFiller profilerFiller,
        Map<ResourceLocation, BlockModel> modelResources,
        Map<ResourceLocation, List<ModelBakery.LoadedJson>> blockStateResources
    ) {
        this.blockColors = blockColors;
        this.modelResources = modelResources;
        this.blockStateResources = blockStateResources;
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
            (location, definition) -> definition.getPossibleStates()
                .forEach(state -> this.loadTopLevel(BlockModelShaper.stateToModelLocation(location, state)))
        );
        profilerFiller.popPush("blocks");

        for (Block block : BuiltInRegistries.BLOCK) {
            block.getStateDefinition().getPossibleStates().forEach(state -> this.loadTopLevel(BlockModelShaper.stateToModelLocation(state)));
        }

        profilerFiller.popPush("items");

        for (ResourceLocation resourceLocation : BuiltInRegistries.ITEM.keySet()) {
            this.loadTopLevel(new ModelResourceLocation(resourceLocation, "inventory"));
        }

        profilerFiller.popPush("special");
        this.loadTopLevel(ItemRenderer.TRIDENT_IN_HAND_MODEL);
        this.loadTopLevel(ItemRenderer.SPYGLASS_IN_HAND_MODEL);
        this.topLevelModels.values().forEach(unbakedModel -> unbakedModel.resolveParents(this::getModel));
        profilerFiller.pop();
    }

    public void bakeModels(BiFunction<ResourceLocation, Material, TextureAtlasSprite> biFunction) {
        this.topLevelModels.keySet().forEach(resourceLocation -> {
            BakedModel bakedModel = null;

            try {
                bakedModel = new ModelBakery.ModelBakerImpl(biFunction, resourceLocation).bake(resourceLocation, BlockModelRotation.X0_Y0);
            } catch (Exception exception) {
                LOGGER.warn("Unable to bake model: '{}': {}", resourceLocation, exception);
            }

            if (bakedModel != null) {
                this.bakedTopLevelModels.put(resourceLocation, bakedModel);
            }
        });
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
        return state -> {
            if (state != null && state.is(block)) {
                for (Entry<Property<?>, Comparable<?>> entry : map.entrySet()) {
                    if (!Objects.equals(state.getValue(entry.getKey()), entry.getValue())) {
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
        if (!(blockstateLocation instanceof ModelResourceLocation modelResourceLocation)) {
            this.cacheAndQueueDependencies(blockstateLocation, this.loadBlockModel(blockstateLocation));
        } else {
            if (Objects.equals(modelResourceLocation.getVariant(), "inventory")) {
                ResourceLocation resourceLocation = blockstateLocation.withPrefix("item/");
                BlockModel blockModel = this.loadBlockModel(resourceLocation);
                this.cacheAndQueueDependencies(modelResourceLocation, blockModel);
                this.unbakedCache.put(resourceLocation, blockModel);
            } else {
                ResourceLocation resourceLocation2 = new ResourceLocation(blockstateLocation.getNamespace(), blockstateLocation.getPath());
                StateDefinition<Block, BlockState> stateDefinition = Optional.ofNullable(STATIC_DEFINITIONS.get(resourceLocation2))
                    .orElseGet(() -> BuiltInRegistries.BLOCK.get(resourceLocation2).getStateDefinition());
                this.context.setDefinition(stateDefinition);
                List<Property<?>> list = ImmutableList.copyOf(this.blockColors.getColoringProperties(stateDefinition.getOwner()));
                ImmutableList<BlockState> immutableList = stateDefinition.getPossibleStates();
                Map<ModelResourceLocation, BlockState> map = Maps.newHashMap();
                immutableList.forEach(blockState -> map.put(BlockModelShaper.stateToModelLocation(resourceLocation2, blockState), blockState));
                Map<BlockState, Pair<UnbakedModel, Supplier<ModelBakery.ModelGroupKey>>> map2 = Maps.newHashMap();
                ResourceLocation resourceLocation3 = BLOCKSTATE_LISTER.idToFile(blockstateLocation);
                UnbakedModel unbakedModel = this.unbakedCache.get(MISSING_MODEL_LOCATION);
                ModelBakery.ModelGroupKey modelGroupKey = new ModelBakery.ModelGroupKey(ImmutableList.of(unbakedModel), ImmutableList.of());
                Pair<UnbakedModel, Supplier<ModelBakery.ModelGroupKey>> pair = Pair.of(unbakedModel, () -> modelGroupKey);

                try {
                    for (Pair<String, BlockModelDefinition> pair2 : this.blockStateResources
                        .getOrDefault(resourceLocation3, List.of())
                        .stream()
                        .map(
                            loadedJson -> {
                                try {
                                    return Pair.of(loadedJson.source, BlockModelDefinition.fromJsonElement(this.context, loadedJson.data));
                                } catch (Exception exception) {
                                    throw new ModelBakery.BlockStateDefinitionException(
                                        String.format(
                                            Locale.ROOT,
                                            "Exception loading blockstate definition: '%s' in resourcepack: '%s': %s",
                                            resourceLocation3,
                                            loadedJson.source,
                                            exception.getMessage()
                                        )
                                    );
                                }
                            }
                        )
                        .toList()) {
                        BlockModelDefinition blockModelDefinition = pair2.getSecond();
                        Map<BlockState, Pair<UnbakedModel, Supplier<ModelBakery.ModelGroupKey>>> map3 = Maps.newIdentityHashMap();
                        MultiPart multiPart;
                        if (blockModelDefinition.isMultiPart()) {
                            multiPart = blockModelDefinition.getMultiPart();
                            immutableList.forEach(
                                blockState -> map3.put(blockState, Pair.of(multiPart, () -> ModelBakery.ModelGroupKey.create(blockState, multiPart, list)))
                            );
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
                                                    Pair<UnbakedModel, Supplier<ModelBakery.ModelGroupKey>> pair2xx = map3.put(
                                                        blockState,
                                                        Pair.of(multiVariant, () -> ModelBakery.ModelGroupKey.create(blockState, multiVariant, list))
                                                    );
                                                    if (pair2xx != null && pair2xx.getFirst() != multiPart) {
                                                        map3.put(blockState, pair);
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
                                            exception.getMessage()
                                        );
                                    }
                                }
                            );
                        map2.putAll(map3);
                    }
                } catch (ModelBakery.BlockStateDefinitionException blockStateDefinitionException) {
                    throw blockStateDefinitionException;
                } catch (Exception exception) {
                    throw new ModelBakery.BlockStateDefinitionException(
                        String.format(Locale.ROOT, "Exception loading blockstate definition: '%s': %s", resourceLocation3, exception)
                    );
                } finally {
                    Map<ModelBakery.ModelGroupKey, Set<BlockState>> map5 = Maps.newHashMap();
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
                                map5.computeIfAbsent(modelGroupKeyx, modelGroupKeyxx -> Sets.newIdentityHashSet()).add(blockState);
                            } catch (Exception exception) {
                                LOGGER.warn("Exception evaluating model definition: '{}'", modelResourceLocationx, exception);
                            }
                        }
                    );
                    map5.forEach((modelGroupKeyx, set) -> {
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
        blockStates.forEach(state -> this.modelGroups.put(state, i));
    }

    private BlockModel loadBlockModel(ResourceLocation location) throws IOException {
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

            Reader reader = new StringReader(string3);
            BlockModel blockModel = BlockModel.fromStream(reader);
            blockModel.name = location.toString();
            return blockModel;
        } else {
            ResourceLocation resourceLocation = MODEL_LISTER.idToFile(location);
            BlockModel blockModel2 = this.modelResources.get(resourceLocation);
            if (blockModel2 == null) {
                throw new FileNotFoundException(resourceLocation.toString());
            }

            blockModel2.name = location.toString();
            return blockModel2;
        }
    }

    public Map<ResourceLocation, BakedModel> getBakedTopLevelModels() {
        return this.bakedTopLevelModels;
    }

    public Object2IntMap<BlockState> getModelGroups() {
        return this.modelGroups;
    }

    @Environment(EnvType.CLIENT)
    record BakedCacheKey(ResourceLocation id, Transformation transformation, boolean isUvLocked) {
    }

    @Environment(EnvType.CLIENT)
    static class BlockStateDefinitionException extends RuntimeException {
        public BlockStateDefinitionException(String message) {
            super(message);
        }
    }

    @Environment(EnvType.CLIENT)
    public record LoadedJson(String source, JsonElement data) {
    }

    @Environment(EnvType.CLIENT)
    class ModelBakerImpl implements ModelBaker {
        private final Function<Material, TextureAtlasSprite> modelTextureGetter;

        ModelBakerImpl(BiFunction<ResourceLocation, Material, TextureAtlasSprite> biFunction, ResourceLocation resourceLocation) {
            this.modelTextureGetter = material -> biFunction.apply(resourceLocation, material);
        }

        @Override
        public UnbakedModel getModel(ResourceLocation location) {
            return ModelBakery.this.getModel(location);
        }

        @Override
        public BakedModel bake(ResourceLocation location, ModelState transform) {
            ModelBakery.BakedCacheKey bakedCacheKey = new ModelBakery.BakedCacheKey(location, transform.getRotation(), transform.isUvLocked());
            BakedModel bakedModel = ModelBakery.this.bakedCache.get(bakedCacheKey);
            if (bakedModel != null) {
                return bakedModel;
            } else {
                UnbakedModel unbakedModel = this.getModel(location);
                if (unbakedModel instanceof BlockModel blockModel && blockModel.getRootModel() == ModelBakery.GENERATION_MARKER) {
                    return ModelBakery.ITEM_MODEL_GENERATOR
                        .generateBlockModel(this.modelTextureGetter, blockModel)
                        .bake(this, blockModel, this.modelTextureGetter, transform, location, false);
                } else {
                    BakedModel bakedModel2 = unbakedModel.bake(this, this.modelTextureGetter, transform, location);
                    ModelBakery.this.bakedCache.put(bakedCacheKey, bakedModel2);
                    return bakedModel2;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class ModelGroupKey {
        private final List<UnbakedModel> models;
        private final List<Object> coloringValues;

        public ModelGroupKey(List<UnbakedModel> models, List<Object> coloringValues) {
            this.models = models;
            this.coloringValues = coloringValues;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else {
                return !(other instanceof ModelBakery.ModelGroupKey modelGroupKey)
                    ? false
                    : Objects.equals(this.models, modelGroupKey.models) && Objects.equals(this.coloringValues, modelGroupKey.coloringValues);
            }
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

