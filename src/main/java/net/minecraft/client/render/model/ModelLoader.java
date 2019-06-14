package net.minecraft.client.render.model;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.block.BlockModels;
import net.minecraft.client.render.model.json.ItemModelGenerator;
import net.minecraft.client.render.model.json.JsonUnbakedModel;
import net.minecraft.client.render.model.json.ModelVariantMap;
import net.minecraft.client.texture.MissingSprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.state.StateFactory;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.SystemUtil;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.util.registry.Registry;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.tuple.Triple;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ModelLoader {
    public static final Identifier FIRE_0 = new Identifier("block/fire_0");
    public static final Identifier FIRE_1 = new Identifier("block/fire_1");
    public static final Identifier LAVA_FLOW = new Identifier("block/lava_flow");
    public static final Identifier WATER_FLOW = new Identifier("block/water_flow");
    public static final Identifier WATER_OVERLAY = new Identifier("block/water_overlay");
    public static final Identifier DESTROY_STAGE_0 = new Identifier("block/destroy_stage_0");
    public static final Identifier DESTROY_STAGE_1 = new Identifier("block/destroy_stage_1");
    public static final Identifier DESTROY_STAGE_2 = new Identifier("block/destroy_stage_2");
    public static final Identifier DESTROY_STAGE_3 = new Identifier("block/destroy_stage_3");
    public static final Identifier DESTROY_STAGE_4 = new Identifier("block/destroy_stage_4");
    public static final Identifier DESTROY_STAGE_5 = new Identifier("block/destroy_stage_5");
    public static final Identifier DESTROY_STAGE_6 = new Identifier("block/destroy_stage_6");
    public static final Identifier DESTROY_STAGE_7 = new Identifier("block/destroy_stage_7");
    public static final Identifier DESTROY_STAGE_8 = new Identifier("block/destroy_stage_8");
    public static final Identifier DESTROY_STAGE_9 = new Identifier("block/destroy_stage_9");
    private static final Set<Identifier> DEFAULT_TEXTURES = Sets.newHashSet(
        WATER_FLOW,
        LAVA_FLOW,
        WATER_OVERLAY,
        FIRE_0,
        FIRE_1,
        DESTROY_STAGE_0,
        DESTROY_STAGE_1,
        DESTROY_STAGE_2,
        DESTROY_STAGE_3,
        DESTROY_STAGE_4,
        DESTROY_STAGE_5,
        DESTROY_STAGE_6,
        DESTROY_STAGE_7,
        DESTROY_STAGE_8,
        DESTROY_STAGE_9,
        new Identifier("item/empty_armor_slot_helmet"),
        new Identifier("item/empty_armor_slot_chestplate"),
        new Identifier("item/empty_armor_slot_leggings"),
        new Identifier("item/empty_armor_slot_boots"),
        new Identifier("item/empty_armor_slot_shield")
    );
    private static final Logger LOGGER = LogManager.getLogger();
    public static final ModelIdentifier field_5374 = new ModelIdentifier("builtin/missing", "missing");
    @VisibleForTesting
    public static final String MISSING_DEFINITION = ("{    'textures': {       'particle': '"
            + MissingSprite.getMissingSpriteId().getPath()
            + "',       'missingno': '"
            + MissingSprite.getMissingSpriteId().getPath()
            + "'    },    'elements': [         {  'from': [ 0, 0, 0 ],            'to': [ 16, 16, 16 ],            'faces': {                'down':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'down',  'texture': '#missingno' },                'up':    { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'up',    'texture': '#missingno' },                'north': { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'north', 'texture': '#missingno' },                'south': { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'south', 'texture': '#missingno' },                'west':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'west',  'texture': '#missingno' },                'east':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'east',  'texture': '#missingno' }            }        }    ]}")
        .replace('\'', '"');
    private static final Map<String, String> BUILTIN_MODEL_DEFINITIONS = Maps.newHashMap(ImmutableMap.of("missing", MISSING_DEFINITION));
    private static final Splitter COMMA_SPLITTER = Splitter.on(',');
    private static final Splitter KEY_VALUE_SPLITTER = Splitter.on('=').limit(2);
    public static final JsonUnbakedModel GENERATION_MARKER = SystemUtil.consume(
        JsonUnbakedModel.deserialize("{}"), jsonUnbakedModel -> jsonUnbakedModel.id = "generation marker"
    );
    public static final JsonUnbakedModel BLOCK_ENTITY_MARKER = SystemUtil.consume(
        JsonUnbakedModel.deserialize("{}"), jsonUnbakedModel -> jsonUnbakedModel.id = "block entity marker"
    );
    private static final StateFactory<Block, BlockState> ITEM_FRAME_STATE_FACTORY = new StateFactory.Builder<Block, BlockState>(Blocks.field_10124)
        .method_11667(BooleanProperty.of("map"))
        .build(BlockState::new);
    private static final ItemModelGenerator ITEM_MODEL_GENERATOR = new ItemModelGenerator();
    private static final Map<Identifier, StateFactory<Block, BlockState>> STATIC_DEFINITIONS = ImmutableMap.of(
        new Identifier("item_frame"), ITEM_FRAME_STATE_FACTORY
    );
    private final ResourceManager resourceManager;
    private final SpriteAtlasTexture spriteAtlas;
    private final Set<Identifier> modelsToLoad = Sets.newHashSet();
    private final ModelVariantMap.DeserializationContext variantMapDeserializationContext = new ModelVariantMap.DeserializationContext();
    private final Map<Identifier, UnbakedModel> unbakedModels = Maps.newHashMap();
    private final Map<Triple<Identifier, ModelRotation, Boolean>, BakedModel> bakedModelCache = Maps.newHashMap();
    private final Map<Identifier, UnbakedModel> modelsToBake = Maps.newHashMap();
    private final Map<Identifier, BakedModel> bakedModels = Maps.newHashMap();
    private final SpriteAtlasTexture.Data spriteAtlasData;

    public ModelLoader(ResourceManager resourceManager, SpriteAtlasTexture spriteAtlasTexture, Profiler profiler) {
        this.resourceManager = resourceManager;
        this.spriteAtlas = spriteAtlasTexture;
        profiler.push("missing_model");

        try {
            this.unbakedModels.put(field_5374, this.loadModelFromJson(field_5374));
            this.method_4727(field_5374);
        } catch (IOException iOException) {
            LOGGER.error("Error loading missing model, should never happen :(", iOException);
            throw new RuntimeException(iOException);
        }

        profiler.swap("static_definitions");
        STATIC_DEFINITIONS.forEach(
            (identifier, stateFactory) -> stateFactory.getStates().forEach(blockState -> this.method_4727(BlockModels.method_3336(identifier, blockState)))
        );
        profiler.swap("blocks");

        for (Block block : Registry.BLOCK) {
            block.method_9595().getStates().forEach(blockState -> this.method_4727(BlockModels.method_3340(blockState)));
        }

        profiler.swap("items");

        for (Identifier identifier : Registry.ITEM.getIds()) {
            this.method_4727(new ModelIdentifier(identifier, "inventory"));
        }

        profiler.swap("special");
        this.method_4727(new ModelIdentifier("minecraft:trident_in_hand#inventory"));
        profiler.swap("textures");
        Set<String> set = Sets.newLinkedHashSet();
        Set<Identifier> set2 = this.modelsToBake
            .values()
            .stream()
            .flatMap(unbakedModel -> unbakedModel.getTextureDependencies(this::method_4726, set).stream())
            .collect(Collectors.toSet());
        set2.addAll(DEFAULT_TEXTURES);
        set.forEach(string -> LOGGER.warn("Unable to resolve texture reference: {}", string));
        profiler.swap("stitching");
        this.spriteAtlasData = this.spriteAtlas.stitch(this.resourceManager, set2, profiler);
        profiler.pop();
    }

    public void upload(Profiler profiler) {
        profiler.push("atlas");
        this.spriteAtlas.upload(this.spriteAtlasData);
        profiler.swap("baking");
        this.modelsToBake.keySet().forEach(identifier -> {
            BakedModel bakedModel = null;

            try {
                bakedModel = this.method_15878(identifier, ModelRotation.field_5350);
            } catch (Exception exception) {
                LOGGER.warn("Unable to bake model: '{}': {}", identifier, exception);
            }

            if (bakedModel != null) {
                this.bakedModels.put(identifier, bakedModel);
            }
        });
        profiler.pop();
    }

    private static Predicate<BlockState> stateKeyToPredicate(StateFactory<Block, BlockState> stateFactory, String string) {
        Map<Property<?>, Comparable<?>> map = Maps.newHashMap();

        for (String string2 : COMMA_SPLITTER.split(string)) {
            Iterator<String> iterator = KEY_VALUE_SPLITTER.split(string2).iterator();
            if (iterator.hasNext()) {
                String string3 = iterator.next();
                Property<?> property = stateFactory.method_11663(string3);
                if (property != null && iterator.hasNext()) {
                    String string4 = iterator.next();
                    Comparable<?> comparable = getPropertyValue((Property<Comparable<?>>)property, string4);
                    if (comparable == null) {
                        throw new RuntimeException("Unknown value: '" + string4 + "' for blockstate property: '" + string3 + "' " + property.getValues());
                    }

                    map.put(property, comparable);
                } else if (!string3.isEmpty()) {
                    throw new RuntimeException("Unknown blockstate property: '" + string3 + "'");
                }
            }
        }

        Block block = stateFactory.getBaseObject();
        return blockState -> {
            if (blockState != null && block == blockState.getBlock()) {
                for (Entry<Property<?>, Comparable<?>> entry : map.entrySet()) {
                    if (!Objects.equals(blockState.method_11654(entry.getKey()), entry.getValue())) {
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
    static <T extends Comparable<T>> T getPropertyValue(Property<T> property, String string) {
        return property.getValue(string).orElse(null);
    }

    public UnbakedModel method_4726(Identifier identifier) {
        if (this.unbakedModels.containsKey(identifier)) {
            return this.unbakedModels.get(identifier);
        }

        if (this.modelsToLoad.contains(identifier)) {
            throw new IllegalStateException("Circular reference while loading " + identifier);
        }

        this.modelsToLoad.add(identifier);
        UnbakedModel unbakedModel = this.unbakedModels.get(field_5374);

        while (!this.modelsToLoad.isEmpty()) {
            Identifier identifier2 = this.modelsToLoad.iterator().next();

            try {
                if (!this.unbakedModels.containsKey(identifier2)) {
                    this.loadModel(identifier2);
                }
            } catch (ModelLoader.ModelLoaderException modelLoaderException) {
                LOGGER.warn(modelLoaderException.getMessage());
                this.unbakedModels.put(identifier2, unbakedModel);
            } catch (Exception exception) {
                LOGGER.warn("Unable to load model: '{}' referenced from: {}: {}", identifier2, identifier, exception);
                this.unbakedModels.put(identifier2, unbakedModel);
            } finally {
                this.modelsToLoad.remove(identifier2);
            }
        }

        return this.unbakedModels.getOrDefault(identifier, unbakedModel);
    }

    private void loadModel(Identifier identifier) throws Exception {
        if (!(identifier instanceof ModelIdentifier)) {
            this.method_4729(identifier, this.loadModelFromJson(identifier));
        } else {
            ModelIdentifier modelIdentifier = (ModelIdentifier)identifier;
            if (Objects.equals(modelIdentifier.getVariant(), "inventory")) {
                Identifier identifier2 = new Identifier(identifier.getNamespace(), "item/" + identifier.getPath());
                JsonUnbakedModel jsonUnbakedModel = this.loadModelFromJson(identifier2);
                this.method_4729(modelIdentifier, jsonUnbakedModel);
                this.unbakedModels.put(identifier2, jsonUnbakedModel);
            } else {
                Identifier identifier3 = new Identifier(identifier.getNamespace(), identifier.getPath());
                StateFactory<Block, BlockState> stateFactory = Optional.ofNullable(STATIC_DEFINITIONS.get(identifier3))
                    .orElseGet(() -> Registry.BLOCK.get(identifier3).method_9595());
                this.variantMapDeserializationContext.setStateFactory(stateFactory);
                ImmutableList<BlockState> immutableList = stateFactory.getStates();
                Map<ModelIdentifier, BlockState> map = Maps.newHashMap();
                immutableList.forEach(blockState -> {
                    BlockState var10000 = map.put(BlockModels.method_3336(identifier3, blockState), blockState);
                });
                Map<BlockState, UnbakedModel> map2 = Maps.newHashMap();
                Identifier identifier4 = new Identifier(identifier.getNamespace(), "blockstates/" + identifier.getPath() + ".json");

                try {
                    List<Pair<String, ModelVariantMap>> list;
                    try {
                        list = this.resourceManager
                            .getAllResources(identifier4)
                            .stream()
                            .map(
                                resource -> {
                                    try (InputStream inputStream = resource.getInputStream()) {
                                        return Pair.of(
                                            resource.getResourcePackName(),
                                            ModelVariantMap.deserialize(
                                                this.variantMapDeserializationContext, new InputStreamReader(inputStream, StandardCharsets.UTF_8)
                                            )
                                        );
                                    } catch (Exception exception) {
                                        throw new ModelLoader.ModelLoaderException(
                                            String.format(
                                                "Exception loading blockstate definition: '%s' in resourcepack: '%s': %s",
                                                resource.getId(),
                                                resource.getResourcePackName(),
                                                exceptionx.getMessage()
                                            )
                                        );
                                    }
                                }
                            )
                            .collect(Collectors.toList());
                    } catch (IOException iOException) {
                        LOGGER.warn("Exception loading blockstate definition: {}: {}", identifier4, iOException);
                        return;
                    }

                    for (Pair<String, ModelVariantMap> pair : list) {
                        ModelVariantMap modelVariantMap = pair.getSecond();
                        Map<BlockState, UnbakedModel> map3 = Maps.newIdentityHashMap();
                        UnbakedModel unbakedModel2;
                        if (modelVariantMap.hasMultipartModel()) {
                            unbakedModel2 = modelVariantMap.method_3421();
                            immutableList.forEach(blockState -> {
                                UnbakedModel var10000 = map3.put(blockState, unbakedModel2);
                            });
                        } else {
                            unbakedModel2 = null;
                        }

                        modelVariantMap.getVariantMap()
                            .forEach(
                                (string, weightedUnbakedModel) -> {
                                    try {
                                        immutableList.stream()
                                            .filter(stateKeyToPredicate(stateFactory, string))
                                            .forEach(
                                                blockState -> {
                                                    UnbakedModel unbakedModel2x = map3.put(blockState, weightedUnbakedModel);
                                                    if (unbakedModel2x != null && unbakedModel2x != unbakedModel2) {
                                                        map3.put(blockState, this.unbakedModels.get(field_5374));
                                                        throw new RuntimeException(
                                                            "Overlapping definition with: "
                                                                + modelVariantMap.getVariantMap()
                                                                    .entrySet()
                                                                    .stream()
                                                                    .filter(entry -> entry.getValue() == unbakedModel2)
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
                                            identifier4,
                                            pair.getFirst(),
                                            string,
                                            exceptionx.getMessage()
                                        );
                                    }
                                }
                            );
                        map2.putAll(map3);
                    }
                } catch (ModelLoader.ModelLoaderException modelLoaderException) {
                    throw modelLoaderException;
                } catch (Exception exception) {
                    throw new ModelLoader.ModelLoaderException(String.format("Exception loading blockstate definition: '%s': %s", identifier4, exception));
                } finally {
                    Iterator var16 = map.entrySet().iterator();

                    while (true) {
                        if (!var16.hasNext()) {
                            ;
                        } else {
                            Entry<ModelIdentifier, BlockState> entry3 = (Entry<ModelIdentifier, BlockState>)var16.next();
                            UnbakedModel unbakedModel5 = map2.get(entry3.getValue());
                            if (unbakedModel5 == null) {
                                LOGGER.warn("Exception loading blockstate definition: '{}' missing model for variant: '{}'", identifier4, entry3.getKey());
                                unbakedModel5 = this.unbakedModels.get(field_5374);
                            }

                            this.method_4729(entry3.getKey(), unbakedModel5);
                        }
                    }
                }
            }
        }
    }

    private void method_4729(Identifier identifier, UnbakedModel unbakedModel) {
        this.unbakedModels.put(identifier, unbakedModel);
        this.modelsToLoad.addAll(unbakedModel.getModelDependencies());
    }

    private void method_4727(ModelIdentifier modelIdentifier) {
        UnbakedModel unbakedModel = this.method_4726(modelIdentifier);
        this.unbakedModels.put(modelIdentifier, unbakedModel);
        this.modelsToBake.put(modelIdentifier, unbakedModel);
    }

    @Nullable
    public BakedModel method_15878(Identifier identifier, ModelBakeSettings modelBakeSettings) {
        Triple<Identifier, ModelRotation, Boolean> triple = Triple.of(identifier, modelBakeSettings.getRotation(), modelBakeSettings.isUvLocked());
        if (this.bakedModelCache.containsKey(triple)) {
            return this.bakedModelCache.get(triple);
        }

        UnbakedModel unbakedModel = this.method_4726(identifier);
        if (unbakedModel instanceof JsonUnbakedModel) {
            JsonUnbakedModel jsonUnbakedModel = (JsonUnbakedModel)unbakedModel;
            if (jsonUnbakedModel.getRootModel() == GENERATION_MARKER) {
                return ITEM_MODEL_GENERATOR.create(this.spriteAtlas::method_4608, jsonUnbakedModel)
                    .method_3446(this, jsonUnbakedModel, this.spriteAtlas::method_4608, modelBakeSettings);
            }
        }

        BakedModel bakedModel = unbakedModel.bake(this, this.spriteAtlas::method_4608, modelBakeSettings);
        this.bakedModelCache.put(triple, bakedModel);
        return bakedModel;
    }

    private JsonUnbakedModel loadModelFromJson(Identifier identifier) throws IOException {
        Reader reader = null;
        Resource resource = null;

        try {
            String string = identifier.getPath();
            if ("builtin/generated".equals(string)) {
                return GENERATION_MARKER;
            }

            if ("builtin/entity".equals(string)) {
                return BLOCK_ENTITY_MARKER;
            }

            if (string.startsWith("builtin/")) {
                String string2 = string.substring("builtin/".length());
                String string3 = BUILTIN_MODEL_DEFINITIONS.get(string2);
                if (string3 == null) {
                    throw new FileNotFoundException(identifier.toString());
                }

                reader = new StringReader(string3);
            } else {
                resource = this.resourceManager.getResource(new Identifier(identifier.getNamespace(), "models/" + identifier.getPath() + ".json"));
                reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8);
            }

            JsonUnbakedModel jsonUnbakedModel = JsonUnbakedModel.deserialize(reader);
            jsonUnbakedModel.id = identifier.toString();
            return jsonUnbakedModel;
        } finally {
            IOUtils.closeQuietly(reader);
            IOUtils.closeQuietly(resource);
        }
    }

    public Map<Identifier, BakedModel> getBakedModelMap() {
        return this.bakedModels;
    }

    @Environment(EnvType.CLIENT)
    static class ModelLoaderException extends RuntimeException {
        public ModelLoaderException(String string) {
            super(string);
        }
    }
}

