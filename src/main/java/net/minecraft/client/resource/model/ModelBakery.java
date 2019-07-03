package net.minecraft.client.resource.model;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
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
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockModelShaper;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.client.render.model.block.BlockModel;
import net.minecraft.client.render.model.block.BlockModelDefinition;
import net.minecraft.client.render.model.block.ItemModelGenerator;
import net.minecraft.client.render.model.block.Model;
import net.minecraft.client.render.model.block.ModelState;
import net.minecraft.client.render.model.block.MultiPart;
import net.minecraft.client.render.model.block.Selector;
import net.minecraft.client.render.texture.MissingTextureAtlasSprite;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.world.color.BlockColors;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Property;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.util.Utils;
import net.minecraft.util.registry.Registry;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.tuple.Triple;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ModelBakery {
    public static final Identifier FIRE_0_LOCATION = new Identifier("block/fire_0");
    public static final Identifier FIRE_1_LOCATION = new Identifier("block/fire_1");
    public static final Identifier LAVA_FLOW_LOCATION = new Identifier("block/lava_flow");
    public static final Identifier WATER_FLOW_LOCATION = new Identifier("block/water_flow");
    public static final Identifier WATER_OVERLAY_LOCATION = new Identifier("block/water_overlay");
    public static final Identifier MINING_PROGRESS_0_LOCATION = new Identifier("block/destroy_stage_0");
    public static final Identifier MINING_PROGRESS_1_LOCATION = new Identifier("block/destroy_stage_1");
    public static final Identifier MINING_PROGRESS_2_LOCATION = new Identifier("block/destroy_stage_2");
    public static final Identifier MINING_PROGRESS_3_LOCATION = new Identifier("block/destroy_stage_3");
    public static final Identifier MINING_PROGRESS_4_LOCATION = new Identifier("block/destroy_stage_4");
    public static final Identifier MINING_PROGRESS_5_LOCATION = new Identifier("block/destroy_stage_5");
    public static final Identifier MINING_PROGRESS_6_LOCATION = new Identifier("block/destroy_stage_6");
    public static final Identifier MINING_PROGRESS_7_LOCATION = new Identifier("block/destroy_stage_7");
    public static final Identifier MINING_PROGRESS_8_LOCATION = new Identifier("block/destroy_stage_8");
    public static final Identifier MINING_PROGRESS_9_LOCATION = new Identifier("block/destroy_stage_9");
    private static final Set<Identifier> UNREFERENCED_TEXTURES = Sets.newHashSet(
        WATER_FLOW_LOCATION,
        LAVA_FLOW_LOCATION,
        WATER_OVERLAY_LOCATION,
        FIRE_0_LOCATION,
        FIRE_1_LOCATION,
        MINING_PROGRESS_0_LOCATION,
        MINING_PROGRESS_1_LOCATION,
        MINING_PROGRESS_2_LOCATION,
        MINING_PROGRESS_3_LOCATION,
        MINING_PROGRESS_4_LOCATION,
        MINING_PROGRESS_5_LOCATION,
        MINING_PROGRESS_6_LOCATION,
        MINING_PROGRESS_7_LOCATION,
        MINING_PROGRESS_8_LOCATION,
        MINING_PROGRESS_9_LOCATION,
        new Identifier("item/empty_armor_slot_helmet"),
        new Identifier("item/empty_armor_slot_chestplate"),
        new Identifier("item/empty_armor_slot_leggings"),
        new Identifier("item/empty_armor_slot_boots"),
        new Identifier("item/empty_armor_slot_shield")
    );
    private static final Logger LOGGER = LogManager.getLogger();
    public static final ModelIdentifier MISSING = new ModelIdentifier("builtin/missing", "missing");
    @VisibleForTesting
    public static final String MISSING_MODEL_MESH = ("{    'textures': {       'particle': '"
            + MissingTextureAtlasSprite.getLocation().getPath()
            + "',       'missingno': '"
            + MissingTextureAtlasSprite.getLocation().getPath()
            + "'    },    'elements': [         {  'from': [ 0, 0, 0 ],            'to': [ 16, 16, 16 ],            'faces': {                'down':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'down',  'texture': '#missingno' },                'up':    { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'up',    'texture': '#missingno' },                'north': { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'north', 'texture': '#missingno' },                'south': { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'south', 'texture': '#missingno' },                'west':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'west',  'texture': '#missingno' },                'east':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'east',  'texture': '#missingno' }            }        }    ]}")
        .replace('\'', '"');
    private static final Map<String, String> BUILT_IN = Maps.newHashMap(ImmutableMap.of("missing", MISSING_MODEL_MESH));
    private static final Splitter f_17359291 = Splitter.on(',');
    private static final Splitter f_60761195 = Splitter.on('=').limit(2);
    public static final BlockModel GENERATION_MARKER = Utils.make(BlockModel.fromJson("{}"), blockModel -> blockModel.name = "generation marker");
    public static final BlockModel BLOCK_ENTITY_MARKER = Utils.make(BlockModel.fromJson("{}"), blockModel -> blockModel.name = "block entity marker");
    private static final StateDefinition<Block, BlockState> f_17759525 = new StateDefinition.Builder<Block, BlockState>(Blocks.AIR)
        .add(BooleanProperty.of("map"))
        .build(BlockState::new);
    private static final ItemModelGenerator f_32778859 = new ItemModelGenerator();
    private static final Map<Identifier, StateDefinition<Block, BlockState>> STATIC_DEFINITIONS = ImmutableMap.of(new Identifier("item_frame"), f_17759525);
    private final ResourceManager resourceManager;
    private final TextureAtlas blockAtlas;
    private final BlockColors f_05584901;
    private final Set<Identifier> loadingStack = Sets.newHashSet();
    private final BlockModelDefinition.Context context = new BlockModelDefinition.Context();
    private final Map<Identifier, Model> modelDefinitions = Maps.newHashMap();
    private final Map<Triple<Identifier, ModelRotation, Boolean>, BakedModel> f_79979151 = Maps.newHashMap();
    private final Map<Identifier, Model> f_43818796 = Maps.newHashMap();
    private final Map<Identifier, BakedModel> bakedRegistry = Maps.newHashMap();
    private final TextureAtlas.C_59162852 f_95865926;
    private int f_89853333 = 1;
    private final Object2IntMap<BlockState> f_55787915 = Utils.make(
        new Object2IntOpenHashMap<>(), object2IntOpenHashMap -> object2IntOpenHashMap.defaultReturnValue(-1)
    );

    public ModelBakery(ResourceManager resourceManager, TextureAtlas textureAtlas, BlockColors blockColors, C_74621486 c_74621486) {
        this.resourceManager = resourceManager;
        this.blockAtlas = textureAtlas;
        this.f_05584901 = blockColors;
        c_74621486.push("missing_model");

        try {
            this.modelDefinitions.put(MISSING, this.loadBlockModel(MISSING));
            this.addModel(MISSING);
        } catch (IOException iOException) {
            LOGGER.error("Error loading missing model, should never happen :(", iOException);
            throw new RuntimeException(iOException);
        }

        c_74621486.swap("static_definitions");
        STATIC_DEFINITIONS.forEach(
            (identifier, stateDefinition) -> stateDefinition.all()
                .forEach(blockState -> this.addModel(BlockModelShaper.getModelLocation(identifier, blockState)))
        );
        c_74621486.swap("blocks");

        for (Block block : Registry.BLOCK) {
            block.stateDefinition().all().forEach(blockState -> this.addModel(BlockModelShaper.getModelLocation(blockState)));
        }

        c_74621486.swap("items");

        for (Identifier identifier : Registry.ITEM.keySet()) {
            this.addModel(new ModelIdentifier(identifier, "inventory"));
        }

        c_74621486.swap("special");
        this.addModel(new ModelIdentifier("minecraft:trident_in_hand#inventory"));
        c_74621486.swap("textures");
        Set<String> set = Sets.newLinkedHashSet();
        Set<Identifier> set2 = this.f_43818796
            .values()
            .stream()
            .flatMap(model -> model.getOverrideModels(this::getModel, set).stream())
            .collect(Collectors.toSet());
        set2.addAll(UNREFERENCED_TEXTURES);
        set.forEach(string -> LOGGER.warn("Unable to resolve texture reference: {}", string));
        c_74621486.swap("stitching");
        this.f_95865926 = this.blockAtlas.m_29655603(this.resourceManager, set2, c_74621486);
        c_74621486.pop();
    }

    public void m_61511164(C_74621486 c_74621486) {
        c_74621486.push("atlas");
        this.blockAtlas.m_70235832(this.f_95865926);
        c_74621486.swap("baking");
        this.f_43818796.keySet().forEach(identifier -> {
            BakedModel bakedModel = null;

            try {
                bakedModel = this.m_93851267(identifier, ModelRotation.X0_Y0);
            } catch (Exception exception) {
                LOGGER.warn("Unable to bake model: '{}': {}", identifier, exception);
            }

            if (bakedModel != null) {
                this.bakedRegistry.put(identifier, bakedModel);
            }
        });
        c_74621486.pop();
    }

    private static Predicate<BlockState> m_48600667(StateDefinition<Block, BlockState> stateDefinition, String string) {
        Map<Property<?>, Comparable<?>> map = Maps.newHashMap();

        for (String string2 : f_17359291.split(string)) {
            Iterator<String> iterator = f_60761195.split(string2).iterator();
            if (iterator.hasNext()) {
                String string3 = iterator.next();
                Property<?> property = stateDefinition.getProperty(string3);
                if (property != null && iterator.hasNext()) {
                    String string4 = iterator.next();
                    Comparable<?> comparable = m_83784893((Property<Comparable<?>>)property, string4);
                    if (comparable == null) {
                        throw new RuntimeException("Unknown value: '" + string4 + "' for blockstate property: '" + string3 + "' " + property.values());
                    }

                    map.put(property, comparable);
                } else if (!string3.isEmpty()) {
                    throw new RuntimeException("Unknown blockstate property: '" + string3 + "'");
                }
            }
        }

        Block block = stateDefinition.owner();
        return blockState -> {
            if (blockState != null && block == blockState.getBlock()) {
                for (Entry<Property<?>, Comparable<?>> entry : map.entrySet()) {
                    if (!Objects.equals(blockState.get(entry.getKey()), entry.getValue())) {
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
    static <T extends Comparable<T>> T m_83784893(Property<T> property, String string) {
        return property.getValue(string).orElse(null);
    }

    public Model getModel(Identifier identifier) {
        if (this.modelDefinitions.containsKey(identifier)) {
            return this.modelDefinitions.get(identifier);
        }

        if (this.loadingStack.contains(identifier)) {
            throw new IllegalStateException("Circular reference while loading " + identifier);
        }

        this.loadingStack.add(identifier);
        Model model = this.modelDefinitions.get(MISSING);

        while (!this.loadingStack.isEmpty()) {
            Identifier identifier2 = this.loadingStack.iterator().next();

            try {
                if (!this.modelDefinitions.containsKey(identifier2)) {
                    this.loadModel(identifier2);
                }
            } catch (ModelBakery.BlockStateDefinitionException blockStateDefinitionException) {
                LOGGER.warn(blockStateDefinitionException.getMessage());
                this.modelDefinitions.put(identifier2, model);
            } catch (Exception exception) {
                LOGGER.warn("Unable to load model: '{}' referenced from: {}: {}", identifier2, identifier, exception);
                this.modelDefinitions.put(identifier2, model);
            } finally {
                this.loadingStack.remove(identifier2);
            }
        }

        return this.modelDefinitions.getOrDefault(identifier, model);
    }

    private void loadModel(Identifier identifier) throws Exception {
        if (!(identifier instanceof ModelIdentifier)) {
            this.addAndLoadOverrides(identifier, this.loadBlockModel(identifier));
        } else {
            ModelIdentifier modelIdentifier = (ModelIdentifier)identifier;
            if (Objects.equals(modelIdentifier.getVariant(), "inventory")) {
                Identifier identifier2 = new Identifier(identifier.getNamespace(), "item/" + identifier.getPath());
                BlockModel blockModel = this.loadBlockModel(identifier2);
                this.addAndLoadOverrides(modelIdentifier, blockModel);
                this.modelDefinitions.put(identifier2, blockModel);
            } else {
                Identifier identifier3 = new Identifier(identifier.getNamespace(), identifier.getPath());
                StateDefinition<Block, BlockState> stateDefinition = Optional.ofNullable(STATIC_DEFINITIONS.get(identifier3))
                    .orElseGet(() -> Registry.BLOCK.getOrDefault(identifier3).stateDefinition());
                this.context.setDefinition(stateDefinition);
                List<Property<?>> list = ImmutableList.copyOf(this.f_05584901.m_98481845(stateDefinition.owner()));
                ImmutableList<BlockState> immutableList = stateDefinition.all();
                Map<ModelIdentifier, BlockState> map = Maps.newHashMap();
                immutableList.forEach(blockState -> {
                    BlockState var10000 = map.put(BlockModelShaper.getModelLocation(identifier3, blockState), blockState);
                });
                Map<BlockState, Pair<Model, Supplier<ModelBakery.C_61156392>>> map2 = Maps.newHashMap();
                Identifier identifier4 = new Identifier(identifier.getNamespace(), "blockstates/" + identifier.getPath() + ".json");
                Model model = this.modelDefinitions.get(MISSING);
                ModelBakery.C_61156392 c_61156392 = new ModelBakery.C_61156392(ImmutableList.of(model), ImmutableList.of());
                Pair<Model, Supplier<ModelBakery.C_61156392>> pair = Pair.of(model, () -> c_61156392);

                try {
                    List<Pair<String, BlockModelDefinition>> list2;
                    try {
                        list2 = this.resourceManager
                            .getResources(identifier4)
                            .stream()
                            .map(
                                resource -> {
                                    try (InputStream inputStream = resource.asStream()) {
                                        return Pair.of(
                                            resource.getSourceName(),
                                            BlockModelDefinition.fromJson(this.context, new InputStreamReader(inputStream, StandardCharsets.UTF_8))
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
                        LOGGER.warn("Exception loading blockstate definition: {}: {}", identifier4, iOException);
                        return;
                    }

                    for (Pair<String, BlockModelDefinition> pair2 : list2) {
                        BlockModelDefinition blockModelDefinition = pair2.getSecond();
                        Map<BlockState, Pair<Model, Supplier<ModelBakery.C_61156392>>> map4 = Maps.newIdentityHashMap();
                        MultiPart multiPart;
                        if (blockModelDefinition.hasMultiPart()) {
                            multiPart = blockModelDefinition.getMultiPart();
                            immutableList.forEach(blockState -> {
                                Pair var10000 = map4.put(blockState, Pair.of(multiPart, () -> ModelBakery.C_61156392.m_16433053(blockState, multiPart, list)));
                            });
                        } else {
                            multiPart = null;
                        }

                        blockModelDefinition.getMultiVariants()
                            .forEach(
                                (string, multiVariant) -> {
                                    try {
                                        immutableList.stream()
                                            .filter(m_48600667(stateDefinition, string))
                                            .forEach(
                                                blockState -> {
                                                    Pair<Model, Supplier<ModelBakery.C_61156392>> pair2xx = map4.put(
                                                        blockState,
                                                        Pair.of(multiVariant, () -> ModelBakery.C_61156392.m_92775884(blockState, multiVariant, list))
                                                    );
                                                    if (pair2xx != null && pair2xx.getFirst() != multiPart) {
                                                        map4.put(blockState, pair);
                                                        throw new RuntimeException(
                                                            "Overlapping definition with: "
                                                                + blockModelDefinition.getMultiVariants()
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
                                            identifier4,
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
                        String.format("Exception loading blockstate definition: '%s': %s", identifier4, exception)
                    );
                } finally {
                    Map<ModelBakery.C_61156392, Set<BlockState>> map6 = Maps.newHashMap();
                    map.forEach((modelIdentifierx, blockState) -> {
                        Pair<Model, Supplier<ModelBakery.C_61156392>> pair2x = map2.get(blockState);
                        if (pair2x == null) {
                            LOGGER.warn("Exception loading blockstate definition: '{}' missing model for variant: '{}'", identifier4, modelIdentifierx);
                            pair2x = pair;
                        }

                        this.addAndLoadOverrides(modelIdentifierx, pair2x.getFirst());

                        try {
                            ModelBakery.C_61156392 c_61156392x = pair2x.getSecond().get();
                            map6.computeIfAbsent(c_61156392x, c_61156392xx -> Sets.newIdentityHashSet()).add(blockState);
                        } catch (Exception exception) {
                            LOGGER.warn("Exception evaluating model definition: '{}'", modelIdentifierx, exceptionx);
                        }
                    });
                    map6.forEach((c_61156392x, set) -> {
                        Iterator<BlockState> iterator = set.iterator();

                        while (iterator.hasNext()) {
                            BlockState blockState = iterator.next();
                            if (blockState.getRenderType() != RenderType.MODEL) {
                                iterator.remove();
                                this.f_55787915.put(blockState, 0);
                            }
                        }

                        if (set.size() > 1) {
                            this.m_71948794(set);
                        }
                    });
                }
            }
        }
    }

    private void addAndLoadOverrides(Identifier identifier, Model model) {
        this.modelDefinitions.put(identifier, model);
        this.loadingStack.addAll(model.getOverrideModels());
    }

    private void addModel(ModelIdentifier modelIdentifier) {
        Model model = this.getModel(modelIdentifier);
        this.modelDefinitions.put(modelIdentifier, model);
        this.f_43818796.put(modelIdentifier, model);
    }

    private void m_71948794(Iterable<BlockState> iterable) {
        int i = this.f_89853333++;
        iterable.forEach(blockState -> this.f_55787915.put(blockState, i));
    }

    @Nullable
    public BakedModel m_93851267(Identifier identifier, ModelState modelState) {
        Triple<Identifier, ModelRotation, Boolean> triple = Triple.of(identifier, modelState.getRotation(), modelState.isUvLocked());
        if (this.f_79979151.containsKey(triple)) {
            return this.f_79979151.get(triple);
        }

        Model model = this.getModel(identifier);
        if (model instanceof BlockModel) {
            BlockModel blockModel = (BlockModel)model;
            if (blockModel.getRoot() == GENERATION_MARKER) {
                return f_32778859.generate(this.blockAtlas::getSprite, blockModel).bake(this, blockModel, this.blockAtlas::getSprite, modelState);
            }
        }

        BakedModel bakedModel = model.bake(this, this.blockAtlas::getSprite, modelState);
        this.f_79979151.put(triple, bakedModel);
        return bakedModel;
    }

    private BlockModel loadBlockModel(Identifier identifier) throws IOException {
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
                String string3 = BUILT_IN.get(string2);
                if (string3 == null) {
                    throw new FileNotFoundException(identifier.toString());
                }

                reader = new StringReader(string3);
            } else {
                resource = this.resourceManager.getResource(new Identifier(identifier.getNamespace(), "models/" + identifier.getPath() + ".json"));
                reader = new InputStreamReader(resource.asStream(), StandardCharsets.UTF_8);
            }

            BlockModel blockModel = BlockModel.fromJson(reader);
            blockModel.name = identifier.toString();
            return blockModel;
        } finally {
            IOUtils.closeQuietly(reader);
            IOUtils.closeQuietly(resource);
        }
    }

    public Map<Identifier, BakedModel> getBakedModels() {
        return this.bakedRegistry;
    }

    public Object2IntMap<BlockState> m_55213009() {
        return this.f_55787915;
    }

    @Environment(EnvType.CLIENT)
    static class BlockStateDefinitionException extends RuntimeException {
        public BlockStateDefinitionException(String string) {
            super(string);
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_61156392 {
        private final List<Model> f_86986041;
        private final List<Object> f_56820505;

        public C_61156392(List<Model> list, List<Object> list2) {
            this.f_86986041 = list;
            this.f_56820505 = list2;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (!(object instanceof ModelBakery.C_61156392)) {
                return false;
            }

            ModelBakery.C_61156392 c_61156392 = (ModelBakery.C_61156392)object;
            return Objects.equals(this.f_86986041, c_61156392.f_86986041) && Objects.equals(this.f_56820505, c_61156392.f_56820505);
        }

        @Override
        public int hashCode() {
            return 31 * this.f_86986041.hashCode() + this.f_56820505.hashCode();
        }

        public static ModelBakery.C_61156392 m_16433053(BlockState blockState, MultiPart multiPart, Collection<Property<?>> collection) {
            StateDefinition<Block, BlockState> stateDefinition = blockState.getBlock().stateDefinition();
            List<Model> list = multiPart.getSelectors()
                .stream()
                .filter(selector -> selector.getPredicate(stateDefinition).test(blockState))
                .map(Selector::getVariant)
                .collect(ImmutableList.toImmutableList());
            List<Object> list2 = m_00598906(blockState, collection);
            return new ModelBakery.C_61156392(list, list2);
        }

        public static ModelBakery.C_61156392 m_92775884(BlockState blockState, Model model, Collection<Property<?>> collection) {
            List<Object> list = m_00598906(blockState, collection);
            return new ModelBakery.C_61156392(ImmutableList.of(model), list);
        }

        private static List<Object> m_00598906(BlockState blockState, Collection<Property<?>> collection) {
            return collection.stream().map(blockState::get).collect(ImmutableList.toImmutableList());
        }
    }
}

