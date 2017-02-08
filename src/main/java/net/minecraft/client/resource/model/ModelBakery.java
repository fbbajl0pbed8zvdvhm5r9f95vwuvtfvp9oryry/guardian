package net.minecraft.client.resource.model;

import com.google.common.base.Charsets;
import com.google.common.base.Joiner;
import com.google.common.base.Predicate;
import com.google.common.collect.Iterables;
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
import net.minecraft.block.Blocks;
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
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.texture.SpriteSource;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.registry.MappedRegistry;
import net.minecraft.util.registry.Registry;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ModelBakery {
    private static final Set<Identifier> UNREFERENCED_TEXTURES = Sets.newHashSet(
        new Identifier("blocks/water_flow"),
        new Identifier("blocks/water_still"),
        new Identifier("blocks/lava_flow"),
        new Identifier("blocks/lava_still"),
        new Identifier("blocks/water_overlay"),
        new Identifier("blocks/destroy_stage_0"),
        new Identifier("blocks/destroy_stage_1"),
        new Identifier("blocks/destroy_stage_2"),
        new Identifier("blocks/destroy_stage_3"),
        new Identifier("blocks/destroy_stage_4"),
        new Identifier("blocks/destroy_stage_5"),
        new Identifier("blocks/destroy_stage_6"),
        new Identifier("blocks/destroy_stage_7"),
        new Identifier("blocks/destroy_stage_8"),
        new Identifier("blocks/destroy_stage_9"),
        new Identifier("items/empty_armor_slot_helmet"),
        new Identifier("items/empty_armor_slot_chestplate"),
        new Identifier("items/empty_armor_slot_leggings"),
        new Identifier("items/empty_armor_slot_boots"),
        new Identifier("items/empty_armor_slot_shield"),
        new Identifier("blocks/shulker_top_white"),
        new Identifier("blocks/shulker_top_orange"),
        new Identifier("blocks/shulker_top_magenta"),
        new Identifier("blocks/shulker_top_light_blue"),
        new Identifier("blocks/shulker_top_yellow"),
        new Identifier("blocks/shulker_top_lime"),
        new Identifier("blocks/shulker_top_pink"),
        new Identifier("blocks/shulker_top_gray"),
        new Identifier("blocks/shulker_top_silver"),
        new Identifier("blocks/shulker_top_cyan"),
        new Identifier("blocks/shulker_top_purple"),
        new Identifier("blocks/shulker_top_blue"),
        new Identifier("blocks/shulker_top_brown"),
        new Identifier("blocks/shulker_top_green"),
        new Identifier("blocks/shulker_top_red"),
        new Identifier("blocks/shulker_top_black")
    );
    private static final Logger LOGGER = LogManager.getLogger();
    protected static final ModelIdentifier MISSING = new ModelIdentifier("builtin/missing", "missing");
    private static final String MISSING_MODEL_MESH = "{    'textures': {       'particle': 'missingno',       'missingno': 'missingno'    },    'elements': [         {  'from': [ 0, 0, 0 ],            'to': [ 16, 16, 16 ],            'faces': {                'down':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'down',  'texture': '#missingno' },                'up':    { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'up',    'texture': '#missingno' },                'north': { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'north', 'texture': '#missingno' },                'south': { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'south', 'texture': '#missingno' },                'west':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'west',  'texture': '#missingno' },                'east':  { 'uv': [ 0, 0, 16, 16 ], 'cullface': 'east',  'texture': '#missingno' }            }        }    ]}"
        .replaceAll("'", "\"");
    private static final Map<String, String> BUILT_IN = Maps.newHashMap();
    private static final Joiner PARENT_CHAIN_JOINER = Joiner.on(" -> ");
    private final ResourceManager resourceManager;
    private final Map<Identifier, TextureAtlasSprite> sprites = Maps.newHashMap();
    private final Map<Identifier, BlockModel> blockModels = Maps.newLinkedHashMap();
    private final Map<ModelIdentifier, MultiVariant> variants = Maps.newLinkedHashMap();
    private final Map<BlockModelDefinition, Collection<ModelIdentifier>> f_70647539 = Maps.newLinkedHashMap();
    private final TextureAtlas blockAtlas;
    private final BlockModelShaper modelShaper;
    private final FaceBakery faceBakery = new FaceBakery();
    private final ItemModelGenerator itemModelGenerator = new ItemModelGenerator();
    private final MappedRegistry<ModelIdentifier, BakedModel> bakedRegistry = new MappedRegistry<>();
    private static final String MARKER_MODEL_MESH = "{    'elements': [        {   'from': [0, 0, 0],            'to': [16, 16, 16],            'faces': {                'down': {'uv': [0, 0, 16, 16], 'texture': '' }            }        }    ]}"
        .replaceAll("'", "\"");
    private static final BlockModel GENERATION_MARKER = BlockModel.fromJson(MARKER_MODEL_MESH);
    private static final BlockModel BLOCK_ENTITY_MARKER = BlockModel.fromJson(MARKER_MODEL_MESH);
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
            for (final Identifier identifier : blockModels.getLocations(block)) {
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

                        collection2.addAll(Lists.newArrayList(Iterables.filter(collection, new Predicate<ModelIdentifier>() {
                            public boolean apply(@Nullable ModelIdentifier modelIdentifier) {
                                return identifier.equals(modelIdentifier);
                            }
                        })));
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
            throw new RuntimeException("Encountered an exception when loading model definition of model " + identifier2, iOException);
        }

        return new BlockModelDefinition(list);
    }

    private BlockModelDefinition m_90585362(Identifier identifier, Resource resource) {
        InputStream inputStream = null;

        try {
            inputStream = resource.asStream();
            return BlockModelDefinition.fromJson(new InputStreamReader(inputStream, Charsets.UTF_8));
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
                reader = new InputStreamReader(resource.asStream(), Charsets.UTF_8);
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
                LOGGER.warn("Unable to load item model: '{}' for item: '{}'", identifier, identifier2, exception);
            }
        }
    }

    private void registerItemVariants() {
        this.itemVariants
            .put(
                Item.byBlock(Blocks.STONE),
                Lists.newArrayList("stone", "granite", "granite_smooth", "diorite", "diorite_smooth", "andesite", "andesite_smooth")
            );
        this.itemVariants.put(Item.byBlock(Blocks.DIRT), Lists.newArrayList("dirt", "coarse_dirt", "podzol"));
        this.itemVariants
            .put(
                Item.byBlock(Blocks.PLANKS),
                Lists.newArrayList("oak_planks", "spruce_planks", "birch_planks", "jungle_planks", "acacia_planks", "dark_oak_planks")
            );
        this.itemVariants
            .put(
                Item.byBlock(Blocks.SAPLING),
                Lists.newArrayList("oak_sapling", "spruce_sapling", "birch_sapling", "jungle_sapling", "acacia_sapling", "dark_oak_sapling")
            );
        this.itemVariants.put(Item.byBlock(Blocks.SAND), Lists.newArrayList("sand", "red_sand"));
        this.itemVariants.put(Item.byBlock(Blocks.LOG), Lists.newArrayList("oak_log", "spruce_log", "birch_log", "jungle_log"));
        this.itemVariants.put(Item.byBlock(Blocks.LEAVES), Lists.newArrayList("oak_leaves", "spruce_leaves", "birch_leaves", "jungle_leaves"));
        this.itemVariants.put(Item.byBlock(Blocks.SPONGE), Lists.newArrayList("sponge", "sponge_wet"));
        this.itemVariants.put(Item.byBlock(Blocks.SANDSTONE), Lists.newArrayList("sandstone", "chiseled_sandstone", "smooth_sandstone"));
        this.itemVariants.put(Item.byBlock(Blocks.RED_SANDSTONE), Lists.newArrayList("red_sandstone", "chiseled_red_sandstone", "smooth_red_sandstone"));
        this.itemVariants.put(Item.byBlock(Blocks.TALLGRASS), Lists.newArrayList("dead_bush", "tall_grass", "fern"));
        this.itemVariants.put(Item.byBlock(Blocks.DEADBUSH), Lists.newArrayList("dead_bush"));
        this.itemVariants
            .put(
                Item.byBlock(Blocks.WOOL),
                Lists.newArrayList(
                    "black_wool",
                    "red_wool",
                    "green_wool",
                    "brown_wool",
                    "blue_wool",
                    "purple_wool",
                    "cyan_wool",
                    "silver_wool",
                    "gray_wool",
                    "pink_wool",
                    "lime_wool",
                    "yellow_wool",
                    "light_blue_wool",
                    "magenta_wool",
                    "orange_wool",
                    "white_wool"
                )
            );
        this.itemVariants.put(Item.byBlock(Blocks.YELLOW_FLOWER), Lists.newArrayList("dandelion"));
        this.itemVariants
            .put(
                Item.byBlock(Blocks.RED_FLOWER),
                Lists.newArrayList("poppy", "blue_orchid", "allium", "houstonia", "red_tulip", "orange_tulip", "white_tulip", "pink_tulip", "oxeye_daisy")
            );
        this.itemVariants
            .put(
                Item.byBlock(Blocks.STONE_SLAB),
                Lists.newArrayList("stone_slab", "sandstone_slab", "cobblestone_slab", "brick_slab", "stone_brick_slab", "nether_brick_slab", "quartz_slab")
            );
        this.itemVariants.put(Item.byBlock(Blocks.RED_SANDSTONE_SLAB), Lists.newArrayList("red_sandstone_slab"));
        this.itemVariants
            .put(
                Item.byBlock(Blocks.STAINED_GLASS),
                Lists.newArrayList(
                    "black_stained_glass",
                    "red_stained_glass",
                    "green_stained_glass",
                    "brown_stained_glass",
                    "blue_stained_glass",
                    "purple_stained_glass",
                    "cyan_stained_glass",
                    "silver_stained_glass",
                    "gray_stained_glass",
                    "pink_stained_glass",
                    "lime_stained_glass",
                    "yellow_stained_glass",
                    "light_blue_stained_glass",
                    "magenta_stained_glass",
                    "orange_stained_glass",
                    "white_stained_glass"
                )
            );
        this.itemVariants
            .put(
                Item.byBlock(Blocks.MONSTER_EGG),
                Lists.newArrayList(
                    "stone_monster_egg",
                    "cobblestone_monster_egg",
                    "stone_brick_monster_egg",
                    "mossy_brick_monster_egg",
                    "cracked_brick_monster_egg",
                    "chiseled_brick_monster_egg"
                )
            );
        this.itemVariants
            .put(Item.byBlock(Blocks.STONE_BRICKS), Lists.newArrayList("stonebrick", "mossy_stonebrick", "cracked_stonebrick", "chiseled_stonebrick"));
        this.itemVariants
            .put(Item.byBlock(Blocks.WOODEN_SLAB), Lists.newArrayList("oak_slab", "spruce_slab", "birch_slab", "jungle_slab", "acacia_slab", "dark_oak_slab"));
        this.itemVariants.put(Item.byBlock(Blocks.COBBLESTONE_WALL), Lists.newArrayList("cobblestone_wall", "mossy_cobblestone_wall"));
        this.itemVariants.put(Item.byBlock(Blocks.ANVIL), Lists.newArrayList("anvil_intact", "anvil_slightly_damaged", "anvil_very_damaged"));
        this.itemVariants.put(Item.byBlock(Blocks.QUARTZ_BLOCK), Lists.newArrayList("quartz_block", "chiseled_quartz_block", "quartz_column"));
        this.itemVariants
            .put(
                Item.byBlock(Blocks.STAINED_HARDENED_CLAY),
                Lists.newArrayList(
                    "black_stained_hardened_clay",
                    "red_stained_hardened_clay",
                    "green_stained_hardened_clay",
                    "brown_stained_hardened_clay",
                    "blue_stained_hardened_clay",
                    "purple_stained_hardened_clay",
                    "cyan_stained_hardened_clay",
                    "silver_stained_hardened_clay",
                    "gray_stained_hardened_clay",
                    "pink_stained_hardened_clay",
                    "lime_stained_hardened_clay",
                    "yellow_stained_hardened_clay",
                    "light_blue_stained_hardened_clay",
                    "magenta_stained_hardened_clay",
                    "orange_stained_hardened_clay",
                    "white_stained_hardened_clay"
                )
            );
        this.itemVariants
            .put(
                Item.byBlock(Blocks.STAINED_GLASS_PANE),
                Lists.newArrayList(
                    "black_stained_glass_pane",
                    "red_stained_glass_pane",
                    "green_stained_glass_pane",
                    "brown_stained_glass_pane",
                    "blue_stained_glass_pane",
                    "purple_stained_glass_pane",
                    "cyan_stained_glass_pane",
                    "silver_stained_glass_pane",
                    "gray_stained_glass_pane",
                    "pink_stained_glass_pane",
                    "lime_stained_glass_pane",
                    "yellow_stained_glass_pane",
                    "light_blue_stained_glass_pane",
                    "magenta_stained_glass_pane",
                    "orange_stained_glass_pane",
                    "white_stained_glass_pane"
                )
            );
        this.itemVariants.put(Item.byBlock(Blocks.LEAVES2), Lists.newArrayList("acacia_leaves", "dark_oak_leaves"));
        this.itemVariants.put(Item.byBlock(Blocks.LOG2), Lists.newArrayList("acacia_log", "dark_oak_log"));
        this.itemVariants.put(Item.byBlock(Blocks.PRISMARINE), Lists.newArrayList("prismarine", "prismarine_bricks", "dark_prismarine"));
        this.itemVariants
            .put(
                Item.byBlock(Blocks.CARPET),
                Lists.newArrayList(
                    "black_carpet",
                    "red_carpet",
                    "green_carpet",
                    "brown_carpet",
                    "blue_carpet",
                    "purple_carpet",
                    "cyan_carpet",
                    "silver_carpet",
                    "gray_carpet",
                    "pink_carpet",
                    "lime_carpet",
                    "yellow_carpet",
                    "light_blue_carpet",
                    "magenta_carpet",
                    "orange_carpet",
                    "white_carpet"
                )
            );
        this.itemVariants
            .put(Item.byBlock(Blocks.DOUBLE_PLANT), Lists.newArrayList("sunflower", "syringa", "double_grass", "double_fern", "double_rose", "paeonia"));
        this.itemVariants.put(Items.COAL, Lists.newArrayList("coal", "charcoal"));
        this.itemVariants.put(Items.FISH, Lists.newArrayList("cod", "salmon", "clownfish", "pufferfish"));
        this.itemVariants.put(Items.COOKED_FISH, Lists.newArrayList("cooked_cod", "cooked_salmon"));
        this.itemVariants
            .put(
                Items.DYE,
                Lists.newArrayList(
                    "dye_black",
                    "dye_red",
                    "dye_green",
                    "dye_brown",
                    "dye_blue",
                    "dye_purple",
                    "dye_cyan",
                    "dye_silver",
                    "dye_gray",
                    "dye_pink",
                    "dye_lime",
                    "dye_yellow",
                    "dye_light_blue",
                    "dye_magenta",
                    "dye_orange",
                    "dye_white"
                )
            );
        this.itemVariants.put(Items.POTION, Lists.newArrayList("bottle_drinkable"));
        this.itemVariants.put(Items.SKULL, Lists.newArrayList("skull_skeleton", "skull_wither", "skull_zombie", "skull_char", "skull_creeper", "skull_dragon"));
        this.itemVariants.put(Items.SPLASH_POTION, Lists.newArrayList("bottle_splash"));
        this.itemVariants.put(Items.LINGERING_POTION, Lists.newArrayList("bottle_lingering"));
        this.itemVariants
            .put(
                Item.byBlock(Blocks.CONCRETE),
                Lists.newArrayList(
                    "black_concrete",
                    "red_concrete",
                    "green_concrete",
                    "brown_concrete",
                    "blue_concrete",
                    "purple_concrete",
                    "cyan_concrete",
                    "silver_concrete",
                    "gray_concrete",
                    "pink_concrete",
                    "lime_concrete",
                    "yellow_concrete",
                    "light_blue_concrete",
                    "magenta_concrete",
                    "orange_concrete",
                    "white_concrete"
                )
            );
        this.itemVariants
            .put(
                Item.byBlock(Blocks.CONCRETE_POWDER),
                Lists.newArrayList(
                    "black_concrete_powder",
                    "red_concrete_powder",
                    "green_concrete_powder",
                    "brown_concrete_powder",
                    "blue_concrete_powder",
                    "purple_concrete_powder",
                    "cyan_concrete_powder",
                    "silver_concrete_powder",
                    "gray_concrete_powder",
                    "pink_concrete_powder",
                    "lime_concrete_powder",
                    "yellow_concrete_powder",
                    "light_blue_concrete_powder",
                    "magenta_concrete_powder",
                    "orange_concrete_powder",
                    "white_concrete_powder"
                )
            );
        this.itemVariants.put(Item.byBlock(Blocks.AIR), Collections.emptyList());
        this.itemVariants.put(Item.byBlock(Blocks.FENCE_GATE), Lists.newArrayList("oak_fence_gate"));
        this.itemVariants.put(Item.byBlock(Blocks.FENCE), Lists.newArrayList("oak_fence"));
        this.itemVariants.put(Items.WOODEN_DOOR, Lists.newArrayList("oak_door"));
        this.itemVariants.put(Items.BOAT, Lists.newArrayList("oak_boat"));
        this.itemVariants.put(Items.TOTEM_OF_UNDYING, Lists.newArrayList("totem"));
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
            String string = Block.REGISTRY.getKey(multiPart.getDefinition().getBlock()).toString();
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
                LOGGER.warn("Missing model for: {}", new Object[]{string});
            } else if (blockModel.getElements().isEmpty()) {
                LOGGER.warn("Missing elements for: {}", new Object[]{string});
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
            LOGGER.warn("No weighted models for: {}", new Object[]{string});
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
                LOGGER.warn("Missing model for: {}", new Object[]{identifier});
            } else if (blockModel.getElements().isEmpty()) {
                LOGGER.warn("Missing elements for: {}", new Object[]{identifier});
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
                    LOGGER.warn("Missing model for: {}", new Object[]{modelIdentifier});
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
                        LOGGER.warn(
                            "Missing model for: {}", new Object[]{Block.REGISTRY.getKey(blockModelDefinition.getMultiPart().getDefinition().getBlock())}
                        );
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
        TextureAtlasSprite textureAtlasSprite = this.sprites.get(new Identifier(blockModel.getTexture("particle")));
        BasicBakedModel.Builder builder = new BasicBakedModel.Builder(blockModel, blockModel.getItemOverrides()).particleIcon(textureAtlasSprite);
        if (blockModel.getElements().isEmpty()) {
            return null;
        }

        for (BlockElement blockElement : blockModel.getElements()) {
            for (Direction direction : blockElement.faces.keySet()) {
                BlockElementFace blockElementFace = blockElement.faces.get(direction);
                TextureAtlasSprite textureAtlasSprite2 = this.sprites.get(new Identifier(blockModel.getTexture(blockElementFace.texture)));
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
        final Set<Identifier> set = this.getBlockTextures();
        set.addAll(this.getItemTextures());
        set.remove(TextureAtlas.MISSING_TEXTURE_ID);
        SpriteSource spriteSource = new SpriteSource() {
            @Override
            public void registerSprites(TextureAtlas textureAtlas) {
                for (Identifier identifier : set) {
                    TextureAtlasSprite textureAtlasSprite = textureAtlas.registerSprite(identifier);
                    ModelBakery.this.sprites.put(identifier, textureAtlasSprite);
                }
            }
        };
        this.blockAtlas.load(this.resourceManager, spriteSource);
        this.sprites.put(new Identifier("missingno"), this.blockAtlas.getMissingSprite());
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
        return blockModel == null ? false : blockModel.getRoot() == GENERATION_MARKER;
    }

    private boolean isBlockEntity(@Nullable BlockModel blockModel) {
        if (blockModel == null) {
            return false;
        }

        BlockModel blockModel2 = blockModel.getRoot();
        return blockModel2 == BLOCK_ENTITY_MARKER;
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

        for (TextureAtlasSprite textureAtlasSprite : this.sprites.values()) {
            if (!textureAtlasSprite.isAnimated()) {
                textureAtlasSprite.clearFrames();
            }
        }
    }

    private BlockModel generateItemModels(BlockModel blockModel) {
        return this.itemModelGenerator.generate(this.blockAtlas, blockModel);
    }

    static {
        BUILT_IN.put("missing", MISSING_MODEL_MESH);
        GENERATION_MARKER.name = "generation marker";
        BLOCK_ENTITY_MARKER.name = "block entity marker";
    }
}

