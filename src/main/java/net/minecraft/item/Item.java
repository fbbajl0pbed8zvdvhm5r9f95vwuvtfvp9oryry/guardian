package net.minecraft.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.InfestedBlock;
import net.minecraft.block.Log1Block;
import net.minecraft.block.Log2Block;
import net.minecraft.block.PlanksBlock;
import net.minecraft.block.QuartzBlock;
import net.minecraft.block.SandBlock;
import net.minecraft.block.SandstoneBlock;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.StoneBrickBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectStrings;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Rarity;
import net.minecraft.util.UseAction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.SimpleRegistry;
import net.minecraft.world.World;

/**
 * The Item class provides useful methods and fields for creation of Items.
 *  All items extend the Item class.
 *  The Item class also registers all items.
 * @see net.minecraft.item.Items
 */
public class Item {
    /**
     * The Registry where all items get registered to.
     */
    public static final SimpleRegistry REGISTRY = new SimpleRegistry();
    protected static final UUID ATTACK_DAMAGE_MODIFIER_UUID = UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF");
    /**
     * The Item's ItemGroup
     */
    private ItemGroup group;
    protected static Random RANDOM = new Random();
    /**
     * The maximum stack size of an item
     */
    protected int maxCount = 64;
    /**
     * The maximum durability of an Item
     */
    private int maxDamage;
    /**
     * Sets whether the item is handheld
     */
    protected boolean handheld;
    /**
     * Sets whether the item has durability
     */
    protected boolean damageable;
    /**
     * The item's recipe remainder. Used by Buckets and potions.
     * @see net.minecraft.item.PotionItem
     * @see net.minecraft.item.BucketItem
     */
    private Item recipeRemainder;
    /**
     * A description of the brewing recipe for their ingredients
     */
    private String statusEffectString;
    /**
     * The Item's translation key.
     */
    private String translationKey;
    @Environment(EnvType.CLIENT)
    protected Texture texture;
    protected String textureName;

    /**
     * Returns a numeric id for an Item
     * @return Numeric Id
     */
    public static int getRawId(Item var0) {
        return var0 == null ? 0 : REGISTRY.getRawId(var0);
    }

    /**
     * Returns an Item for its numeric Id
     * @return Item
     */
    public static Item byRawId(int var0) {
        return (Item)REGISTRY.getByRawId(var0);
    }

    /**
     * Returns a BlockItem from a block
     * @return Block
     */
    public static Item fromBlock(Block var0) {
        return byRawId(Block.getIdByBlock(var0));
    }

