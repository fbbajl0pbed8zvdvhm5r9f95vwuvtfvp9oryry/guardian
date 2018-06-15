package net.minecraft.client.resource.model;

import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockModelShaper;
import net.minecraft.client.render.model.block.BlockElement;
import net.minecraft.client.render.model.block.BlockElementFace;
import net.minecraft.client.render.model.block.BlockModel;
import net.minecraft.client.render.model.block.BlockModelDefinition;
import net.minecraft.client.render.model.block.FaceBakery;
import net.minecraft.client.render.model.block.ItemModelGenerator;
import net.minecraft.client.render.model.block.MultiPart;
import net.minecraft.client.render.model.block.MultiVariant;
import net.minecraft.client.render.model.block.Selector;
import net.minecraft.client.render.model.block.Variant;
import net.minecraft.client.render.texture.MissingTextureAtlasSprite;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.util.Utils;
import net.minecraft.util.math.Direction;
import net.minecraft.util.registry.MappedRegistry;
import net.minecraft.util.registry.Registry;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ModelBakery {
    public static final Identifier FIRE_0_LOCATION = new Identifier("blocks/fire_0");
    public static final Identifier FIRE_1_LOCATION = new Identifier("blocks/fire_1");
    public static final Identifier f_02273448 = new Identifier("blocks/lava_still");
    public static final Identifier LAVA_FLOW_LOCATION = new Identifier("blocks/lava_flow");
    public static final Identifier f_99955242 = new Identifier("blocks/water_still");
    public static final Identifier WATER_FLOW_LOCATION = new Identifier("blocks/water_flow");
    public static final Identifier WATER_OVERLAY_LOCATION = new Identifier("blocks/water_overlay");
    public static final Identifier MINING_PROGRESS_0_LOCATION = new Identifier("blocks/destroy_stage_0");
    public static final Identifier MINING_PROGRESS_1_LOCATION = new Identifier("blocks/destroy_stage_1");
    public static final Identifier MINING_PROGRESS_2_LOCATION = new Identifier("blocks/destroy_stage_2");
    public static final Identifier MINING_PROGRESS_3_LOCATION = new Identifier("blocks/destroy_stage_3");
    public static final Identifier MINING_PROGRESS_4_LOCATION = new Identifier("blocks/destroy_stage_4");
    public static final Identifier MINING_PROGRESS_5_LOCATION = new Identifier("blocks/destroy_stage_5");
    public static final Identifier MINING_PROGRESS_6_LOCATION = new Identifier("blocks/destroy_stage_6");
    public static final Identifier MINING_PROGRESS_7_LOCATION = new Identifier("blocks/destroy_stage_7");
    public static final Identifier MINING_PROGRESS_8_LOCATION = new Identifier("blocks/destroy_stage_8");
    public static final Identifier MINING_PROGRESS_9_LOCATION = new Identifier("blocks/destroy_stage_9");
    public static final Identifier f_65204959 = new Identifier("blocks/shulker_box_top");
    public static final Identifier f_79237117 = new Identifier("blocks/white_shulker_box_top");
    public static final Identifier f_65306904 = new Identifier("blocks/orange_shulker_box_top");
    public static final Identifier f_63063521 = new Identifier("blocks/magenta_shulker_box_top");
    public static final Identifier f_17918254 = new Identifier("blocks/light_blue_shulker_box_top");
    public static final Identifier f_03829636 = new Identifier("blocks/yellow_shulker_box_top");
    public static final Identifier f_19237398 = new Identifier("blocks/lime_shulker_box_top");
    public static final Identifier f_90075019 = new Identifier("blocks/pink_shulker_box_top");
    public static final Identifier f_95491175 = new Identifier("blocks/gray_shulker_box_top");
    public static final Identifier f_47725200 = new Identifier("blocks/light_gray_shulker_box_top");
    public static final Identifier f_78262296 = new Identifier("blocks/cyan_shulker_box_top");
    public static final Identifier f_49920514 = new Identifier("blocks/purple_shulker_box_top");
    public static final Identifier f_75325563 = new Identifier("blocks/blue_shulker_box_top");
    public static final Identifier f_95956620 = new Identifier("blocks/brown_shulker_box_top");
    public static final Identifier f_19280649 = new Identifier("blocks/green_shulker_box_top");
    public static final Identifier f_22756127 = new Identifier("blocks/red_shulker_box_top");
    public static final Identifier f_60773171 = new Identifier("blocks/black_shulker_box_top");
    public static final Identifier f_84908359 = new Identifier("items/structure_void");
    public static final Identifier f_74318282 = new Identifier("items/barrier");
    public static final Identifier f_26911349 = new Identifier("entity/conduit/break_particle");
    private static final Set<Identifier> UNREFERENCED_TEXTURES = Sets.newHashSet(
        WATER_FLOW_LOCATION,
        f_99955242,
        LAVA_FLOW_LOCATION,
        f_02273448,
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
        new Identifier("items/empty_armor_slot_helmet"),
        new Identifier("items/empty_armor_slot_chestplate"),
        new Identifier("items/empty_armor_slot_leggings"),
        new Identifier("items/empty_armor_slot_boots"),
        new Identifier("items/empty_armor_slot_shield"),
        f_65204959,
        f_79237117,
        f_65306904,
        f_63063521,
        f_17918254,
        f_03829636,
        f_19237398,
        f_90075019,
        f_95491175,
        f_47725200,
        f_78262296,
        f_49920514,
        f_75325563,
        f_95956620,
        f_19280649,
        f_22756127,
        f_60773171,
        f_74318282,
        f_84908359,
        f_26911349
    );
    private static final Logger LOGGER = LogManager.getLogger();
    protected static final ModelIdentifier MISSING = new ModelIdentifier("builtin/missing", "missing");
    private static final String MISSING_MODEL_MESH = ("{    'textures': {       'particle': '"
            + MissingTextureAtlasSprite.getInstance().getName()
            + "',       'missingno': '"
            + MissingTextureAtlasSprite.getInstance().getName()
            + "'    },    'elements': [         {  'from': [ 0, 0, 0 ],            'to': [ 16, 16, 16 ],            'faces': {                'down':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'down',  'texture': '#missingno' },                'up':    { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'up',    'texture': '#missingno' },                'north': { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'north', 'texture': '#missingno' },                'south': { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'south', 'texture': '#missingno' },                'west':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'west',  'texture': '#missingno' },                'east':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'east',  'texture': '#missingno' }            }        }    ]}")
        .replace('\'', '"');
    private static final Map<String, String> BUILT_IN = Maps.newHashMap(ImmutableMap.of("missing", MISSING_MODEL_MESH));
    private static final Joiner PARENT_CHAIN_JOINER = Joiner.on(" -> ");
    private final ResourceManager resourceManager;
    private final Map<Identifier, BlockModel> blockModels = Maps.newLinkedHashMap();
    private final Map<ModelIdentifier, MultiVariant> variants = Maps.newLinkedHashMap();
    private final Map<BlockModelDefinition, Collection<ModelIdentifier>> f_70647539 = Maps.newLinkedHashMap();
    private final TextureAtlas blockAtlas;
    private final BlockModelShaper modelShaper;
    private final FaceBakery faceBakery = new FaceBakery();
    private final ItemModelGenerator itemModelGenerator = new ItemModelGenerator();
    private final MappedRegistry<ModelIdentifier, BakedModel> bakedRegistry = new MappedRegistry<>();
    private static final String MARKER_MODEL_MESH = "{    'elements': [        {   'from': [0, 0, 0],            'to': [16, 16, 16],            'faces': {                'down': {'uv': [0, 0, 16, 16], 'texture': '' }            }        }    ]}"
        .replace('\'', '"');
    private static final BlockModel GENERATION_MARKER = Utils.make(BlockModel.fromJson(MARKER_MODEL_MESH), blockModel -> blockModel.name = "generation marker");
    private static final BlockModel BLOCK_ENTITY_MARKER = Utils.make(
        BlockModel.fromJson(MARKER_MODEL_MESH), blockModel -> blockModel.name = "block entity marker"
    );
    private final Map<String, Identifier> itemModels = Maps.newLinkedHashMap();
    private final Map<Identifier, BlockModelDefinition> modelDefinitions = Maps.newHashMap();
    private final Map<Item, List<String>> itemVariants = Maps.newIdentityHashMap();

    public ModelBakery(ResourceManager resourceManager, TextureAtlas textureAtlas, BlockModelShaper blockModelShaper) {
        this.resourceManager = resourceManager;
        this.blockAtlas = textureAtlas;
        this.modelShaper = blockModelShaper;
    }

    public Registry<ModelIdentifier, BakedModel> getBakedModels() {
        this.registerVariants();
        this.loadBuiltIn();
        this.finalizeBlockModels();
        this.loadSprites();
        this.generateItemModels();
        this.m_56608913();
        this.bakeModels();
        return this.bakedRegistry;
    }

    private void registerVariants() {
        BlockModels blockModels = this.modelShaper.getModels();

        for (Block block : Block.REGISTRY) {
            for (Identifier identifier : blockModels.getLocations(block)) {
                try {
                    BlockModelDefinition blockModelDefinition = this.loadDefinition(identifier);
                    Map<BlockState, ModelIdentifier> map = blockModels.provide(block);
                    if (blockModelDefinition.hasMultiPart()) {
                        Collection<ModelIdentifier> collection = Sets.newHashSet(map.values());
                        blockModelDefinition.getMultiPart().setDefinition(block.stateDefinition());
                        Collection<ModelIdentifier> collection2 = this.f_70647539.get(blockModelDefinition);
                        if (collection2 == null) {
                            collection2 = Lists.newArrayList();
                            this.f_70647539.put(blockModelDefinition, collection2);
                        }

                        collection.stream().filter(identifier::equals).forEach(collection2::add);
                    }

                    for (Entry<BlockState, ModelIdentifier> entry : map.entrySet()) {
                        ModelIdentifier modelIdentifier = entry.getValue();
                        if (identifier.equals(modelIdentifier)) {
                            try {
                                this.variants.put(modelIdentifier, blockModelDefinition.getVariant(modelIdentifier.getVariant()));
                            } catch (RuntimeException runtimeException) {
                                if (!blockModelDefinition.hasMultiPart()) {
                                    LOGGER.warn("Unable to load variant: {} from {}", modelIdentifier.getVariant(), modelIdentifier);
                                }
                            }
                        }
                    }
                } catch (Exception exception) {
                    LOGGER.warn("Unable to load definition {}", identifier, exception);
                }
            }
        }
    }

    private void loadBuiltIn() {
        this.variants.put(MISSING, new MultiVariant(Lists.newArrayList(new Variant(new Identifier(MISSING.getPath()), ModelRotation.X0_Y0, false, 1))));
        this.loadItemFrameModels();
        this.m_69471045();
        this.m_01099113();
        this.loadItemModels();
    }

    private void loadItemFrameModels() {
        Identifier identifier = new Identifier("item_frame");
        BlockModelDefinition blockModelDefinition = this.loadDefinition(identifier);
        this.registerVariant(blockModelDefinition, new ModelIdentifier(identifier, "normal"));
        this.registerVariant(blockModelDefinition, new ModelIdentifier(identifier, "map"));
    }

    private void registerVariant(BlockModelDefinition blockModelDefinition, ModelIdentifier modelIdentifier) {
        try {
            this.variants.put(modelIdentifier, blockModelDefinition.getVariant(modelIdentifier.getVariant()));
        } catch (RuntimeException runtimeException) {
            if (!blockModelDefinition.hasMultiPart()) {
                LOGGER.warn("Unable to load variant: {} from {}", modelIdentifier.getVariant(), modelIdentifier);
            }
        }
    }

    private BlockModelDefinition loadDefinition(Identifier identifier) {
        Identifier identifier2 = this.getBlockStatesJsonLocation(identifier);
        BlockModelDefinition blockModelDefinition = this.modelDefinitions.get(identifier2);
        if (blockModelDefinition == null) {
            blockModelDefinition = this.m_41490025(identifier, identifier2);
            this.modelDefinitions.put(identifier2, blockModelDefinition);
        }

        return blockModelDefinition;
    }

    private BlockModelDefinition m_41490025(Identifier identifier, Identifier identifier2) {
        List<BlockModelDefinition> list = Lists.newArrayList();

        try {
            for (Resource resource : this.resourceManager.getResources(identifier2)) {
                list.add(this.m_90585362(identifier, resource));
            }
        } catch (IOException iOException) {
            LOGGER.error("Encountered an exception when loading model definition of model {} : {}", identifier2, iOException);
        }

        return new BlockModelDefinition(list);
    }

    private BlockModelDefinition m_90585362(Identifier identifier, Resource resource) {
        InputStream inputStream = null;

        try {
            inputStream = resource.asStream();
            return BlockModelDefinition.fromJson(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
        } catch (Exception exception) {
            throw new RuntimeException(
                "Encountered an exception when loading model definition of '"
                    + identifier
                    + "' from: '"
                    + resource.getLocation()
                    + "' in resourcepack: '"
                    + resource.getSourceName()
                    + "'",
                exception
            );
        } finally {
            IOUtils.closeQuietly(inputStream);
        }
    }

    private Identifier getBlockStatesJsonLocation(Identifier identifier) {
        return new Identifier(identifier.getNamespace(), "blockstates/" + identifier.getPath() + ".json");
    }

    private void m_69471045() {
        for (Entry<ModelIdentifier, MultiVariant> entry : this.variants.entrySet()) {
            this.loadBlockModels(entry.getKey(), entry.getValue());
        }
    }

    private void m_01099113() {
        for (Entry<BlockModelDefinition, Collection<ModelIdentifier>> entry : this.f_70647539.entrySet()) {
            ModelIdentifier modelIdentifier = entry.getValue().iterator().next();

            for (MultiVariant multiVariant : entry.getKey().getMultiVariants()) {
                this.loadBlockModels(modelIdentifier, multiVariant);
            }
        }
    }

    private void loadBlockModels(ModelIdentifier modelIdentifier, MultiVariant multiVariant) {
        for (Variant variant : multiVariant.getVariants()) {
            Identifier identifier = variant.getLocation();
            if (this.blockModels.get(identifier) == null) {
                try {
                    this.blockModels.put(identifier, this.loadBlockModel(identifier));
                } catch (Exception exception) {
                    LOGGER.warn("Unable to load block model: '{}' for variant: '{}': {} ", identifier, modelIdentifier, exception);
                }
            }
        }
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
                resource = this.resourceManager.getResource(this.getModelsJsonLocation(identifier));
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

    private Identifier getModelsJsonLocation(Identifier identifier) {
        return new Identifier(identifier.getNamespace(), "models/" + identifier.getPath() + ".json");
    }

    private void loadItemModels() {
        this.registerItemVariants();

        for (Item item : Item.REGISTRY) {
            for (String string : this.getItemVariants(item)) {
                Identifier identifier = this.getItemModelLocation(string);
                Identifier identifier2 = Item.REGISTRY.getKey(item);
                this.loadItemModel(string, identifier, identifier2);
                if (item.hasProperties()) {
                    BlockModel blockModel = this.blockModels.get(identifier);
                    if (blockModel != null) {
                        for (Identifier identifier3 : blockModel.getOverrideModels()) {
                            this.loadItemModel(identifier3.toString(), identifier3, identifier2);
                        }
                    }
                }
            }
        }
    }

    private void loadItemModel(String string, Identifier identifier, Identifier identifier2) {
        this.itemModels.put(string, identifier);
        if (this.blockModels.get(identifier) == null) {
            try {
                BlockModel blockModel = this.loadBlockModel(identifier);
                this.blockModels.put(identifier, blockModel);
            } catch (Exception exception) {
                LOGGER.warn("Unable to load item model: '{}' for item: '{}': {}", identifier, identifier2, exception);
            }
        }
    }

    private void registerItemVariants() {
        this.itemVariants.put(Items.AIR, Collections.emptyList());
        this.itemVariants.put(Items.TRIDENT, Lists.newArrayList(Item.REGISTRY.getKey(Items.TRIDENT).toString(), "minecraft:trident_in_hand"));
    }

    private List<String> getItemVariants(Item item) {
        List<String> list = this.itemVariants.get(item);
        if (list == null) {
            list = Collections.singletonList(Item.REGISTRY.getKey(item).toString());
        }

        return list;
    }

    private Identifier getItemModelLocation(String string) {
        Identifier identifier = new Identifier(string);
        return new Identifier(identifier.getNamespace(), "item/" + identifier.getPath());
    }

    private void m_56608913() {
        for (ModelIdentifier modelIdentifier : this.variants.keySet()) {
            BakedModel bakedModel = this.m_78854359(this.variants.get(modelIdentifier), modelIdentifier.toString());
            if (bakedModel != null) {
                this.bakedRegistry.put(modelIdentifier, bakedModel);
            }
        }

        for (Entry<BlockModelDefinition, Collection<ModelIdentifier>> entry : this.f_70647539.entrySet()) {
            BlockModelDefinition blockModelDefinition = entry.getKey();
            MultiPart multiPart = blockModelDefinition.getMultiPart();
            String string = Block.REGISTRY.getKey(multiPart.getDefinition().owner()).toString();
            MultiPartBakedModel.Builder builder = new MultiPartBakedModel.Builder();

            for (Selector selector : multiPart.getSelectors()) {
                BakedModel bakedModel2 = this.m_78854359(selector.getVariant(), "selector of " + string);
                if (bakedModel2 != null) {
                    builder.add(selector.getPredicate(multiPart.getDefinition()), bakedModel2);
                }
            }

            BakedModel bakedModel3 = builder.build();

            for (ModelIdentifier modelIdentifier2 : entry.getValue()) {
                if (!blockModelDefinition.hasVariant(modelIdentifier2.getVariant())) {
                    this.bakedRegistry.put(modelIdentifier2, bakedModel3);
                }
            }
        }
    }

    @Nullable
    private BakedModel m_78854359(MultiVariant multiVariant, String string) {
        if (multiVariant.getVariants().isEmpty()) {
            return null;
        }

        WeightedBakedModel.Builder builder = new WeightedBakedModel.Builder();
        int i = 0;

        for (Variant variant : multiVariant.getVariants()) {
            BlockModel blockModel = this.blockModels.get(variant.getLocation());
            if (blockModel == null || !blockModel.isComplete()) {
                LOGGER.warn("Missing model for: {}", string);
            } else if (blockModel.getElements().isEmpty()) {
                LOGGER.warn("Missing elements for: {}", string);
            } else {
                BakedModel bakedModel = this.bake(blockModel, variant.getRotation(), variant.isUvLocked());
                if (bakedModel != null) {
                    i++;
                    builder.add(bakedModel, variant.getWeight());
                }
            }
        }

        BakedModel bakedModel2 = null;
        if (i == 0) {
            LOGGER.warn("No weighted models for: {}", string);
        } else if (i == 1) {
            bakedModel2 = builder.first();
        } else {
            bakedModel2 = builder.build();
        }

        return bakedModel2;
    }

    private void bakeModels() {
        for (Entry<String, Identifier> entry : this.itemModels.entrySet()) {
            Identifier identifier = entry.getValue();
            ModelIdentifier modelIdentifier = new ModelIdentifier(entry.getKey(), "inventory");
            BlockModel blockModel = this.blockModels.get(identifier);
            if (blockModel == null || !blockModel.isComplete()) {
                LOGGER.warn("Missing model for: {}", identifier);
            } else if (blockModel.getElements().isEmpty()) {
                LOGGER.warn("Missing elements for: {}", identifier);
            } else if (this.isBlockEntity(blockModel)) {
                this.bakedRegistry.put(modelIdentifier, new BuiltInModel(blockModel.getTransformations(), blockModel.getItemOverrides()));
            } else {
                BakedModel bakedModel = this.bake(blockModel, ModelRotation.X0_Y0, false);
                if (bakedModel != null) {
                    this.bakedRegistry.put(modelIdentifier, bakedModel);
                }
            }
        }
    }

    private Set<Identifier> getBlockTextures() {
        Set<Identifier> set = Sets.newHashSet();
        List<ModelIdentifier> list = Lists.newArrayList(this.variants.keySet());
        Collections.sort(list, new Comparator<ModelIdentifier>() {
            public int compare(ModelIdentifier modelIdentifier, ModelIdentifier modelIdentifier2) {
                return modelIdentifier.toString().compareTo(modelIdentifier2.toString());
            }
        });

        for (ModelIdentifier modelIdentifier : list) {
            MultiVariant multiVariant = this.variants.get(modelIdentifier);

            for (Variant variant : multiVariant.getVariants()) {
                BlockModel blockModel = this.blockModels.get(variant.getLocation());
                if (blockModel == null) {
                    LOGGER.warn("Missing model for: {}", modelIdentifier);
                } else {
                    set.addAll(this.getTextures(blockModel));
                }
            }
        }

        for (BlockModelDefinition blockModelDefinition : this.f_70647539.keySet()) {
            for (MultiVariant multiVariant2 : blockModelDefinition.getMultiPart().getMultiVariants()) {
                for (Variant variant2 : multiVariant2.getVariants()) {
                    BlockModel blockModel2 = this.blockModels.get(variant2.getLocation());
                    if (blockModel2 == null) {
                        LOGGER.warn("Missing model for: {}", Block.REGISTRY.getKey(blockModelDefinition.getMultiPart().getDefinition().owner()));
                    } else {
                        set.addAll(this.getTextures(blockModel2));
                    }
                }
            }
        }

        set.addAll(UNREFERENCED_TEXTURES);
        return set;
    }

    @Nullable
    private BakedModel bake(BlockModel blockModel, ModelRotation modelRotation, boolean bl) {
        TextureAtlasSprite textureAtlasSprite = this.blockAtlas.getSprite(new Identifier(blockModel.getTexture("particle")));
        BasicBakedModel.Builder builder = new BasicBakedModel.Builder(blockModel, blockModel.getItemOverrides()).particleIcon(textureAtlasSprite);
        if (blockModel.getElements().isEmpty()) {
            return null;
        }

        for (BlockElement blockElement : blockModel.getElements()) {
            for (Direction direction : blockElement.faces.keySet()) {
                BlockElementFace blockElementFace = blockElement.faces.get(direction);
                TextureAtlasSprite textureAtlasSprite2 = this.blockAtlas.getSprite(new Identifier(blockModel.getTexture(blockElementFace.texture)));
                if (blockElementFace.cullFace == null) {
                    builder.unculledFace(this.bakeFace(blockElement, blockElementFace, textureAtlasSprite2, direction, modelRotation, bl));
                } else {
                    builder.culledFace(
                        modelRotation.clockwise(blockElementFace.cullFace),
                        this.bakeFace(blockElement, blockElementFace, textureAtlasSprite2, direction, modelRotation, bl)
                    );
                }
            }
        }

        return builder.build();
    }

    private BakedQuad bakeFace(
        BlockElement blockElement,
        BlockElementFace blockElementFace,
        TextureAtlasSprite textureAtlasSprite,
        Direction direction,
        ModelRotation modelRotation,
        boolean bl
    ) {
        return this.faceBakery
            .bakeQuad(
                blockElement.from,
                blockElement.to,
                blockElementFace,
                textureAtlasSprite,
                direction,
                modelRotation,
                blockElement.rotation,
                bl,
                blockElement.shade
            );
    }

    private void finalizeBlockModels() {
        this.loadBlockModelDependencies();

        for (BlockModel blockModel : this.blockModels.values()) {
            blockModel.findParent(this.blockModels);
        }

        BlockModel.checkHierarchy(this.blockModels);
    }

    private void loadBlockModelDependencies() {
        Deque<Identifier> deque = Queues.newArrayDeque();
        Set<Identifier> set = Sets.newHashSet();

        for (Identifier identifier : this.blockModels.keySet()) {
            set.add(identifier);
            this.addParentLocation(deque, set, this.blockModels.get(identifier));
        }

        while (!deque.isEmpty()) {
            Identifier identifier2 = deque.pop();

            try {
                if (this.blockModels.get(identifier2) != null) {
                    continue;
                }

                BlockModel blockModel = this.loadBlockModel(identifier2);
                this.blockModels.put(identifier2, blockModel);
                this.addParentLocation(deque, set, blockModel);
            } catch (Exception exception) {
                LOGGER.warn(
                    "In parent chain: {}; unable to load model: '{}'",
                    PARENT_CHAIN_JOINER.join(this.getBlockModelDependencies(identifier2)),
                    identifier2,
                    exception
                );
            }

            set.add(identifier2);
        }
    }

    private void addParentLocation(Deque<Identifier> deque, Set<Identifier> set, BlockModel blockModel) {
        Identifier identifier = blockModel.getParentLocation();
        if (identifier != null && !set.contains(identifier)) {
            deque.add(identifier);
        }
    }

    private List<Identifier> getBlockModelDependencies(Identifier identifier) {
        List<Identifier> list = Lists.newArrayList(identifier);
        Identifier identifier2 = identifier;

        while ((identifier2 = this.findParentBlockModel(identifier2)) != null) {
            list.add(0, identifier2);
        }

        return list;
    }

    @Nullable
    private Identifier findParentBlockModel(Identifier identifier) {
        for (Entry<Identifier, BlockModel> entry : this.blockModels.entrySet()) {
            BlockModel blockModel = entry.getValue();
            if (blockModel != null && identifier.equals(blockModel.getParentLocation())) {
                return entry.getKey();
            }
        }

        return null;
    }

    private Set<Identifier> getTextures(BlockModel blockModel) {
        Set<Identifier> set = Sets.newHashSet();

        for (BlockElement blockElement : blockModel.getElements()) {
            for (BlockElementFace blockElementFace : blockElement.faces.values()) {
                Identifier identifier = new Identifier(blockModel.getTexture(blockElementFace.texture));
                set.add(identifier);
            }
        }

        set.add(new Identifier(blockModel.getTexture("particle")));
        return set;
    }

    private void loadSprites() {
        Set<Identifier> set = this.getBlockTextures();
        set.addAll(this.getItemTextures());
        this.blockAtlas.load(this.resourceManager, set);
    }

    private Set<Identifier> getItemTextures() {
        Set<Identifier> set = Sets.newHashSet();

        for (Identifier identifier : this.itemModels.values()) {
            BlockModel blockModel = this.blockModels.get(identifier);
            if (blockModel != null) {
                set.add(new Identifier(blockModel.getTexture("particle")));
                if (this.isGeneration(blockModel)) {
                    for (String string : ItemModelGenerator.LAYERS) {
                        set.add(new Identifier(blockModel.getTexture(string)));
                    }
                } else if (!this.isBlockEntity(blockModel)) {
                    for (BlockElement blockElement : blockModel.getElements()) {
                        for (BlockElementFace blockElementFace : blockElement.faces.values()) {
                            Identifier identifier2 = new Identifier(blockModel.getTexture(blockElementFace.texture));
                            set.add(identifier2);
                        }
                    }
                }
            }
        }

        return set;
    }

    private boolean isGeneration(@Nullable BlockModel blockModel) {
        return blockModel != null && blockModel.getRoot() == GENERATION_MARKER;
    }

    private boolean isBlockEntity(@Nullable BlockModel blockModel) {
        return blockModel != null && blockModel.getRoot() == BLOCK_ENTITY_MARKER;
    }

    private void generateItemModels() {
        for (Identifier identifier : this.itemModels.values()) {
            BlockModel blockModel = this.blockModels.get(identifier);
            if (this.isGeneration(blockModel)) {
                BlockModel blockModel2 = this.generateItemModels(blockModel);
                if (blockModel2 != null) {
                    blockModel2.name = identifier.toString();
                }

                this.blockModels.put(identifier, blockModel2);
            } else if (this.isBlockEntity(blockModel)) {
                this.blockModels.put(identifier, blockModel);
            }
        }

        this.blockAtlas.m_88278636();
    }

    private BlockModel generateItemModels(BlockModel blockModel) {
        return this.itemModelGenerator.generate(this.blockAtlas, blockModel);
    }
}

