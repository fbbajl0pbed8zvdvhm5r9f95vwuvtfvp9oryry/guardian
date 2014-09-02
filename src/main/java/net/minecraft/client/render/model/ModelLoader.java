package net.minecraft.client.render.model;

import com.google.common.base.Charsets;
import com.google.common.base.Joiner;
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
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2454;
import net.minecraft.class_2535;
import net.minecraft.class_2537;
import net.minecraft.class_4801;
import net.minecraft.class_4845;
import net.minecraft.class_4846;
import net.minecraft.block.Blocks;
import net.minecraft.client.Variant;
import net.minecraft.client.render.block.BlockModelShapes;
import net.minecraft.client.render.model.json.BlockModel;
import net.minecraft.client.render.model.json.ItemModelGenerator;
import net.minecraft.client.render.model.json.ModelElement;
import net.minecraft.client.render.model.json.ModelElementFace;
import net.minecraft.client.render.model.json.ModelVariantMap;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.registry.MutableRegistry;
import net.minecraft.util.registry.Registry;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ModelLoader {
    private static final Set DEFAULT_TEXTURES = Sets.newHashSet(
        new Identifier("blocks/water_flow"),
        new Identifier("blocks/water_still"),
        new Identifier("blocks/lava_flow"),
        new Identifier("blocks/lava_still"),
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
        new Identifier("items/empty_armor_slot_boots")
    );
    private static final Logger LOGGER = LogManager.getLogger();
    protected static final ModelIdentifier MISSING_ID = new ModelIdentifier("builtin/missing", "missing");
    private static final Map BUILTIN_MODEL_DEFINITIONS = Maps.newHashMap();
    private static final Joiner JOINER = Joiner.on(" -> ");
    private final ResourceManager resourceManager;
    private final Map sprites = Maps.newHashMap();
    private final Map bakedModels = Maps.newLinkedHashMap();
    private final Map variants = Maps.newLinkedHashMap();
    private final SpriteAtlasTexture atlas;
    private final BlockModelShapes BLOCK_MODEL_SHAPES;
    private final BakedQuadFactory BAKED_QUAD_FACTORY = new BakedQuadFactory();
    private final ItemModelGenerator ITEM_MODEL_GENERATOR = new ItemModelGenerator();
    private MutableRegistry field_11309 = new MutableRegistry();
    private static final BlockModel BUILTIN_GENERATED = BlockModel.create(
        "{\"elements\":[{  \"from\": [0, 0, 0],   \"to\": [16, 16, 16],   \"faces\": {       \"down\": {\"uv\": [0, 0, 16, 16], \"texture\":\"\"}   }}]}"
    );
    private static final BlockModel BUILTIN_COMPASS = BlockModel.create(
        "{\"elements\":[{  \"from\": [0, 0, 0],   \"to\": [16, 16, 16],   \"faces\": {       \"down\": {\"uv\": [0, 0, 16, 16], \"texture\":\"\"}   }}]}"
    );
    private static final BlockModel BUILTIN_CLOCK = BlockModel.create(
        "{\"elements\":[{  \"from\": [0, 0, 0],   \"to\": [16, 16, 16],   \"faces\": {       \"down\": {\"uv\": [0, 0, 16, 16], \"texture\":\"\"}   }}]}"
    );
    private static final BlockModel BUILTIN_ENTITY = BlockModel.create(
        "{\"elements\":[{  \"from\": [0, 0, 0],   \"to\": [16, 16, 16],   \"faces\": {       \"down\": {\"uv\": [0, 0, 16, 16], \"texture\":\"\"}   }}]}"
    );
    private Map modelsToBake = Maps.newLinkedHashMap();
    private final Map modelVariants = Maps.newHashMap();
    private Map modelVariantNames = Maps.newIdentityHashMap();

    public ModelLoader(ResourceManager var1, SpriteAtlasTexture var2, BlockModelShapes var3) {
        this.resourceManager = var1;
        this.atlas = var2;
        this.BLOCK_MODEL_SHAPES = var3;
    }

    public Registry method_10383() {
        this.method_10393();
        this.method_10407();
        this.method_10409();
        this.method_10411();
        this.method_10404();
        return this.field_11309;
    }

    private void method_10393() {
        this.method_10390(this.BLOCK_MODEL_SHAPES.getBlockStateMapper().getBlockStateMap().values());
        this.variants
            .put(
                MISSING_ID,
                new class_2454(MISSING_ID.getVariant(), Lists.newArrayList(new Variant(new Identifier(MISSING_ID.getPath()), ModelRotation.X0_Y0, false, 1)))
            );
        Identifier var1 = new Identifier("item_frame");
        ModelVariantMap var2 = this.method_10391(var1);
        this.method_10387(var2, new ModelIdentifier(var1, "normal"));
        this.method_10387(var2, new ModelIdentifier(var1, "map"));
        this.method_10396();
        this.load();
    }

    private void method_10390(Collection var1) {
        for (ModelIdentifier var3 : var1) {
            try {
                ModelVariantMap var4 = this.method_10391(var3);

                try {
                    this.method_10387(var4, var3);
                } catch (Exception var6) {
                    LOGGER.warn("Unable to load variant: " + var3.getVariant() + " from " + var3);
                }
            } catch (Exception var7) {
                LOGGER.warn("Unable to load definition " + var3, var7);
            }
        }
    }

    private void method_10387(ModelVariantMap var1, ModelIdentifier var2) {
        this.variants.put(var2, var1.method_10030(var2.getVariant()));
    }

    private ModelVariantMap method_10391(Identifier var1) {
        Identifier var2 = this.method_10395(var1);
        ModelVariantMap var3 = (ModelVariantMap)this.modelVariants.get(var2);
        if (var3 == null) {
            ArrayList var4 = Lists.newArrayList();

            try {
                for (Resource var6 : this.resourceManager.getAllResources(var2)) {
                    InputStream var7 = null;

                    try {
                        var7 = var6.getInputStream();
                        ModelVariantMap var8 = ModelVariantMap.fromReader(new InputStreamReader(var7, Charsets.UTF_8));
                        var4.add(var8);
                    } catch (Exception var13) {
                        throw new RuntimeException(
                            "Encountered an exception when loading model definition of '"
                                + var1
                                + "' from: '"
                                + var6.getId()
                                + "' in resourcepack: '"
                                + var6.getResourcePackName()
                                + "'",
                            var13
                        );
                    } finally {
                        IOUtils.closeQuietly(var7);
                    }
                }
            } catch (IOException var15) {
                throw new RuntimeException("Encountered an exception when loading model definition of model " + var2.toString(), var15);
            }

            var3 = new ModelVariantMap(var4);
            this.modelVariants.put(var2, var3);
        }

        return var3;
    }

    private Identifier method_10395(Identifier var1) {
        return new Identifier(var1.getNamespace(), "blockstates/" + var1.getPath() + ".json");
    }

    private void method_10396() {
        for (ModelIdentifier var2 : this.variants.keySet()) {
            for (Variant var4 : ((class_2454)this.variants.get(var2)).method_10045()) {
                Identifier var5 = var4.getIdentifier();
                if (this.bakedModels.get(var5) == null) {
                    try {
                        BlockModel var6 = this.getModel(var5);
                        this.bakedModels.put(var5, var6);
                    } catch (Exception var7) {
                        LOGGER.warn("Unable to load block model: '" + var5 + "' for variant: '" + var2 + "'", var7);
                    }
                }
            }
        }
    }

    private BlockModel getModel(Identifier var1) {
        String var3 = var1.getPath();
        if ("builtin/generated".equals(var3)) {
            return BUILTIN_GENERATED;
        }

        if ("builtin/compass".equals(var3)) {
            return BUILTIN_COMPASS;
        }

        if ("builtin/clock".equals(var3)) {
            return BUILTIN_CLOCK;
        }

        if ("builtin/entity".equals(var3)) {
            return BUILTIN_ENTITY;
        }

        Reader var2;
        if (var3.startsWith("builtin/")) {
            String var4 = var3.substring("builtin/".length());
            String var5 = (String)BUILTIN_MODEL_DEFINITIONS.get(var4);
            if (var5 == null) {
                throw new FileNotFoundException(var1.toString());
            }

            var2 = new StringReader(var5);
        } else {
            Resource var9 = this.resourceManager.getResource(this.derelativizeId(var1));
            var2 = new InputStreamReader(var9.getInputStream(), Charsets.UTF_8);
        }

        try {
            BlockModel var10 = BlockModel.getFromReader(var2);
            var10.field_10928 = var1.toString();
            return var10;
        } finally {
            var2.close();
        }
    }

    private Identifier derelativizeId(Identifier var1) {
        return new Identifier(var1.getNamespace(), "models/" + var1.getPath() + ".json");
    }

    private void load() {
        this.method_10402();

        for (Item var2 : Item.REGISTRY) {
            for (String var5 : this.method_10392(var2)) {
                Identifier var6 = this.method_10389(var5);
                this.modelsToBake.put(var5, var6);
                if (this.bakedModels.get(var6) == null) {
                    try {
                        BlockModel var7 = this.getModel(var6);
                        this.bakedModels.put(var6, var7);
                    } catch (Exception var8) {
                        LOGGER.warn("Unable to load item model: '" + var6 + "' for item: '" + Item.REGISTRY.getIdentifier(var2) + "'", var8);
                    }
                }
            }
        }
    }

    private void method_10402() {
        this.modelVariantNames
            .put(
                Item.fromBlock(Blocks.STONE),
                Lists.newArrayList("stone", "granite", "granite_smooth", "diorite", "diorite_smooth", "andesite", "andesite_smooth")
            );
        this.modelVariantNames.put(Item.fromBlock(Blocks.DIRT), Lists.newArrayList("dirt", "coarse_dirt", "podzol"));
        this.modelVariantNames
            .put(
                Item.fromBlock(Blocks.PLANKS),
                Lists.newArrayList("oak_planks", "spruce_planks", "birch_planks", "jungle_planks", "acacia_planks", "dark_oak_planks")
            );
        this.modelVariantNames
            .put(
                Item.fromBlock(Blocks.SAPLING),
                Lists.newArrayList("oak_sapling", "spruce_sapling", "birch_sapling", "jungle_sapling", "acacia_sapling", "dark_oak_sapling")
            );
        this.modelVariantNames.put(Item.fromBlock(Blocks.SAND), Lists.newArrayList("sand", "red_sand"));
        this.modelVariantNames.put(Item.fromBlock(Blocks.LOG), Lists.newArrayList("oak_log", "spruce_log", "birch_log", "jungle_log"));
        this.modelVariantNames.put(Item.fromBlock(Blocks.LEAVES), Lists.newArrayList("oak_leaves", "spruce_leaves", "birch_leaves", "jungle_leaves"));
        this.modelVariantNames.put(Item.fromBlock(Blocks.SPONGE), Lists.newArrayList("sponge", "sponge_wet"));
        this.modelVariantNames.put(Item.fromBlock(Blocks.SANDSTONE), Lists.newArrayList("sandstone", "chiseled_sandstone", "smooth_sandstone"));
        this.modelVariantNames.put(Item.fromBlock(Blocks.RED_SANDSTONE), Lists.newArrayList("red_sandstone", "chiseled_red_sandstone", "smooth_red_sandstone"));
        this.modelVariantNames.put(Item.fromBlock(Blocks.TALLGRASS), Lists.newArrayList("dead_bush", "tall_grass", "fern"));
        this.modelVariantNames.put(Item.fromBlock(Blocks.DEADBUSH), Lists.newArrayList("dead_bush"));
        this.modelVariantNames
            .put(
                Item.fromBlock(Blocks.WOOL),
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
        this.modelVariantNames.put(Item.fromBlock(Blocks.YELLOW_FLOWER), Lists.newArrayList("dandelion"));
        this.modelVariantNames
            .put(
                Item.fromBlock(Blocks.RED_FLOWER),
                Lists.newArrayList("poppy", "blue_orchid", "allium", "houstonia", "red_tulip", "orange_tulip", "white_tulip", "pink_tulip", "oxeye_daisy")
            );
        this.modelVariantNames
            .put(
                Item.fromBlock(Blocks.STONE_SLAB),
                Lists.newArrayList("stone_slab", "sandstone_slab", "cobblestone_slab", "brick_slab", "stone_brick_slab", "nether_brick_slab", "quartz_slab")
            );
        this.modelVariantNames.put(Item.fromBlock(Blocks.STONE_SLAB2), Lists.newArrayList("red_sandstone_slab"));
        this.modelVariantNames
            .put(
                Item.fromBlock(Blocks.STAINED_GLASS),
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
        this.modelVariantNames
            .put(
                Item.fromBlock(Blocks.MONSTER_EGG),
                Lists.newArrayList(
                    "stone_monster_egg",
                    "cobblestone_monster_egg",
                    "stone_brick_monster_egg",
                    "mossy_brick_monster_egg",
                    "cracked_brick_monster_egg",
                    "chiseled_brick_monster_egg"
                )
            );
        this.modelVariantNames
            .put(Item.fromBlock(Blocks.STONE_BRICKS), Lists.newArrayList("stonebrick", "mossy_stonebrick", "cracked_stonebrick", "chiseled_stonebrick"));
        this.modelVariantNames
            .put(Item.fromBlock(Blocks.WOODEN_SLAB), Lists.newArrayList("oak_slab", "spruce_slab", "birch_slab", "jungle_slab", "acacia_slab", "dark_oak_slab"));
        this.modelVariantNames.put(Item.fromBlock(Blocks.COBBLESTONE_WALL), Lists.newArrayList("cobblestone_wall", "mossy_cobblestone_wall"));
        this.modelVariantNames.put(Item.fromBlock(Blocks.ANVIL), Lists.newArrayList("anvil_intact", "anvil_slightly_damaged", "anvil_very_damaged"));
        this.modelVariantNames.put(Item.fromBlock(Blocks.QUARTZ_BLOCK), Lists.newArrayList("quartz_block", "chiseled_quartz_block", "quartz_column"));
        this.modelVariantNames
            .put(
                Item.fromBlock(Blocks.STAINED_TERRACOTTA),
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
        this.modelVariantNames
            .put(
                Item.fromBlock(Blocks.STAINED_GLASS_PANE),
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
        this.modelVariantNames.put(Item.fromBlock(Blocks.LEAVES2), Lists.newArrayList("acacia_leaves", "dark_oak_leaves"));
        this.modelVariantNames.put(Item.fromBlock(Blocks.LOG2), Lists.newArrayList("acacia_log", "dark_oak_log"));
        this.modelVariantNames.put(Item.fromBlock(Blocks.PRISMARINE), Lists.newArrayList("prismarine", "prismarine_bricks", "dark_prismarine"));
        this.modelVariantNames
            .put(
                Item.fromBlock(Blocks.CARPET),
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
        this.modelVariantNames
            .put(Item.fromBlock(Blocks.DOUBLE_PLANT), Lists.newArrayList("sunflower", "syringa", "double_grass", "double_fern", "double_rose", "paeonia"));
        this.modelVariantNames.put(Items.BOW, Lists.newArrayList("bow", "bow_pulling_0", "bow_pulling_1", "bow_pulling_2"));
        this.modelVariantNames.put(Items.COAL, Lists.newArrayList("coal", "charcoal"));
        this.modelVariantNames.put(Items.FISHING_ROD, Lists.newArrayList("fishing_rod", "fishing_rod_cast"));
        this.modelVariantNames.put(Items.RAW_FISH, Lists.newArrayList("cod", "salmon", "clownfish", "pufferfish"));
        this.modelVariantNames.put(Items.COOKED_FISH, Lists.newArrayList("cooked_cod", "cooked_salmon"));
        this.modelVariantNames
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
        this.modelVariantNames.put(Items.POTION, Lists.newArrayList("bottle_drinkable", "bottle_splash"));
        this.modelVariantNames.put(Items.SKULL, Lists.newArrayList("skull_skeleton", "skull_wither", "skull_zombie", "skull_char", "skull_creeper"));
        this.modelVariantNames.put(Item.fromBlock(Blocks.OAK_FENCE_GATE), Lists.newArrayList("oak_fence_gate"));
        this.modelVariantNames.put(Item.fromBlock(Blocks.OAK_FENCE), Lists.newArrayList("oak_fence"));
        this.modelVariantNames.put(Items.OAK_DOOR, Lists.newArrayList("oak_door"));
    }

    private List method_10392(Item var1) {
        List var2 = (List)this.modelVariantNames.get(var1);
        if (var2 == null) {
            var2 = Collections.singletonList(((Identifier)Item.REGISTRY.getIdentifier(var1)).toString());
        }

        return var2;
    }

    private Identifier method_10389(String var1) {
        Identifier var2 = new Identifier(var1);
        return new Identifier(var2.getNamespace(), "item/" + var2.getPath());
    }

    private void method_10404() {
        for (ModelIdentifier var2 : this.variants.keySet()) {
            class_2537 var3 = new class_2537();
            int var4 = 0;

            for (Variant var6 : ((class_2454)this.variants.get(var2)).method_10045()) {
                BlockModel var7 = (BlockModel)this.bakedModels.get(var6.getIdentifier());
                if (var7 != null && var7.method_10018()) {
                    var4++;
                    var3.method_10427(this.method_10386(var7, var6.getRotation(), var6.getUvLock()), var6.getWeight());
                } else {
                    LOGGER.warn("Missing model for: " + var2);
                }
            }

            if (var4 == 0) {
                LOGGER.warn("No weighted models for: " + var2);
            } else if (var4 == 1) {
                this.field_11309.put(var2, var3.method_10428());
            } else {
                this.field_11309.put(var2, var3.method_10426());
            }
        }

        for (Entry var9 : this.modelsToBake.entrySet()) {
            Identifier var10 = (Identifier)var9.getValue();
            ModelIdentifier var11 = new ModelIdentifier((String)var9.getKey(), "inventory");
            BlockModel var12 = (BlockModel)this.bakedModels.get(var10);
            if (var12 == null || !var12.method_10018()) {
                LOGGER.warn("Missing model for: " + var10);
            } else if (this.method_10397(var12)) {
                this.field_11309
                    .put(var11, new BuiltinBakedModel(new class_4801(var12.method_21810(), var12.method_21811(), var12.method_21812(), var12.method_21813())));
            } else {
                this.field_11309.put(var11, this.method_10386(var12, ModelRotation.X0_Y0, false));
            }
        }
    }

    private Set method_10406() {
        HashSet var1 = Sets.newHashSet();
        ArrayList var2 = Lists.newArrayList(this.variants.keySet());
        Collections.sort(var2, new class_4845(this));

        for (ModelIdentifier var4 : var2) {
            class_2454 var5 = (class_2454)this.variants.get(var4);

            for (Variant var7 : var5.method_10045()) {
                BlockModel var8 = (BlockModel)this.bakedModels.get(var7.getIdentifier());
                if (var8 == null) {
                    LOGGER.warn("Missing model for: " + var4);
                } else {
                    var1.addAll(this.method_10385(var8));
                }
            }
        }

        var1.addAll(DEFAULT_TEXTURES);
        return var1;
    }

    private BakedModel method_10386(BlockModel var1, ModelRotation var2, boolean var3) {
        Sprite var4 = (Sprite)this.sprites.get(new Identifier(var1.resolveTexture("particle")));
        class_2535 var5 = new class_2535(var1).method_10420(var4);

        for (ModelElement var7 : var1.getElements()) {
            for (Direction var9 : var7.faces.keySet()) {
                ModelElementFace var10 = (ModelElementFace)var7.faces.get(var9);
                Sprite var11 = (Sprite)this.sprites.get(new Identifier(var1.resolveTexture(var10.textureId)));
                if (var10.cullFace == null) {
                    var5.method_10419(this.method_10384(var7, var10, var11, var9, var2, var3));
                } else {
                    var5.method_10423(var2.rotate(var10.cullFace), this.method_10384(var7, var10, var11, var9, var2, var3));
                }
            }
        }

        return var5.method_10424();
    }

    private BakedQuad method_10384(ModelElement var1, ModelElementFace var2, Sprite var3, Direction var4, ModelRotation var5, boolean var6) {
        return this.BAKED_QUAD_FACTORY.method_10055(var1.field_10910, var1.field_10911, var2, var3, var4, var5, var1.rotation, var6, var1.shade);
    }

    private void method_10407() {
        this.method_10408();

        for (BlockModel var2 : this.bakedModels.values()) {
            var2.refreshParent(this.bakedModels);
        }

        BlockModel.method_10015(this.bakedModels);
    }

    private void method_10408() {
        ArrayDeque var1 = Queues.newArrayDeque();
        HashSet var2 = Sets.newHashSet();

        for (Identifier var4 : this.bakedModels.keySet()) {
            var2.add(var4);
            Identifier var5 = ((BlockModel)this.bakedModels.get(var4)).getId();
            if (var5 != null) {
                var1.add(var5);
            }
        }

        while (!var1.isEmpty()) {
            Identifier var7 = (Identifier)var1.pop();

            try {
                if (this.bakedModels.get(var7) != null) {
                    continue;
                }

                BlockModel var8 = this.getModel(var7);
                this.bakedModels.put(var7, var8);
                Identifier var9 = var8.getId();
                if (var9 != null && !var2.contains(var9)) {
                    var1.add(var9);
                }
            } catch (Exception var6) {
                LOGGER.warn("In parent chain: " + JOINER.join(this.method_10403(var7)) + "; unable to load model: '" + var7 + "'", var6);
            }

            var2.add(var7);
        }
    }

    private List method_10403(Identifier var1) {
        ArrayList var2 = Lists.newArrayList(var1);
        Identifier var3 = var1;

        while ((var3 = this.method_10405(var3)) != null) {
            var2.add(0, var3);
        }

        return var2;
    }

    private Identifier method_10405(Identifier var1) {
        for (Entry var3 : this.bakedModels.entrySet()) {
            BlockModel var4 = (BlockModel)var3.getValue();
            if (var4 != null && var1.equals(var4.getId())) {
                return (Identifier)var3.getKey();
            }
        }

        return null;
    }

    private Set method_10385(BlockModel var1) {
        HashSet var2 = Sets.newHashSet();

        for (ModelElement var4 : var1.getElements()) {
            for (ModelElementFace var6 : var4.faces.values()) {
                Identifier var7 = new Identifier(var1.resolveTexture(var6.textureId));
                var2.add(var7);
            }
        }

        var2.add(new Identifier(var1.resolveTexture("particle")));
        return var2;
    }

    private void method_10409() {
        Set var1 = this.method_10406();
        var1.addAll(this.method_10410());
        var1.remove(SpriteAtlasTexture.MISSING);
        class_4846 var2 = new class_4846(this, var1);
        this.atlas.method_10315(this.resourceManager, var2);
        this.sprites.put(new Identifier("missingno"), this.atlas.getTexture());
    }

    private Set method_10410() {
        HashSet var1 = Sets.newHashSet();

        for (Identifier var3 : this.modelsToBake.values()) {
            BlockModel var4 = (BlockModel)this.bakedModels.get(var3);
            if (var4 != null) {
                var1.add(new Identifier(var4.resolveTexture("particle")));
                if (this.method_10394(var4)) {
                    for (String var11 : ItemModelGenerator.LAYERS) {
                        Identifier var12 = new Identifier(var4.resolveTexture(var11));
                        if (var4.getRootModel() == BUILTIN_COMPASS && !SpriteAtlasTexture.MISSING.equals(var12)) {
                            Sprite.setCompassTex(var12.toString());
                        } else if (var4.getRootModel() == BUILTIN_CLOCK && !SpriteAtlasTexture.MISSING.equals(var12)) {
                            Sprite.setClockTex(var12.toString());
                        }

                        var1.add(var12);
                    }
                } else if (!this.method_10397(var4)) {
                    for (ModelElement var6 : var4.getElements()) {
                        for (ModelElementFace var8 : var6.faces.values()) {
                            Identifier var9 = new Identifier(var4.resolveTexture(var8.textureId));
                            var1.add(var9);
                        }
                    }
                }
            }
        }

        return var1;
    }

    private boolean method_10394(BlockModel var1) {
        if (var1 == null) {
            return false;
        }

        BlockModel var2 = var1.getRootModel();
        return var2 == BUILTIN_GENERATED || var2 == BUILTIN_COMPASS || var2 == BUILTIN_CLOCK;
    }

    private boolean method_10397(BlockModel var1) {
        if (var1 == null) {
            return false;
        }

        BlockModel var2 = var1.getRootModel();
        return var2 == BUILTIN_ENTITY;
    }

    private void method_10411() {
        for (Identifier var2 : this.modelsToBake.values()) {
            BlockModel var3 = (BlockModel)this.bakedModels.get(var2);
            if (this.method_10394(var3)) {
                BlockModel var4 = this.method_10400(var3);
                if (var4 != null) {
                    var4.field_10928 = var2.toString();
                }

                this.bakedModels.put(var2, var4);
            } else if (this.method_10397(var3)) {
                this.bakedModels.put(var2, var3);
            }
        }

        for (Sprite var6 : this.sprites.values()) {
            if (!var6.hasMeta()) {
                var6.clearFrames();
            }
        }
    }

    private BlockModel method_10400(BlockModel var1) {
        return this.ITEM_MODEL_GENERATOR.method_10065(this.atlas, var1);
    }

    static {
        BUILTIN_MODEL_DEFINITIONS.put(
            "missing",
            "{ \"textures\": {   \"particle\": \"missingno\",   \"missingno\": \"missingno\"}, \"elements\": [ {     \"from\": [ 0, 0, 0 ],     \"to\": [ 16, 16, 16 ],     \"faces\": {         \"down\":  { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"down\", \"texture\": \"#missingno\" },         \"up\":    { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"up\", \"texture\": \"#missingno\" },         \"north\": { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"north\", \"texture\": \"#missingno\" },         \"south\": { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"south\", \"texture\": \"#missingno\" },         \"west\":  { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"west\", \"texture\": \"#missingno\" },         \"east\":  { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"east\", \"texture\": \"#missingno\" }    }}]}"
        );
        BUILTIN_GENERATED.field_10928 = "generation marker";
        BUILTIN_COMPASS.field_10928 = "compass generation marker";
        BUILTIN_CLOCK.field_10928 = "class generation marker";
        BUILTIN_ENTITY.field_10928 = "block entity marker";
    }
}