    /**
     * This is the main method in the Item class. Both Items and BlockItems get registered here.
     * The Item Ids starts from 256. The fields in the class Items can not be accessed before this method is called.
     * @see net.minecraft.item.Items
     */
    public static void setup() {
        REGISTRY.add(256, "iron_shovel", new ShovelItem(ToolMaterial.IRON).setTranslationKey("shovelIron").setTextureName("iron_shovel"));
        REGISTRY.add(257, "iron_pickaxe", new PickaxeItem(ToolMaterial.IRON).setTranslationKey("pickaxeIron").setTextureName("iron_pickaxe"));
        REGISTRY.add(258, "iron_axe", new AxeItem(ToolMaterial.IRON).setTranslationKey("hatchetIron").setTextureName("iron_axe"));
        REGISTRY.add(259, "flint_and_steel", new FlintAndSteelItem().setTranslationKey("flintAndSteel").setTextureName("flint_and_steel"));
        REGISTRY.add(260, "apple", new FoodItem(4, 0.3F, false).setTranslationKey("apple").setTextureName("apple"));
        REGISTRY.add(261, "bow", new BowItem().setTranslationKey("bow").setTextureName("bow"));
        REGISTRY.add(262, "arrow", new Item().setTranslationKey("arrow").setItemGroup(ItemGroup.COMBAT).setTextureName("arrow"));
        REGISTRY.add(263, "coal", new CoalItem().setTranslationKey("coal").setTextureName("coal"));
        REGISTRY.add(264, "diamond", new Item().setTranslationKey("diamond").setItemGroup(ItemGroup.MATERIALS).setTextureName("diamond"));
        REGISTRY.add(265, "iron_ingot", new Item().setTranslationKey("ingotIron").setItemGroup(ItemGroup.MATERIALS).setTextureName("iron_ingot"));
        REGISTRY.add(266, "gold_ingot", new Item().setTranslationKey("ingotGold").setItemGroup(ItemGroup.MATERIALS).setTextureName("gold_ingot"));
        REGISTRY.add(267, "iron_sword", new SwordItem(ToolMaterial.IRON).setTranslationKey("swordIron").setTextureName("iron_sword"));
        REGISTRY.add(268, "wooden_sword", new SwordItem(ToolMaterial.WOOD).setTranslationKey("swordWood").setTextureName("wood_sword"));
        REGISTRY.add(269, "wooden_shovel", new ShovelItem(ToolMaterial.WOOD).setTranslationKey("shovelWood").setTextureName("wood_shovel"));
        REGISTRY.add(270, "wooden_pickaxe", new PickaxeItem(ToolMaterial.WOOD).setTranslationKey("pickaxeWood").setTextureName("wood_pickaxe"));
        REGISTRY.add(271, "wooden_axe", new AxeItem(ToolMaterial.WOOD).setTranslationKey("hatchetWood").setTextureName("wood_axe"));
        REGISTRY.add(272, "stone_sword", new SwordItem(ToolMaterial.STONE).setTranslationKey("swordStone").setTextureName("stone_sword"));
        REGISTRY.add(273, "stone_shovel", new ShovelItem(ToolMaterial.STONE).setTranslationKey("shovelStone").setTextureName("stone_shovel"));
        REGISTRY.add(274, "stone_pickaxe", new PickaxeItem(ToolMaterial.STONE).setTranslationKey("pickaxeStone").setTextureName("stone_pickaxe"));
        REGISTRY.add(275, "stone_axe", new AxeItem(ToolMaterial.STONE).setTranslationKey("hatchetStone").setTextureName("stone_axe"));
        REGISTRY.add(276, "diamond_sword", new SwordItem(ToolMaterial.DIAMOND).setTranslationKey("swordDiamond").setTextureName("diamond_sword"));
        REGISTRY.add(277, "diamond_shovel", new ShovelItem(ToolMaterial.DIAMOND).setTranslationKey("shovelDiamond").setTextureName("diamond_shovel"));
        REGISTRY.add(278, "diamond_pickaxe", new PickaxeItem(ToolMaterial.DIAMOND).setTranslationKey("pickaxeDiamond").setTextureName("diamond_pickaxe"));
        REGISTRY.add(279, "diamond_axe", new AxeItem(ToolMaterial.DIAMOND).setTranslationKey("hatchetDiamond").setTextureName("diamond_axe"));
        REGISTRY.add(280, "stick", new Item().setHandheld().setTranslationKey("stick").setItemGroup(ItemGroup.MATERIALS).setTextureName("stick"));
        REGISTRY.add(281, "bowl", new Item().setTranslationKey("bowl").setItemGroup(ItemGroup.MATERIALS).setTextureName("bowl"));
        REGISTRY.add(282, "mushroom_stew", new StewItem(6).setTranslationKey("mushroomStew").setTextureName("mushroom_stew"));
        REGISTRY.add(283, "golden_sword", new SwordItem(ToolMaterial.GOLD).setTranslationKey("swordGold").setTextureName("gold_sword"));
        REGISTRY.add(284, "golden_shovel", new ShovelItem(ToolMaterial.GOLD).setTranslationKey("shovelGold").setTextureName("gold_shovel"));
        REGISTRY.add(285, "golden_pickaxe", new PickaxeItem(ToolMaterial.GOLD).setTranslationKey("pickaxeGold").setTextureName("gold_pickaxe"));
        REGISTRY.add(286, "golden_axe", new AxeItem(ToolMaterial.GOLD).setTranslationKey("hatchetGold").setTextureName("gold_axe"));
        REGISTRY.add(287, "string", new PlaceableItem(Blocks.TRIPWIRE).setTranslationKey("string").setItemGroup(ItemGroup.MATERIALS).setTextureName("string"));
        REGISTRY.add(288, "feather", new Item().setTranslationKey("feather").setItemGroup(ItemGroup.MATERIALS).setTextureName("feather"));
        REGISTRY.add(
            289,
            "gunpowder",
            new Item()
                .setTranslationKey("sulphur")
                .setStatusEffectString(StatusEffectStrings.GUNPOWDER)
                .setItemGroup(ItemGroup.MATERIALS)
                .setTextureName("gunpowder")
        );
        REGISTRY.add(290, "wooden_hoe", new HoeItem(ToolMaterial.WOOD).setTranslationKey("hoeWood").setTextureName("wood_hoe"));
        REGISTRY.add(291, "stone_hoe", new HoeItem(ToolMaterial.STONE).setTranslationKey("hoeStone").setTextureName("stone_hoe"));
        REGISTRY.add(292, "iron_hoe", new HoeItem(ToolMaterial.IRON).setTranslationKey("hoeIron").setTextureName("iron_hoe"));
        REGISTRY.add(293, "diamond_hoe", new HoeItem(ToolMaterial.DIAMOND).setTranslationKey("hoeDiamond").setTextureName("diamond_hoe"));
        REGISTRY.add(294, "golden_hoe", new HoeItem(ToolMaterial.GOLD).setTranslationKey("hoeGold").setTextureName("gold_hoe"));
        REGISTRY.add(295, "wheat_seeds", new SeedItem(Blocks.WHEAT, Blocks.FARMLAND).setTranslationKey("seeds").setTextureName("seeds_wheat"));
        REGISTRY.add(296, "wheat", new Item().setTranslationKey("wheat").setItemGroup(ItemGroup.MATERIALS).setTextureName("wheat"));
        REGISTRY.add(297, "bread", new FoodItem(5, 0.6F, false).setTranslationKey("bread").setTextureName("bread"));
        REGISTRY.add(298, "leather_helmet", new ArmorItem(ArmorMaterial.CLOTH, 0, 0).setTranslationKey("helmetCloth").setTextureName("leather_helmet"));
        REGISTRY.add(
            299, "leather_chestplate", new ArmorItem(ArmorMaterial.CLOTH, 0, 1).setTranslationKey("chestplateCloth").setTextureName("leather_chestplate")
        );
        REGISTRY.add(300, "leather_leggings", new ArmorItem(ArmorMaterial.CLOTH, 0, 2).setTranslationKey("leggingsCloth").setTextureName("leather_leggings"));
        REGISTRY.add(301, "leather_boots", new ArmorItem(ArmorMaterial.CLOTH, 0, 3).setTranslationKey("bootsCloth").setTextureName("leather_boots"));
        REGISTRY.add(302, "chainmail_helmet", new ArmorItem(ArmorMaterial.CHAIN, 1, 0).setTranslationKey("helmetChain").setTextureName("chainmail_helmet"));
        REGISTRY.add(
            303, "chainmail_chestplate", new ArmorItem(ArmorMaterial.CHAIN, 1, 1).setTranslationKey("chestplateChain").setTextureName("chainmail_chestplate")
        );
        REGISTRY.add(
            304, "chainmail_leggings", new ArmorItem(ArmorMaterial.CHAIN, 1, 2).setTranslationKey("leggingsChain").setTextureName("chainmail_leggings")
        );
        REGISTRY.add(305, "chainmail_boots", new ArmorItem(ArmorMaterial.CHAIN, 1, 3).setTranslationKey("bootsChain").setTextureName("chainmail_boots"));
        REGISTRY.add(306, "iron_helmet", new ArmorItem(ArmorMaterial.IRON, 2, 0).setTranslationKey("helmetIron").setTextureName("iron_helmet"));
        REGISTRY.add(307, "iron_chestplate", new ArmorItem(ArmorMaterial.IRON, 2, 1).setTranslationKey("chestplateIron").setTextureName("iron_chestplate"));
        REGISTRY.add(308, "iron_leggings", new ArmorItem(ArmorMaterial.IRON, 2, 2).setTranslationKey("leggingsIron").setTextureName("iron_leggings"));
        REGISTRY.add(309, "iron_boots", new ArmorItem(ArmorMaterial.IRON, 2, 3).setTranslationKey("bootsIron").setTextureName("iron_boots"));
        REGISTRY.add(310, "diamond_helmet", new ArmorItem(ArmorMaterial.DIAMOND, 3, 0).setTranslationKey("helmetDiamond").setTextureName("diamond_helmet"));
        REGISTRY.add(
            311, "diamond_chestplate", new ArmorItem(ArmorMaterial.DIAMOND, 3, 1).setTranslationKey("chestplateDiamond").setTextureName("diamond_chestplate")
        );
        REGISTRY.add(
            312, "diamond_leggings", new ArmorItem(ArmorMaterial.DIAMOND, 3, 2).setTranslationKey("leggingsDiamond").setTextureName("diamond_leggings")
        );
        REGISTRY.add(313, "diamond_boots", new ArmorItem(ArmorMaterial.DIAMOND, 3, 3).setTranslationKey("bootsDiamond").setTextureName("diamond_boots"));
        REGISTRY.add(314, "golden_helmet", new ArmorItem(ArmorMaterial.GOLD, 4, 0).setTranslationKey("helmetGold").setTextureName("gold_helmet"));
        REGISTRY.add(315, "golden_chestplate", new ArmorItem(ArmorMaterial.GOLD, 4, 1).setTranslationKey("chestplateGold").setTextureName("gold_chestplate"));
        REGISTRY.add(316, "golden_leggings", new ArmorItem(ArmorMaterial.GOLD, 4, 2).setTranslationKey("leggingsGold").setTextureName("gold_leggings"));
        REGISTRY.add(317, "golden_boots", new ArmorItem(ArmorMaterial.GOLD, 4, 3).setTranslationKey("bootsGold").setTextureName("gold_boots"));
        REGISTRY.add(318, "flint", new Item().setTranslationKey("flint").setItemGroup(ItemGroup.MATERIALS).setTextureName("flint"));
        REGISTRY.add(319, "porkchop", new FoodItem(3, 0.3F, true).setTranslationKey("porkchopRaw").setTextureName("porkchop_raw"));
        REGISTRY.add(320, "cooked_porkchop", new FoodItem(8, 0.8F, true).setTranslationKey("porkchopCooked").setTextureName("porkchop_cooked"));
        REGISTRY.add(321, "painting", new WallHangableItem(PaintingEntity.class).setTranslationKey("painting").setTextureName("painting"));
        REGISTRY.add(
            322,
            "golden_apple",
            new AppleItem(4, 1.2F, false)
                .alwaysEdible()
                .setStatusEffect(StatusEffect.REGENERATION.id, 5, 1, 1.0F)
                .setTranslationKey("appleGold")
                .setTextureName("apple_golden")
        );
        REGISTRY.add(323, "sign", new SignItem().setTranslationKey("sign").setTextureName("sign"));
        REGISTRY.add(324, "wooden_door", new WoodenDoorItem(Material.WOOD).setTranslationKey("doorWood").setTextureName("door_wood"));
        Item var0 = new BucketItem(Blocks.AIR).setTranslationKey("bucket").setMaxCount(16).setTextureName("bucket_empty");
        REGISTRY.add(325, "bucket", var0);
        REGISTRY.add(
            326, "water_bucket", new BucketItem(Blocks.FLOWING_WATER).setTranslationKey("bucketWater").setRecipeRemainder(var0).setTextureName("bucket_water")
        );
        REGISTRY.add(
            327, "lava_bucket", new BucketItem(Blocks.FLOWING_LAVA).setTranslationKey("bucketLava").setRecipeRemainder(var0).setTextureName("bucket_lava")
        );
        REGISTRY.add(328, "minecart", new MinecartItem(0).setTranslationKey("minecart").setTextureName("minecart_normal"));
        REGISTRY.add(329, "saddle", new SaddleItem().setTranslationKey("saddle").setTextureName("saddle"));
        REGISTRY.add(330, "iron_door", new WoodenDoorItem(Material.IRON).setTranslationKey("doorIron").setTextureName("door_iron"));
        REGISTRY.add(
            331,
            "redstone",
            new RedstoneItem().setTranslationKey("redstone").setStatusEffectString(StatusEffectStrings.REDSTONE).setTextureName("redstone_dust")
        );
        REGISTRY.add(332, "snowball", new SnowballItem().setTranslationKey("snowball").setTextureName("snowball"));
        REGISTRY.add(333, "boat", new BoatItem().setTranslationKey("boat").setTextureName("boat"));
        REGISTRY.add(334, "leather", new Item().setTranslationKey("leather").setItemGroup(ItemGroup.MATERIALS).setTextureName("leather"));
        REGISTRY.add(335, "milk_bucket", new MilkBucketItem().setTranslationKey("milk").setRecipeRemainder(var0).setTextureName("bucket_milk"));
        REGISTRY.add(336, "brick", new Item().setTranslationKey("brick").setItemGroup(ItemGroup.MATERIALS).setTextureName("brick"));
        REGISTRY.add(337, "clay_ball", new Item().setTranslationKey("clay").setItemGroup(ItemGroup.MATERIALS).setTextureName("clay_ball"));
        REGISTRY.add(338, "reeds", new PlaceableItem(Blocks.SUGARCANE).setTranslationKey("reeds").setItemGroup(ItemGroup.MATERIALS).setTextureName("reeds"));
        REGISTRY.add(339, "paper", new Item().setTranslationKey("paper").setItemGroup(ItemGroup.MISC).setTextureName("paper"));
        REGISTRY.add(340, "book", new BookItem().setTranslationKey("book").setItemGroup(ItemGroup.MISC).setTextureName("book_normal"));
        REGISTRY.add(341, "slime_ball", new Item().setTranslationKey("slimeball").setItemGroup(ItemGroup.MISC).setTextureName("slimeball"));
        REGISTRY.add(342, "chest_minecart", new MinecartItem(1).setTranslationKey("minecartChest").setTextureName("minecart_chest"));
        REGISTRY.add(343, "furnace_minecart", new MinecartItem(2).setTranslationKey("minecartFurnace").setTextureName("minecart_furnace"));
        REGISTRY.add(344, "egg", new EggItem().setTranslationKey("egg").setTextureName("egg"));
        REGISTRY.add(345, "compass", new Item().setTranslationKey("compass").setItemGroup(ItemGroup.TOOLS).setTextureName("compass"));
        REGISTRY.add(346, "fishing_rod", new FishingRodItem().setTranslationKey("fishingRod").setTextureName("fishing_rod"));
        REGISTRY.add(347, "clock", new Item().setTranslationKey("clock").setItemGroup(ItemGroup.TOOLS).setTextureName("clock"));
        REGISTRY.add(
            348,
            "glowstone_dust",
            new Item()
                .setTranslationKey("yellowDust")
                .setStatusEffectString(StatusEffectStrings.GLOWSTONE)
                .setItemGroup(ItemGroup.MATERIALS)
                .setTextureName("glowstone_dust")
        );
        REGISTRY.add(349, "fish", new FishItem(false).setTranslationKey("fish").setTextureName("fish_raw").setUnbreakable(true));
        REGISTRY.add(350, "cooked_fished", new FishItem(true).setTranslationKey("fish").setTextureName("fish_cooked").setUnbreakable(true));
        REGISTRY.add(351, "dye", new DyeItem().setTranslationKey("dyePowder").setTextureName("dye_powder"));
        REGISTRY.add(352, "bone", new Item().setTranslationKey("bone").setHandheld().setItemGroup(ItemGroup.MISC).setTextureName("bone"));
        REGISTRY.add(
            353,
            "sugar",
            new Item().setTranslationKey("sugar").setStatusEffectString(StatusEffectStrings.SUGAR).setItemGroup(ItemGroup.MATERIALS).setTextureName("sugar")
        );
        REGISTRY.add(354, "cake", new PlaceableItem(Blocks.CAKE).setMaxCount(1).setTranslationKey("cake").setItemGroup(ItemGroup.FOOD).setTextureName("cake"));
        REGISTRY.add(355, "bed", new BedItem().setMaxCount(1).setTranslationKey("bed").setTextureName("bed"));
        REGISTRY.add(
            356,
            "repeater",
            new PlaceableItem(Blocks.UNPOWERED_REPEATER).setTranslationKey("diode").setItemGroup(ItemGroup.REDSTONE).setTextureName("repeater")
        );
        REGISTRY.add(357, "cookie", new FoodItem(2, 0.1F, false).setTranslationKey("cookie").setTextureName("cookie"));
        REGISTRY.add(358, "filled_map", new FilledMapItem().setTranslationKey("map").setTextureName("map_filled"));
        REGISTRY.add(359, "shears", new ShearsItem().setTranslationKey("shears").setTextureName("shears"));
        REGISTRY.add(360, "melon", new FoodItem(2, 0.3F, false).setTranslationKey("melon").setTextureName("melon"));
        REGISTRY.add(
            361, "pumpkin_seeds", new SeedItem(Blocks.PUMPKIN_STEM, Blocks.FARMLAND).setTranslationKey("seeds_pumpkin").setTextureName("seeds_pumpkin")
        );
        REGISTRY.add(362, "melon_seeds", new SeedItem(Blocks.MELON_STEM, Blocks.FARMLAND).setTranslationKey("seeds_melon").setTextureName("seeds_melon"));
        REGISTRY.add(363, "beef", new FoodItem(3, 0.3F, true).setTranslationKey("beefRaw").setTextureName("beef_raw"));
        REGISTRY.add(364, "cooked_beef", new FoodItem(8, 0.8F, true).setTranslationKey("beefCooked").setTextureName("beef_cooked"));
        REGISTRY.add(
            365,
            "chicken",
            new FoodItem(2, 0.3F, true).setStatusEffect(StatusEffect.HUNGER.id, 30, 0, 0.3F).setTranslationKey("chickenRaw").setTextureName("chicken_raw")
        );
        REGISTRY.add(366, "cooked_chicken", new FoodItem(6, 0.6F, true).setTranslationKey("chickenCooked").setTextureName("chicken_cooked"));
        REGISTRY.add(
            367,
            "rotten_flesh",
            new FoodItem(4, 0.1F, true).setStatusEffect(StatusEffect.HUNGER.id, 30, 0, 0.8F).setTranslationKey("rottenFlesh").setTextureName("rotten_flesh")
        );
        REGISTRY.add(368, "ender_pearl", new EnderPearlItem().setTranslationKey("enderPearl").setTextureName("ender_pearl"));
        REGISTRY.add(369, "blaze_rod", new Item().setTranslationKey("blazeRod").setItemGroup(ItemGroup.MATERIALS).setTextureName("blaze_rod"));
        REGISTRY.add(
            370,
            "ghast_tear",
            new Item()
                .setTranslationKey("ghastTear")
                .setStatusEffectString(StatusEffectStrings.GHAST_TEAR)
                .setItemGroup(ItemGroup.BREWING)
                .setTextureName("ghast_tear")
        );
        REGISTRY.add(371, "gold_nugget", new Item().setTranslationKey("goldNugget").setItemGroup(ItemGroup.MATERIALS).setTextureName("gold_nugget"));
        REGISTRY.add(
            372,
            "nether_wart",
            new SeedItem(Blocks.NETHER_WART, Blocks.SOULSAND).setTranslationKey("netherStalkSeeds").setStatusEffectString("+4").setTextureName("nether_wart")
        );
        REGISTRY.add(373, "potion", new PotionItem().setTranslationKey("potion").setTextureName("potion"));
        REGISTRY.add(374, "glass_bottle", new GlassBottleItem().setTranslationKey("glassBottle").setTextureName("potion_bottle_empty"));
        REGISTRY.add(
            375,
            "spider_eye",
            new FoodItem(2, 0.8F, false)
                .setStatusEffect(StatusEffect.POISON.id, 5, 0, 1.0F)
                .setTranslationKey("spiderEye")
                .setStatusEffectString(StatusEffectStrings.POISON)
                .setTextureName("spider_eye")
        );
        REGISTRY.add(
            376,
            "fermented_spider_eye",
            new Item()
                .setTranslationKey("fermentedSpiderEye")
                .setStatusEffectString(StatusEffectStrings.FERMENTED_SPIDER_EYE)
                .setItemGroup(ItemGroup.BREWING)
                .setTextureName("spider_eye_fermented")
        );
        REGISTRY.add(
            377,
            "blaze_powder",
            new Item()
                .setTranslationKey("blazePowder")
                .setStatusEffectString(StatusEffectStrings.BLAZE_POWDER)
                .setItemGroup(ItemGroup.BREWING)
                .setTextureName("blaze_powder")
        );
        REGISTRY.add(
            378,
            "magma_cream",
            new Item()
                .setTranslationKey("magmaCream")
                .setStatusEffectString(StatusEffectStrings.MAGMA_CREAM)
                .setItemGroup(ItemGroup.BREWING)
                .setTextureName("magma_cream")
        );
        REGISTRY.add(
            379,
            "brewing_stand",
            new PlaceableItem(Blocks.BREWING_STAND).setTranslationKey("brewingStand").setItemGroup(ItemGroup.BREWING).setTextureName("brewing_stand")
        );
        REGISTRY.add(
            380, "cauldron", new PlaceableItem(Blocks.CAULDRON).setTranslationKey("cauldron").setItemGroup(ItemGroup.BREWING).setTextureName("cauldron")
        );
        REGISTRY.add(381, "ender_eye", new EnderEyeItem().setTranslationKey("eyeOfEnder").setTextureName("ender_eye"));
        REGISTRY.add(
            382,
            "speckled_melon",
            new Item()
                .setTranslationKey("speckledMelon")
                .setStatusEffectString(StatusEffectStrings.GLISTERING_MELON)
                .setItemGroup(ItemGroup.BREWING)
                .setTextureName("melon_speckled")
        );
        REGISTRY.add(383, "spawn_egg", new SpawnEggItem().setTranslationKey("monsterPlacer").setTextureName("spawn_egg"));
        REGISTRY.add(384, "experience_bottle", new ExperienceBottleItem().setTranslationKey("expBottle").setTextureName("experience_bottle"));
        REGISTRY.add(385, "fire_charge", new FireChargeItem().setTranslationKey("fireball").setTextureName("fireball"));
        REGISTRY.add(386, "writable_book", new WritableBookItem().setTranslationKey("writingBook").setItemGroup(ItemGroup.MISC).setTextureName("book_writable"));
        REGISTRY.add(387, "written_book", new WrittenBookItem().setTranslationKey("writtenBook").setTextureName("book_written").setMaxCount(16));
        REGISTRY.add(388, "emerald", new Item().setTranslationKey("emerald").setItemGroup(ItemGroup.MATERIALS).setTextureName("emerald"));
        REGISTRY.add(389, "item_frame", new WallHangableItem(ItemFrameEntity.class).setTranslationKey("frame").setTextureName("item_frame"));
        REGISTRY.add(
            390,
            "flower_pot",
            new PlaceableItem(Blocks.FLOWER_POT).setTranslationKey("flowerPot").setItemGroup(ItemGroup.DECORATIONS).setTextureName("flower_pot")
        );
        REGISTRY.add(391, "carrot", new CropItem(4, 0.6F, Blocks.CARROTS, Blocks.FARMLAND).setTranslationKey("carrots").setTextureName("carrot"));
        REGISTRY.add(392, "potato", new CropItem(1, 0.3F, Blocks.POTATOES, Blocks.FARMLAND).setTranslationKey("potato").setTextureName("potato"));
        REGISTRY.add(393, "baked_potato", new FoodItem(6, 0.6F, false).setTranslationKey("potatoBaked").setTextureName("potato_baked"));
        REGISTRY.add(
            394,
            "poisonous_potato",
            new FoodItem(2, 0.3F, false)
                .setStatusEffect(StatusEffect.POISON.id, 5, 0, 0.6F)
                .setTranslationKey("potatoPoisonous")
                .setTextureName("potato_poisonous")
        );
        REGISTRY.add(395, "map", new EmptyMapItem().setTranslationKey("emptyMap").setTextureName("map_empty"));
        REGISTRY.add(
            396,
            "golden_carrot",
            new FoodItem(6, 1.2F, false)
                .setTranslationKey("carrotGolden")
                .setStatusEffectString(StatusEffectStrings.GOLDEN_CARROT)
                .setTextureName("carrot_golden")
        );
        REGISTRY.add(397, "skull", new SkullItem().setTranslationKey("skull").setTextureName("skull"));
        REGISTRY.add(398, "carrot_on_a_stick", new CarrotOnAStickItem().setTranslationKey("carrotOnAStick").setTextureName("carrot_on_a_stick"));
        REGISTRY.add(399, "nether_star", new NetherStarItem().setTranslationKey("netherStar").setItemGroup(ItemGroup.MATERIALS).setTextureName("nether_star"));
        REGISTRY.add(
            400, "pumpkin_pie", new FoodItem(8, 0.3F, false).setTranslationKey("pumpkinPie").setItemGroup(ItemGroup.FOOD).setTextureName("pumpkin_pie")
        );
        REGISTRY.add(401, "fireworks", new FireworkItem().setTranslationKey("fireworks").setTextureName("fireworks"));
        REGISTRY.add(
            402,
            "firework_charge",
            new FireworkChargeItem().setTranslationKey("fireworksCharge").setItemGroup(ItemGroup.MISC).setTextureName("fireworks_charge")
        );
        REGISTRY.add(403, "enchanted_book", new EnchantedBookItem().setMaxCount(1).setTranslationKey("enchantedBook").setTextureName("book_enchanted"));
        REGISTRY.add(
            404,
            "comparator",
            new PlaceableItem(Blocks.UNPOWERED_COMPARATOR).setTranslationKey("comparator").setItemGroup(ItemGroup.REDSTONE).setTextureName("comparator")
        );
        REGISTRY.add(405, "netherbrick", new Item().setTranslationKey("netherbrick").setItemGroup(ItemGroup.MATERIALS).setTextureName("netherbrick"));
        REGISTRY.add(406, "quartz", new Item().setTranslationKey("netherquartz").setItemGroup(ItemGroup.MATERIALS).setTextureName("quartz"));
        REGISTRY.add(407, "tnt_minecart", new MinecartItem(3).setTranslationKey("minecartTnt").setTextureName("minecart_tnt"));
        REGISTRY.add(408, "hopper_minecart", new MinecartItem(5).setTranslationKey("minecartHopper").setTextureName("minecart_hopper"));
        REGISTRY.add(
            417,
            "iron_horse_armor",
            new Item().setTranslationKey("horsearmormetal").setMaxCount(1).setItemGroup(ItemGroup.MISC).setTextureName("iron_horse_armor")
        );
        REGISTRY.add(
            418,
            "golden_horse_armor",
            new Item().setTranslationKey("horsearmorgold").setMaxCount(1).setItemGroup(ItemGroup.MISC).setTextureName("gold_horse_armor")
        );
        REGISTRY.add(
            419,
            "diamond_horse_armor",
            new Item().setTranslationKey("horsearmordiamond").setMaxCount(1).setItemGroup(ItemGroup.MISC).setTextureName("diamond_horse_armor")
        );
        REGISTRY.add(420, "lead", new LeadItem().setTranslationKey("leash").setTextureName("lead"));
        REGISTRY.add(421, "name_tag", new NameTagItem().setTranslationKey("nameTag").setTextureName("name_tag"));
        REGISTRY.add(
            422,
            "command_block_minecart",
            new MinecartItem(6).setTranslationKey("minecartCommandBlock").setTextureName("minecart_command_block").setItemGroup(null)
        );
        REGISTRY.add(2256, "record_13", new MusicDiscItem("13").setTranslationKey("record").setTextureName("record_13"));
        REGISTRY.add(2257, "record_cat", new MusicDiscItem("cat").setTranslationKey("record").setTextureName("record_cat"));
        REGISTRY.add(2258, "record_blocks", new MusicDiscItem("blocks").setTranslationKey("record").setTextureName("record_blocks"));
        REGISTRY.add(2259, "record_chirp", new MusicDiscItem("chirp").setTranslationKey("record").setTextureName("record_chirp"));
        REGISTRY.add(2260, "record_far", new MusicDiscItem("far").setTranslationKey("record").setTextureName("record_far"));
        REGISTRY.add(2261, "record_mall", new MusicDiscItem("mall").setTranslationKey("record").setTextureName("record_mall"));
        REGISTRY.add(2262, "record_mellohi", new MusicDiscItem("mellohi").setTranslationKey("record").setTextureName("record_mellohi"));
        REGISTRY.add(2263, "record_stal", new MusicDiscItem("stal").setTranslationKey("record").setTextureName("record_stal"));
        REGISTRY.add(2264, "record_strad", new MusicDiscItem("strad").setTranslationKey("record").setTextureName("record_strad"));
        REGISTRY.add(2265, "record_ward", new MusicDiscItem("ward").setTranslationKey("record").setTextureName("record_ward"));
        REGISTRY.add(2266, "record_11", new MusicDiscItem("11").setTranslationKey("record").setTextureName("record_11"));
        REGISTRY.add(2267, "record_wait", new MusicDiscItem("wait").setTranslationKey("record").setTextureName("record_wait"));
        HashSet var1 = Sets.newHashSet(
            Blocks.AIR,
            Blocks.BREWING_STAND,
            Blocks.BED,
            Blocks.NETHER_WART,
            Blocks.CAULDRON,
            Blocks.FLOWER_POT,
            Blocks.WHEAT,
            Blocks.SUGARCANE,
            Blocks.CAKE,
            Blocks.SKULL,
            Blocks.PISTON_HEAD,
            Blocks.PISTON_EXTENSION,
            Blocks.LIT_REDSTONE_ORE,
            Blocks.POWERED_REPEATER,
            Blocks.PUMPKIN_STEM,
            Blocks.STANDING_SIGN,
            Blocks.POWERED_COMPARATOR,
            Blocks.TRIPWIRE,
            Blocks.LIT_REDSTONE_LAMP,
            Blocks.MELON_STEM,
            Blocks.UNLIT_REDSTONE_TORCH,
            Blocks.UNPOWERED_COMPARATOR,
            Blocks.REDSTONE_WIRE,
            Blocks.WALL_SIGN,
            Blocks.UNPOWERED_REPEATER,
            Blocks.IRON_DOOR,
            Blocks.WOODEN_DOOR
        );

        for (String var3 : Block.REGISTRY.keySet()) {
            Block var4 = (Block)Block.REGISTRY.get(var3);
            BlockItem var5;
            if (var4 == Blocks.WOOL) {
                var5 = new WoolItem(Blocks.WOOL).setTranslationKey("cloth");
            } else if (var4 == Blocks.STAINED_TERRACOTTA) {
                var5 = new WoolItem(Blocks.STAINED_TERRACOTTA).setTranslationKey("clayHardenedStained");
            } else if (var4 == Blocks.STAINED_GLASS) {
                var5 = new WoolItem(Blocks.STAINED_GLASS).setTranslationKey("stainedGlass");
            } else if (var4 == Blocks.STAINED_GLASS_PANE) {
                var5 = new WoolItem(Blocks.STAINED_GLASS_PANE).setTranslationKey("stainedGlassPane");
            } else if (var4 == Blocks.CARPET) {
                var5 = new WoolItem(Blocks.CARPET).setTranslationKey("woolCarpet");
            } else if (var4 == Blocks.DIRT) {
                var5 = new VariantBlockItem(Blocks.DIRT, Blocks.DIRT, DirtBlock.field_7447).setTranslationKey("dirt");
            } else if (var4 == Blocks.field_7431) {
                var5 = new VariantBlockItem(Blocks.field_7431, Blocks.field_7431, SandBlock.VARIANTS).setTranslationKey("sand");
            } else if (var4 == Blocks.LOG) {
                var5 = new VariantBlockItem(Blocks.LOG, Blocks.LOG, Log1Block.field_7471).setTranslationKey("log");
            } else if (var4 == Blocks.LOG2) {
                var5 = new VariantBlockItem(Blocks.LOG2, Blocks.LOG2, Log2Block.field_7468).setTranslationKey("log");
            } else if (var4 == Blocks.PLANKS) {
                var5 = new VariantBlockItem(Blocks.PLANKS, Blocks.PLANKS, PlanksBlock.field_7493).setTranslationKey("wood");
            } else if (var4 == Blocks.MONSTER_EGG) {
                var5 = new VariantBlockItem(Blocks.MONSTER_EGG, Blocks.MONSTER_EGG, InfestedBlock.field_7465).setTranslationKey("monsterStoneEgg");
            } else if (var4 == Blocks.STONE_BRICKS) {
                var5 = new VariantBlockItem(Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, StoneBrickBlock.field_7491).setTranslationKey("stonebricksmooth");
            } else if (var4 == Blocks.SANDSTONE) {
                var5 = new VariantBlockItem(Blocks.SANDSTONE, Blocks.SANDSTONE, SandstoneBlock.VARIANTS).setTranslationKey("sandStone");
            } else if (var4 == Blocks.QUARTZ_BLOCK) {
                var5 = new VariantBlockItem(Blocks.QUARTZ_BLOCK, Blocks.QUARTZ_BLOCK, QuartzBlock.field_7481).setTranslationKey("quartzBlock");
            } else if (var4 == Blocks.STONE_SLAB) {
                var5 = new StoneSlabItem(Blocks.STONE_SLAB, Blocks.STONE_SLAB, Blocks.DOUBLE_STONE_SLAB, false).setTranslationKey("stoneSlab");
            } else if (var4 == Blocks.DOUBLE_STONE_SLAB) {
                var5 = new StoneSlabItem(Blocks.DOUBLE_STONE_SLAB, Blocks.STONE_SLAB, Blocks.DOUBLE_STONE_SLAB, true).setTranslationKey("stoneSlab");
            } else if (var4 == Blocks.WOODEN_SLAB) {
                var5 = new StoneSlabItem(Blocks.WOODEN_SLAB, Blocks.WOODEN_SLAB, Blocks.DOUBLE_WOODEN_SLAB, false).setTranslationKey("woodSlab");
            } else if (var4 == Blocks.DOUBLE_WOODEN_SLAB) {
                var5 = new StoneSlabItem(Blocks.DOUBLE_WOODEN_SLAB, Blocks.WOODEN_SLAB, Blocks.DOUBLE_WOODEN_SLAB, true).setTranslationKey("woodSlab");
            } else if (var4 == Blocks.SAPLING) {
                var5 = new VariantBlockItem(Blocks.SAPLING, Blocks.SAPLING, SaplingBlock.VARIANTS).setTranslationKey("sapling");
            } else if (var4 == Blocks.LEAVES) {
                var5 = new LeavesItem(Blocks.LEAVES).setTranslationKey("leaves");
            } else if (var4 == Blocks.LEAVES2) {
                var5 = new LeavesItem(Blocks.LEAVES2).setTranslationKey("leaves");
            } else if (var4 == Blocks.VINE) {
                var5 = new GrassBlockItem(Blocks.VINE, false);
            } else if (var4 == Blocks.TALLGRASS) {
                var5 = new GrassBlockItem(Blocks.TALLGRASS, true).setNamed(new String[]{"shrub", "grass", "fern"});
            } else if (var4 == Blocks.YELLOW_FLOWER) {
                var5 = new VariantBlockItem(Blocks.YELLOW_FLOWER, Blocks.YELLOW_FLOWER, FlowerBlock.field_7458).setTranslationKey("flower");
            } else if (var4 == Blocks.RED_FLOWER) {
                var5 = new VariantBlockItem(Blocks.RED_FLOWER, Blocks.RED_FLOWER, FlowerBlock.field_7457).setTranslationKey("rose");
            } else if (var4 == Blocks.SNOW_LAYER) {
                var5 = new SnowLayerItem(Blocks.SNOW_LAYER, Blocks.SNOW_LAYER);
            } else if (var4 == Blocks.LILY_PAD) {
                var5 = new LilyPadItem(Blocks.LILY_PAD);
            } else if (var4 == Blocks.PISTON) {
                var5 = new StickyPistonBlockItem(Blocks.PISTON);
            } else if (var4 == Blocks.STICKY_PISTON) {
                var5 = new StickyPistonBlockItem(Blocks.STICKY_PISTON);
            } else if (var4 == Blocks.COBBLESTONE_WALL) {
                var5 = new VariantBlockItem(Blocks.COBBLESTONE_WALL, Blocks.COBBLESTONE_WALL, WallBlock.field_7492).setTranslationKey("cobbleWall");
            } else if (var4 == Blocks.ANVIL) {
                var5 = new AnvilItem(Blocks.ANVIL).setTranslationKey("anvil");
            } else if (var4 == Blocks.DOUBLE_PLANT) {
                var5 = new BushItem(Blocks.DOUBLE_PLANT, Blocks.DOUBLE_PLANT, DoublePlantBlock.field_7451).setTranslationKey("doublePlant");
            } else {
                if (var1.contains(var4)) {
                    continue;
                }

                var5 = new BlockItem(var4);
            }

            REGISTRY.add(Block.getIdByBlock(var4), var3, var5);
        }
    }

    /**
     * Sets the max stack size of the Item
     * @return The current Item
     * 
     * @param count maximum stack size
     */
    public Item setMaxCount(int var1) {
        this.maxCount = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public int method_5463() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    public Texture getTexture(int var1) {
        return this.texture;
    }

    @Environment(EnvType.CLIENT)
    public final Texture method_3378(ItemStack var1) {
        return this.getTexture(var1.getData());
    }

    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        return false;
    }

    public float getMiningSpeedMultiplier(ItemStack var1, Block var2) {
        return 1.0F;
    }

    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        return var1;
    }

    public ItemStack onFinishUse(ItemStack var1, World var2, PlayerEntity var3) {
        return var1;
    }

    /**
     * Returns the max stack size of an Item
     * @return Max stack Size
     */
    public int getMaxCount() {
        return this.maxCount;
    }

    public int getMeta(int var1) {
        return 0;
    }

    /**
     * Returns whether the item is unbreakable
     * @return Whether the item is unbreakable
     */
    public boolean isUnbreakable() {
        return this.damageable;
    }

    /**
     * Sets the current item as unbreakable.
     * @return The current Item
     * 
     * @param unbreakable unbreakable
     */
    protected Item setUnbreakable(boolean var1) {
        this.damageable = var1;
        return this;
    }

    /**
     * Returns the maximum durability of the current Item.
     * @return Max Durability
     */
    public int getMaxDamage() {
        return this.maxDamage;
    }

    /**
     * Sets the maximum durability of the current Item.
     * @return The current Item
     * 
     * @param damage maximum durability
     */
    protected Item setMaxDamage(int var1) {
        this.maxDamage = var1;
        return this;
    }

    /**
     * Returns whether the current item is damageable. Used by tools, armor, bows, etc.
     * @see net.minecraft.item.ToolItem
     * @see net.minecraft.item.BowItem
     * @see net.minecraft.item.ArmorItem
     */
    public boolean isDamageable() {
        return this.maxDamage > 0 && !this.damageable;
    }

    public boolean onEntityHit(ItemStack var1, LivingEntity var2, LivingEntity var3) {
        return false;
    }

    public boolean method_3356(ItemStack var1, World var2, Block var3, int var4, int var5, int var6, LivingEntity var7) {
        return false;
    }

    public boolean isEffectiveOn(Block var1) {
        return false;
    }

    public boolean canUseOnEntity(ItemStack var1, PlayerEntity var2, LivingEntity var3) {
        return false;
    }

    /**
     * Sets the item to look as handheld.
     * @return The current Item
     */
    public Item setHandheld() {
        this.handheld = true;
        return this;
    }

    /**
     * Returns whether the item is supposed to look as handheld.
     */
    @Environment(EnvType.CLIENT)
    public boolean isHandheld() {
        return this.handheld;
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRotate() {
        return false;
    }

    /**
     * Sets the current item's translation key.
     * @return The current Item
     * 
     * @param translationKey translation key
     */
    public Item setTranslationKey(String var1) {
        this.translationKey = var1;
        return this;
    }

    /**
     * Returns the translated name of an ItemStack
     * @return Translated name
     * @see net.minecraft.util.CommonI18n
     * 
     * @param stack the ItemStack
     */
    public String getItemStackTranslatedName(ItemStack var1) {
        String var2 = this.getTranslationKey(var1);
        return var2 == null ? "" : CommonI18n.translate(var2);
    }

    /**
     * Returns the translation key of the current Item
     * @return Translation key
     */
    public String getTranslationKey() {
        return "item." + this.translationKey;
    }

    public String getTranslationKey(ItemStack var1) {
        return "item." + this.translationKey;
    }

    /**
     * Sets the item's recipe remainder
     * @return The current Item
     */
    public Item setRecipeRemainder(Item var1) {
        this.recipeRemainder = var1;
        return this;
    }

    public boolean method_3380(ItemStack var1) {
        return true;
    }

    public boolean shouldSyncNbtToClient() {
        return true;
    }

    /**
     * Returns the current Item's recipe remainder
     * @return recipeRemainder
     */
    public Item getRecipeRemainder() {
        return this.recipeRemainder;
    }

    public boolean isFood() {
        return this.recipeRemainder != null;
    }

    /**
     * Runs every tick when the item is in an inventory.
     * 
     * @param stack the item in an ItemStack form
     * @param world the world where the item is ticking
     * @param entity the entity whose inventory contains the item
     * @param slot the slot in which the item is placed
     * @param selected whether the item is currently selected by the entity
     */
    public void inventoryTick(ItemStack var1, World var2, Entity var3, int var4, boolean var5) {
    }

    @Environment(EnvType.CLIENT)
    public int getDisplayColor(ItemStack var1, int var2) {
        return 16777215;
    }

    /**
     * Runs when the item is crafted
     * 
     * @param stack the item in an ItemStack form
     * @param world the world where the crafting happened
     * @param player the player who crafted the item
     */
    public void onCraft(ItemStack var1, World var2, PlayerEntity var3) {
    }

    public boolean isNetworkSynced() {
        return false;
    }

    /**
     * Returns the UseAction for an item when the item is used.
     * Used by food, potions, bows, etc.
     * @see net.minecraft.item.BowItem
     * @see net.minecraft.item.PotionItem
     * 
     * @param stack the ItemStack that was used
     */
    public UseAction getUseAction(ItemStack var1) {
        return UseAction.NONE;
    }

    public int getMaxUseTime(ItemStack var1) {
        return 0;
    }

    public void onUseStopped(ItemStack var1, World var2, PlayerEntity var3, int var4) {
    }

    /**
     * Sets the status effect string for the current item.
     * Used by glowstone, spider eye, sugar, etc.
     * @return The current Item
     * 
     * @param statusEffectString the status effect string
     */
    protected Item setStatusEffectString(String var1) {
        this.statusEffectString = var1;
        return this;
    }

    /**
     * Returns the status effect string for the current item.
     * @return The status effect string
     */
    public String getStatusEffectString(ItemStack var1) {
        return this.statusEffectString;
    }

    /**
     * Returns whether the current item has a status effect string
     * @return Whether the current item has a status effect string
     */
    public boolean hasStatusEffectString(ItemStack var1) {
        return this.getStatusEffectString(var1) != null;
    }

    @Environment(EnvType.CLIENT)
    public void appendTooltip(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
    }

    public String getDisplayName(ItemStack var1) {
        return ("" + CommonI18n.translate(this.getItemStackTranslatedName(var1) + ".name")).trim();
    }

    /**
     * Returns the rarity of the current Item.
     * Used by golden apples, enchanted items and potions.
     * @see net.minecraft.item.AppleItem
     * @see net.minecraft.item.PotionItem
     * @return The rarity of the ItemStack
     * 
     * @param stack the item in an ItemStack form
     */
    public Rarity getRarity(ItemStack var1) {
        return var1.hasEnchantments() ? Rarity.RARE : Rarity.COMMON;
    }

    /**
     * Returns whether the current item has an enchantment glint.
     * Used by enchanted golden apples and enchanted items.
     * @see net.minecraft.item.AppleItem
     */
    @Environment(EnvType.CLIENT)
    public boolean hasEnchantmentGlint(ItemStack var1) {
        return var1.hasEnchantments();
    }

    /**
     * Returns whether the current item can have enchantments.
     * It does this by verifying that the item's maximum stack size is 1 and the item can break.
     */
    public boolean isEnchantable(ItemStack var1) {
        return this.getMaxCount() == 1 && this.isDamageable();
    }

    /**
     * Returns the HitResult for an item when the player's arm is swung while holding the item.
     * @return HitResult
     * 
     * @param world the world that the item is in
     * @param player the player holding the item
     */
    protected BlockHitResult onHit(World var1, PlayerEntity var2, boolean var3) {
        float var4 = 1.0F;
        float var5 = var2.prevPitch + (var2.pitch - var2.prevPitch) * var4;
        float var6 = var2.prevYaw + (var2.yaw - var2.prevYaw) * var4;
        double var7 = var2.prevX + (var2.x - var2.prevX) * var4;
        double var9 = var2.prevY + (var2.y - var2.prevY) * var4 + 1.62 - var2.heightOffset;
        double var11 = var2.prevZ + (var2.z - var2.prevZ) * var4;
        Vec3d var13 = var1.method_22399().method_22408(var7, var9, var11);
        float var14 = MathHelper.cos(-var6 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var15 = MathHelper.sin(-var6 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var16 = -MathHelper.cos(-var5 * (float) (Math.PI / 180.0));
        float var17 = MathHelper.sin(-var5 * (float) (Math.PI / 180.0));
        float var18 = var15 * var16;
        float var19 = var17;
        float var20 = var14 * var16;
        double var21 = 5.0;
        Vec3d var23 = var13.add(var18 * var21, var19 * var21, var20 * var21);
        return var1.rayTrace(var13, var23, var3, !var3, false);
    }

    /**
     * Returns the enchantability of an Item.
     * Used by tools and armor
     * @see net.minecraft.item.ToolItem
     * @see net.minecraft.item.ArmorItem
     * @return Enchantability
     */
    public int getEnchantability() {
        return 0;
    }

    /**
     * Sets the itemgroup that the current item should be in
     * @return The current Item
     * 
     * @param group the ItemGroup
     */
    public Item setItemGroup(ItemGroup var1) {
        this.group = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean method_3397() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public Texture method_3369(int var1, int var2) {
        return this.getTexture(var1);
    }

    /**
     * Registers an item's sub items
     * 
     * @param item the Item instance
     * @param group the ItemGroup
     * @param list the list of sub items
     */
    @Environment(EnvType.CLIENT)
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
    }

    /**
     * Returns the itemgroup that the item is in
     */
    @Environment(EnvType.CLIENT)
    public ItemGroup getItemGroup() {
        return this.group;
    }

    public boolean hasSubTypes() {
        return true;
    }

    /**
     * Returns whether the item can be repaired via an anvil or crafting table.
     */
    public boolean canRepair(ItemStack var1, ItemStack var2) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public void registerTextures(TextureRegistry var1) {
        this.texture = var1.registerTexture(this.getTextureName());
    }

    /**
     * Returns a map containing entity attributes that are modified by the item
     */
    public Multimap getAttributeModifierMap() {
        return HashMultimap.create();
    }

    /**
     * Sets the texture name that the current item should use
     * @return The current Item
     */
    protected Item setTextureName(String var1) {
        this.textureName = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    protected String getTextureName() {
        return this.textureName == null ? "MISSING_ICON_ITEM_" + REGISTRY.getRawId(this) + "_" + this.translationKey : this.textureName;
    }
}

