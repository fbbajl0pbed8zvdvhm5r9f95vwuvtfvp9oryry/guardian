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
import net.minecraft.block.Log2Block;
import net.minecraft.block.LogBlock;
import net.minecraft.block.PlanksBlock;
import net.minecraft.block.QuartzBlock;
import net.minecraft.block.SandBlock;
import net.minecraft.block.SandstoneBlock;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.StoneBlock;
import net.minecraft.block.StonebrickBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.PotionHelper;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.vehicle.MinecartEntity__Type;
import net.minecraft.locale.I18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.IdRegistry;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class Item {
    public static final IdRegistry REGISTRY = new IdRegistry();
    protected static final UUID ATTACK_DAMAGE_MODIFIER_UUID = UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF");
    private CreativeModeTab creativeModeTab;
    protected static Random random = new Random();
    protected int maxStackSize = 64;
    private int maxDamage;
    protected boolean handheld;
    protected boolean hasCustomData;
    private Item recipeRemainder;
    private String potionIngredient;
    private String key;
    @Environment(EnvType.CLIENT)
    protected Sprite sprite;
    protected String spriteName;

    public static int getId(Item var0) {
        return var0 == null ? 0 : REGISTRY.getId(var0);
    }

    public static Item byId(int var0) {
        return (Item)REGISTRY.get(var0);
    }

    public static Item byBlock(Block var0) {
        return byId(Block.getId(var0));
    }

    public static Item byKey(String var0) {
        Item var1 = (Item)REGISTRY.get(var0);
        if (var1 == null) {
            try {
                return byId(Integer.parseInt(var0));
            } catch (NumberFormatException var3) {
            }
        }

        return var1;
    }

    public static void init() {
        REGISTRY.register(256, "iron_shovel", new ShovelItem(Item__Tier.IRON).setKey("shovelIron").setSpriteName("iron_shovel"));
        REGISTRY.register(257, "iron_pickaxe", new PickaxeItem(Item__Tier.IRON).setKey("pickaxeIron").setSpriteName("iron_pickaxe"));
        REGISTRY.register(258, "iron_axe", new AxeItem(Item__Tier.IRON).setKey("hatchetIron").setSpriteName("iron_axe"));
        REGISTRY.register(259, "flint_and_steel", new FlintAndSteelItem().setKey("flintAndSteel").setSpriteName("flint_and_steel"));
        REGISTRY.register(260, "apple", new FoodItem(4, 0.3F, false).setKey("apple").setSpriteName("apple"));
        REGISTRY.register(261, "bow", new BowItem().setKey("bow").setSpriteName("bow"));
        REGISTRY.register(262, "arrow", new Item().setKey("arrow").setCreativeModeTab(CreativeModeTab.COMBAT).setSpriteName("arrow"));
        REGISTRY.register(263, "coal", new CoalItem().setKey("coal").setSpriteName("coal"));
        REGISTRY.register(264, "diamond", new Item().setKey("diamond").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("diamond"));
        REGISTRY.register(265, "iron_ingot", new Item().setKey("ingotIron").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("iron_ingot"));
        REGISTRY.register(266, "gold_ingot", new Item().setKey("ingotGold").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("gold_ingot"));
        REGISTRY.register(267, "iron_sword", new SwordItem(Item__Tier.IRON).setKey("swordIron").setSpriteName("iron_sword"));
        REGISTRY.register(268, "wooden_sword", new SwordItem(Item__Tier.WOOD).setKey("swordWood").setSpriteName("wood_sword"));
        REGISTRY.register(269, "wooden_shovel", new ShovelItem(Item__Tier.WOOD).setKey("shovelWood").setSpriteName("wood_shovel"));
        REGISTRY.register(270, "wooden_pickaxe", new PickaxeItem(Item__Tier.WOOD).setKey("pickaxeWood").setSpriteName("wood_pickaxe"));
        REGISTRY.register(271, "wooden_axe", new AxeItem(Item__Tier.WOOD).setKey("hatchetWood").setSpriteName("wood_axe"));
        REGISTRY.register(272, "stone_sword", new SwordItem(Item__Tier.STONE).setKey("swordStone").setSpriteName("stone_sword"));
        REGISTRY.register(273, "stone_shovel", new ShovelItem(Item__Tier.STONE).setKey("shovelStone").setSpriteName("stone_shovel"));
        REGISTRY.register(274, "stone_pickaxe", new PickaxeItem(Item__Tier.STONE).setKey("pickaxeStone").setSpriteName("stone_pickaxe"));
        REGISTRY.register(275, "stone_axe", new AxeItem(Item__Tier.STONE).setKey("hatchetStone").setSpriteName("stone_axe"));
        REGISTRY.register(276, "diamond_sword", new SwordItem(Item__Tier.DIAMOND).setKey("swordDiamond").setSpriteName("diamond_sword"));
        REGISTRY.register(277, "diamond_shovel", new ShovelItem(Item__Tier.DIAMOND).setKey("shovelDiamond").setSpriteName("diamond_shovel"));
        REGISTRY.register(278, "diamond_pickaxe", new PickaxeItem(Item__Tier.DIAMOND).setKey("pickaxeDiamond").setSpriteName("diamond_pickaxe"));
        REGISTRY.register(279, "diamond_axe", new AxeItem(Item__Tier.DIAMOND).setKey("hatchetDiamond").setSpriteName("diamond_axe"));
        REGISTRY.register(280, "stick", new Item().setHandheld().setKey("stick").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("stick"));
        REGISTRY.register(281, "bowl", new Item().setKey("bowl").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("bowl"));
        REGISTRY.register(282, "mushroom_stew", new StewItem(6).setKey("mushroomStew").setSpriteName("mushroom_stew"));
        REGISTRY.register(283, "golden_sword", new SwordItem(Item__Tier.GOLD).setKey("swordGold").setSpriteName("gold_sword"));
        REGISTRY.register(284, "golden_shovel", new ShovelItem(Item__Tier.GOLD).setKey("shovelGold").setSpriteName("gold_shovel"));
        REGISTRY.register(285, "golden_pickaxe", new PickaxeItem(Item__Tier.GOLD).setKey("pickaxeGold").setSpriteName("gold_pickaxe"));
        REGISTRY.register(286, "golden_axe", new AxeItem(Item__Tier.GOLD).setKey("hatchetGold").setSpriteName("gold_axe"));
        REGISTRY.register(
            287, "string", new PlaceableItem(Blocks.TRIPWIRE).setKey("string").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("string")
        );
        REGISTRY.register(288, "feather", new Item().setKey("feather").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("feather"));
        REGISTRY.register(
            289,
            "gunpowder",
            new Item().setKey("sulphur").setPotionIngredient(PotionHelper.GUNPOWDER).setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("gunpowder")
        );
        REGISTRY.register(290, "wooden_hoe", new HoeItem(Item__Tier.WOOD).setKey("hoeWood").setSpriteName("wood_hoe"));
        REGISTRY.register(291, "stone_hoe", new HoeItem(Item__Tier.STONE).setKey("hoeStone").setSpriteName("stone_hoe"));
        REGISTRY.register(292, "iron_hoe", new HoeItem(Item__Tier.IRON).setKey("hoeIron").setSpriteName("iron_hoe"));
        REGISTRY.register(293, "diamond_hoe", new HoeItem(Item__Tier.DIAMOND).setKey("hoeDiamond").setSpriteName("diamond_hoe"));
        REGISTRY.register(294, "golden_hoe", new HoeItem(Item__Tier.GOLD).setKey("hoeGold").setSpriteName("gold_hoe"));
        REGISTRY.register(295, "wheat_seeds", new WheatSeedsItem(Blocks.WHEAT, Blocks.FARMLAND).setKey("seeds").setSpriteName("seeds_wheat"));
        REGISTRY.register(296, "wheat", new Item().setKey("wheat").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("wheat"));
        REGISTRY.register(297, "bread", new FoodItem(5, 0.6F, false).setKey("bread").setSpriteName("bread"));
        REGISTRY.register(298, "leather_helmet", new ArmorItem(ArmorItem__Tier.CLOTH, 0, 0).setKey("helmetCloth").setSpriteName("leather_helmet"));
        REGISTRY.register(299, "leather_chestplate", new ArmorItem(ArmorItem__Tier.CLOTH, 0, 1).setKey("chestplateCloth").setSpriteName("leather_chestplate"));
        REGISTRY.register(300, "leather_leggings", new ArmorItem(ArmorItem__Tier.CLOTH, 0, 2).setKey("leggingsCloth").setSpriteName("leather_leggings"));
        REGISTRY.register(301, "leather_boots", new ArmorItem(ArmorItem__Tier.CLOTH, 0, 3).setKey("bootsCloth").setSpriteName("leather_boots"));
        REGISTRY.register(302, "chainmail_helmet", new ArmorItem(ArmorItem__Tier.CHAIN, 1, 0).setKey("helmetChain").setSpriteName("chainmail_helmet"));
        REGISTRY.register(
            303, "chainmail_chestplate", new ArmorItem(ArmorItem__Tier.CHAIN, 1, 1).setKey("chestplateChain").setSpriteName("chainmail_chestplate")
        );
        REGISTRY.register(304, "chainmail_leggings", new ArmorItem(ArmorItem__Tier.CHAIN, 1, 2).setKey("leggingsChain").setSpriteName("chainmail_leggings"));
        REGISTRY.register(305, "chainmail_boots", new ArmorItem(ArmorItem__Tier.CHAIN, 1, 3).setKey("bootsChain").setSpriteName("chainmail_boots"));
        REGISTRY.register(306, "iron_helmet", new ArmorItem(ArmorItem__Tier.IRON, 2, 0).setKey("helmetIron").setSpriteName("iron_helmet"));
        REGISTRY.register(307, "iron_chestplate", new ArmorItem(ArmorItem__Tier.IRON, 2, 1).setKey("chestplateIron").setSpriteName("iron_chestplate"));
        REGISTRY.register(308, "iron_leggings", new ArmorItem(ArmorItem__Tier.IRON, 2, 2).setKey("leggingsIron").setSpriteName("iron_leggings"));
        REGISTRY.register(309, "iron_boots", new ArmorItem(ArmorItem__Tier.IRON, 2, 3).setKey("bootsIron").setSpriteName("iron_boots"));
        REGISTRY.register(310, "diamond_helmet", new ArmorItem(ArmorItem__Tier.DIAMOND, 3, 0).setKey("helmetDiamond").setSpriteName("diamond_helmet"));
        REGISTRY.register(
            311, "diamond_chestplate", new ArmorItem(ArmorItem__Tier.DIAMOND, 3, 1).setKey("chestplateDiamond").setSpriteName("diamond_chestplate")
        );
        REGISTRY.register(312, "diamond_leggings", new ArmorItem(ArmorItem__Tier.DIAMOND, 3, 2).setKey("leggingsDiamond").setSpriteName("diamond_leggings"));
        REGISTRY.register(313, "diamond_boots", new ArmorItem(ArmorItem__Tier.DIAMOND, 3, 3).setKey("bootsDiamond").setSpriteName("diamond_boots"));
        REGISTRY.register(314, "golden_helmet", new ArmorItem(ArmorItem__Tier.GOLD, 4, 0).setKey("helmetGold").setSpriteName("gold_helmet"));
        REGISTRY.register(315, "golden_chestplate", new ArmorItem(ArmorItem__Tier.GOLD, 4, 1).setKey("chestplateGold").setSpriteName("gold_chestplate"));
        REGISTRY.register(316, "golden_leggings", new ArmorItem(ArmorItem__Tier.GOLD, 4, 2).setKey("leggingsGold").setSpriteName("gold_leggings"));
        REGISTRY.register(317, "golden_boots", new ArmorItem(ArmorItem__Tier.GOLD, 4, 3).setKey("bootsGold").setSpriteName("gold_boots"));
        REGISTRY.register(318, "flint", new Item().setKey("flint").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("flint"));
        REGISTRY.register(319, "porkchop", new FoodItem(3, 0.3F, true).setKey("porkchopRaw").setSpriteName("porkchop_raw"));
        REGISTRY.register(320, "cooked_porkchop", new FoodItem(8, 0.8F, true).setKey("porkchopCooked").setSpriteName("porkchop_cooked"));
        REGISTRY.register(321, "painting", new DecorationItem(PaintingEntity.class).setKey("painting").setSpriteName("painting"));
        REGISTRY.register(
            322,
            "golden_apple",
            new GoldenAppleItem(4, 1.2F, false)
                .setAlwaysEdible()
                .setStatusEffect(StatusEffect.REGENERATION.id, 5, 1, 1.0F)
                .setKey("appleGold")
                .setSpriteName("apple_golden")
        );
        REGISTRY.register(323, "sign", new SignItem().setKey("sign").setSpriteName("sign"));
        REGISTRY.register(324, "wooden_door", new DoorItem(Material.WOOD).setKey("doorWood").setSpriteName("door_wood"));
        Item var0 = new BucketItem(Blocks.AIR).setKey("bucket").setMaxStackSize(16).setSpriteName("bucket_empty");
        REGISTRY.register(325, "bucket", var0);
        REGISTRY.register(
            326, "water_bucket", new BucketItem(Blocks.FLOWING_WATER).setKey("bucketWater").setRecipeRemainder(var0).setSpriteName("bucket_water")
        );
        REGISTRY.register(327, "lava_bucket", new BucketItem(Blocks.FLOWING_LAVA).setKey("bucketLava").setRecipeRemainder(var0).setSpriteName("bucket_lava"));
        REGISTRY.register(328, "minecart", new MinecartItem(MinecartEntity__Type.RIDEABLE).setKey("minecart").setSpriteName("minecart_normal"));
        REGISTRY.register(329, "saddle", new SaddleItem().setKey("saddle").setSpriteName("saddle"));
        REGISTRY.register(330, "iron_door", new DoorItem(Material.IRON).setKey("doorIron").setSpriteName("door_iron"));
        REGISTRY.register(331, "redstone", new RedstoneItem().setKey("redstone").setPotionIngredient(PotionHelper.REDSTONE).setSpriteName("redstone_dust"));
        REGISTRY.register(332, "snowball", new SnowballItem().setKey("snowball").setSpriteName("snowball"));
        REGISTRY.register(333, "boat", new BoatItem().setKey("boat").setSpriteName("boat"));
        REGISTRY.register(334, "leather", new Item().setKey("leather").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("leather"));
        REGISTRY.register(335, "milk_bucket", new MilkBucketItem().setKey("milk").setRecipeRemainder(var0).setSpriteName("bucket_milk"));
        REGISTRY.register(336, "brick", new Item().setKey("brick").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("brick"));
        REGISTRY.register(337, "clay_ball", new Item().setKey("clay").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("clay_ball"));
        REGISTRY.register(338, "reeds", new PlaceableItem(Blocks.REEDS).setKey("reeds").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("reeds"));
        REGISTRY.register(339, "paper", new Item().setKey("paper").setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("paper"));
        REGISTRY.register(340, "book", new BookItem().setKey("book").setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("book_normal"));
        REGISTRY.register(341, "slime_ball", new Item().setKey("slimeball").setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("slimeball"));
        REGISTRY.register(342, "chest_minecart", new MinecartItem(MinecartEntity__Type.CHEST).setKey("minecartChest").setSpriteName("minecart_chest"));
        REGISTRY.register(343, "furnace_minecart", new MinecartItem(MinecartEntity__Type.FURNACE).setKey("minecartFurnace").setSpriteName("minecart_furnace"));
        REGISTRY.register(344, "egg", new EggItem().setKey("egg").setSpriteName("egg"));
        REGISTRY.register(345, "compass", new Item().setKey("compass").setCreativeModeTab(CreativeModeTab.TOOLS).setSpriteName("compass"));
        REGISTRY.register(346, "fishing_rod", new FishingRodItem().setKey("fishingRod").setSpriteName("fishing_rod"));
        REGISTRY.register(347, "clock", new Item().setKey("clock").setCreativeModeTab(CreativeModeTab.TOOLS).setSpriteName("clock"));
        REGISTRY.register(
            348,
            "glowstone_dust",
            new Item()
                .setKey("yellowDust")
                .setPotionIngredient(PotionHelper.GLOWSTONE)
                .setCreativeModeTab(CreativeModeTab.MATERIALS)
                .setSpriteName("glowstone_dust")
        );
        REGISTRY.register(349, "fish", new FishItem(false).setKey("fish").setSpriteName("fish_raw").setHasCustomData(true));
        REGISTRY.register(350, "cooked_fished", new FishItem(true).setKey("fish").setSpriteName("fish_cooked").setHasCustomData(true));
        REGISTRY.register(351, "dye", new DyeItem().setKey("dyePowder").setSpriteName("dye_powder"));
        REGISTRY.register(352, "bone", new Item().setKey("bone").setHandheld().setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("bone"));
        REGISTRY.register(
            353,
            "sugar",
            new Item().setKey("sugar").setPotionIngredient(PotionHelper.SUGAR).setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("sugar")
        );
        REGISTRY.register(
            354, "cake", new PlaceableItem(Blocks.CAKE).setMaxStackSize(1).setKey("cake").setCreativeModeTab(CreativeModeTab.FOOD).setSpriteName("cake")
        );
        REGISTRY.register(355, "bed", new BedItem().setMaxStackSize(1).setKey("bed").setSpriteName("bed"));
        REGISTRY.register(
            356, "repeater", new PlaceableItem(Blocks.REPEATER).setKey("diode").setCreativeModeTab(CreativeModeTab.REDSTONE).setSpriteName("repeater")
        );
        REGISTRY.register(357, "cookie", new FoodItem(2, 0.1F, false).setKey("cookie").setSpriteName("cookie"));
        REGISTRY.register(358, "filled_map", new FilledMapItem().setKey("map").setSpriteName("map_filled"));
        REGISTRY.register(359, "shears", new ShearsItem().setKey("shears").setSpriteName("shears"));
        REGISTRY.register(360, "melon", new FoodItem(2, 0.3F, false).setKey("melon").setSpriteName("melon"));
        REGISTRY.register(361, "pumpkin_seeds", new WheatSeedsItem(Blocks.PUMPKIN_STEM, Blocks.FARMLAND).setKey("seeds_pumpkin").setSpriteName("seeds_pumpkin"));
        REGISTRY.register(362, "melon_seeds", new WheatSeedsItem(Blocks.MELON_STEM, Blocks.FARMLAND).setKey("seeds_melon").setSpriteName("seeds_melon"));
        REGISTRY.register(363, "beef", new FoodItem(3, 0.3F, true).setKey("beefRaw").setSpriteName("beef_raw"));
        REGISTRY.register(364, "cooked_beef", new FoodItem(8, 0.8F, true).setKey("beefCooked").setSpriteName("beef_cooked"));
        REGISTRY.register(
            365, "chicken", new FoodItem(2, 0.3F, true).setStatusEffect(StatusEffect.HUNGER.id, 30, 0, 0.3F).setKey("chickenRaw").setSpriteName("chicken_raw")
        );
        REGISTRY.register(366, "cooked_chicken", new FoodItem(6, 0.6F, true).setKey("chickenCooked").setSpriteName("chicken_cooked"));
        REGISTRY.register(
            367,
            "rotten_flesh",
            new FoodItem(4, 0.1F, true).setStatusEffect(StatusEffect.HUNGER.id, 30, 0, 0.8F).setKey("rottenFlesh").setSpriteName("rotten_flesh")
        );
        REGISTRY.register(368, "ender_pearl", new EnderPearlItem().setKey("enderPearl").setSpriteName("ender_pearl"));
        REGISTRY.register(369, "blaze_rod", new Item().setKey("blazeRod").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("blaze_rod"));
        REGISTRY.register(
            370,
            "ghast_tear",
            new Item().setKey("ghastTear").setPotionIngredient(PotionHelper.GHAST_TEAR).setCreativeModeTab(CreativeModeTab.BREWING).setSpriteName("ghast_tear")
        );
        REGISTRY.register(371, "gold_nugget", new Item().setKey("goldNugget").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("gold_nugget"));
        REGISTRY.register(
            372,
            "nether_wart",
            new WheatSeedsItem(Blocks.NETHER_WART, Blocks.SOUL_SAND).setKey("netherStalkSeeds").setPotionIngredient("+4").setSpriteName("nether_wart")
        );
        REGISTRY.register(373, "potion", new PotionItem().setKey("potion").setSpriteName("potion"));
        REGISTRY.register(374, "glass_bottle", new GlassBottleItem().setKey("glassBottle").setSpriteName("potion_bottle_empty"));
        REGISTRY.register(
            375,
            "spider_eye",
            new FoodItem(2, 0.8F, false)
                .setStatusEffect(StatusEffect.POISON.id, 5, 0, 1.0F)
                .setKey("spiderEye")
                .setPotionIngredient(PotionHelper.SPIDER_EYE)
                .setSpriteName("spider_eye")
        );
        REGISTRY.register(
            376,
            "fermented_spider_eye",
            new Item()
                .setKey("fermentedSpiderEye")
                .setPotionIngredient(PotionHelper.FERMENTED_SPIDER_EYE)
                .setCreativeModeTab(CreativeModeTab.BREWING)
                .setSpriteName("spider_eye_fermented")
        );
        REGISTRY.register(
            377,
            "blaze_powder",
            new Item()
                .setKey("blazePowder")
                .setPotionIngredient(PotionHelper.BLAZE_POWDER)
                .setCreativeModeTab(CreativeModeTab.BREWING)
                .setSpriteName("blaze_powder")
        );
        REGISTRY.register(
            378,
            "magma_cream",
            new Item()
                .setKey("magmaCream")
                .setPotionIngredient(PotionHelper.MAGMA_CREAM)
                .setCreativeModeTab(CreativeModeTab.BREWING)
                .setSpriteName("magma_cream")
        );
        REGISTRY.register(
            379,
            "brewing_stand",
            new PlaceableItem(Blocks.BREWING_STAND).setKey("brewingStand").setCreativeModeTab(CreativeModeTab.BREWING).setSpriteName("brewing_stand")
        );
        REGISTRY.register(
            380, "cauldron", new PlaceableItem(Blocks.CAULDRON).setKey("cauldron").setCreativeModeTab(CreativeModeTab.BREWING).setSpriteName("cauldron")
        );
        REGISTRY.register(381, "ender_eye", new EnderEyeItem().setKey("eyeOfEnder").setSpriteName("ender_eye"));
        REGISTRY.register(
            382,
            "speckled_melon",
            new Item()
                .setKey("speckledMelon")
                .setPotionIngredient(PotionHelper.GLISTERING_MELON)
                .setCreativeModeTab(CreativeModeTab.BREWING)
                .setSpriteName("melon_speckled")
        );
        REGISTRY.register(383, "spawn_egg", new SpawnEggItem().setKey("monsterPlacer").setSpriteName("spawn_egg"));
        REGISTRY.register(384, "experience_bottle", new ExperienceBottleItem().setKey("expBottle").setSpriteName("experience_bottle"));
        REGISTRY.register(385, "fire_charge", new FireChargeItem().setKey("fireball").setSpriteName("fireball"));
        REGISTRY.register(
            386, "writable_book", new BookAndQuillItem().setKey("writingBook").setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("book_writable")
        );
        REGISTRY.register(387, "written_book", new WrittenBookItem().setKey("writtenBook").setSpriteName("book_written").setMaxStackSize(16));
        REGISTRY.register(388, "emerald", new Item().setKey("emerald").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("emerald"));
        REGISTRY.register(389, "item_frame", new DecorationItem(ItemFrameEntity.class).setKey("frame").setSpriteName("item_frame"));
        REGISTRY.register(
            390,
            "flower_pot",
            new PlaceableItem(Blocks.FLOWER_POT).setKey("flowerPot").setCreativeModeTab(CreativeModeTab.DECORATIONS).setSpriteName("flower_pot")
        );
        REGISTRY.register(391, "carrot", new CropItem(3, 0.6F, Blocks.CARROTS, Blocks.FARMLAND).setKey("carrots").setSpriteName("carrot"));
        REGISTRY.register(392, "potato", new CropItem(1, 0.3F, Blocks.POTATOES, Blocks.FARMLAND).setKey("potato").setSpriteName("potato"));
        REGISTRY.register(393, "baked_potato", new FoodItem(5, 0.6F, false).setKey("potatoBaked").setSpriteName("potato_baked"));
        REGISTRY.register(
            394,
            "poisonous_potato",
            new FoodItem(2, 0.3F, false).setStatusEffect(StatusEffect.POISON.id, 5, 0, 0.6F).setKey("potatoPoisonous").setSpriteName("potato_poisonous")
        );
        REGISTRY.register(395, "map", new EmptyMapItem().setKey("emptyMap").setSpriteName("map_empty"));
        REGISTRY.register(
            396,
            "golden_carrot",
            new FoodItem(6, 1.2F, false).setKey("carrotGolden").setPotionIngredient(PotionHelper.GOLDEN_CARROT).setSpriteName("carrot_golden")
        );
        REGISTRY.register(397, "skull", new SkullItem().setKey("skull").setSpriteName("skull"));
        REGISTRY.register(398, "carrot_on_a_stick", new CarrotOnAStickItem().setKey("carrotOnAStick").setSpriteName("carrot_on_a_stick"));
        REGISTRY.register(
            399, "nether_star", new NetherStarItem().setKey("netherStar").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("nether_star")
        );
        REGISTRY.register(
            400, "pumpkin_pie", new FoodItem(8, 0.3F, false).setKey("pumpkinPie").setCreativeModeTab(CreativeModeTab.FOOD).setSpriteName("pumpkin_pie")
        );
        REGISTRY.register(401, "fireworks", new FireworksItem().setKey("fireworks").setSpriteName("fireworks"));
        REGISTRY.register(
            402,
            "firework_charge",
            new FireworksChargeItem().setKey("fireworksCharge").setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("fireworks_charge")
        );
        REGISTRY.register(403, "enchanted_book", new EnchantedBookItem().setMaxStackSize(1).setKey("enchantedBook").setSpriteName("book_enchanted"));
        REGISTRY.register(
            404,
            "comparator",
            new PlaceableItem(Blocks.COMPARATOR).setKey("comparator").setCreativeModeTab(CreativeModeTab.REDSTONE).setSpriteName("comparator")
        );
        REGISTRY.register(405, "netherbrick", new Item().setKey("netherbrick").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("netherbrick"));
        REGISTRY.register(406, "quartz", new Item().setKey("netherquartz").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("quartz"));
        REGISTRY.register(407, "tnt_minecart", new MinecartItem(MinecartEntity__Type.TNT).setKey("minecartTnt").setSpriteName("minecart_tnt"));
        REGISTRY.register(408, "hopper_minecart", new MinecartItem(MinecartEntity__Type.HOPPER).setKey("minecartHopper").setSpriteName("minecart_hopper"));
        REGISTRY.register(
            417,
            "iron_horse_armor",
            new Item().setKey("horsearmormetal").setMaxStackSize(1).setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("iron_horse_armor")
        );
        REGISTRY.register(
            418,
            "golden_horse_armor",
            new Item().setKey("horsearmorgold").setMaxStackSize(1).setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("gold_horse_armor")
        );
        REGISTRY.register(
            419,
            "diamond_horse_armor",
            new Item().setKey("horsearmordiamond").setMaxStackSize(1).setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("diamond_horse_armor")
        );
        REGISTRY.register(420, "lead", new LeadItem().setKey("leash").setSpriteName("lead"));
        REGISTRY.register(421, "name_tag", new NameTagItem().setKey("nameTag").setSpriteName("name_tag"));
        REGISTRY.register(
            422,
            "command_block_minecart",
            new MinecartItem(MinecartEntity__Type.COMMAND_BLOCK)
                .setKey("minecartCommandBlock")
                .setSpriteName("minecart_command_block")
                .setCreativeModeTab(null)
        );
        REGISTRY.register(2256, "record_13", new MusicDiscItem("13").setKey("record").setSpriteName("record_13"));
        REGISTRY.register(2257, "record_cat", new MusicDiscItem("cat").setKey("record").setSpriteName("record_cat"));
        REGISTRY.register(2258, "record_blocks", new MusicDiscItem("blocks").setKey("record").setSpriteName("record_blocks"));
        REGISTRY.register(2259, "record_chirp", new MusicDiscItem("chirp").setKey("record").setSpriteName("record_chirp"));
        REGISTRY.register(2260, "record_far", new MusicDiscItem("far").setKey("record").setSpriteName("record_far"));
        REGISTRY.register(2261, "record_mall", new MusicDiscItem("mall").setKey("record").setSpriteName("record_mall"));
        REGISTRY.register(2262, "record_mellohi", new MusicDiscItem("mellohi").setKey("record").setSpriteName("record_mellohi"));
        REGISTRY.register(2263, "record_stal", new MusicDiscItem("stal").setKey("record").setSpriteName("record_stal"));
        REGISTRY.register(2264, "record_strad", new MusicDiscItem("strad").setKey("record").setSpriteName("record_strad"));
        REGISTRY.register(2265, "record_ward", new MusicDiscItem("ward").setKey("record").setSpriteName("record_ward"));
        REGISTRY.register(2266, "record_11", new MusicDiscItem("11").setKey("record").setSpriteName("record_11"));
        REGISTRY.register(2267, "record_wait", new MusicDiscItem("wait").setKey("record").setSpriteName("record_wait"));
        HashSet var1 = Sets.newHashSet(
            Blocks.AIR,
            Blocks.BREWING_STAND,
            Blocks.BED,
            Blocks.NETHER_WART,
            Blocks.CAULDRON,
            Blocks.FLOWER_POT,
            Blocks.WHEAT,
            Blocks.REEDS,
            Blocks.CAKE,
            Blocks.SKULL,
            Blocks.PISTON_HEAD,
            Blocks.MOVING_BLOCK,
            Blocks.LIT_REDSTONE_ORE,
            Blocks.POWERED_REPEATER,
            Blocks.PUMPKIN_STEM,
            Blocks.STANDING_SIGN,
            Blocks.POWERED_COMPARATOR,
            Blocks.TRIPWIRE,
            Blocks.LIT_REDSTONE_LAMP,
            Blocks.MELON_STEM,
            Blocks.UNLIT_REDSTONE_TORCH,
            Blocks.COMPARATOR,
            Blocks.REDSTONE_WIRE,
            Blocks.WALL_SIGN,
            Blocks.REPEATER,
            Blocks.IRON_DOOR,
            Blocks.WOODEN_DOOR
        );

        for (String var3 : Block.REGISTRY.keySet()) {
            Block var4 = (Block)Block.REGISTRY.get(var3);
            BlockItem var5;
            if (var4 == Blocks.WOOL) {
                var5 = new ColoredBlockItem(Blocks.WOOL).setKey("cloth");
            } else if (var4 == Blocks.STAINED_HARDENED_CLAY) {
                var5 = new ColoredBlockItem(Blocks.STAINED_HARDENED_CLAY).setKey("clayHardenedStained");
            } else if (var4 == Blocks.STAINED_GLASS) {
                var5 = new ColoredBlockItem(Blocks.STAINED_GLASS).setKey("stainedGlass");
            } else if (var4 == Blocks.STAINED_GLASS_PANE) {
                var5 = new ColoredBlockItem(Blocks.STAINED_GLASS_PANE).setKey("stainedGlassPane");
            } else if (var4 == Blocks.CARPET) {
                var5 = new ColoredBlockItem(Blocks.CARPET).setKey("woolCarpet");
            } else if (var4 == Blocks.STONE) {
                var5 = new VariantBlockItem(Blocks.STONE, Blocks.STONE, StoneBlock.VARIANTS).setKey("stone");
            } else if (var4 == Blocks.DIRT) {
                var5 = new VariantBlockItem(Blocks.DIRT, Blocks.DIRT, DirtBlock.VARIANTS).setKey("dirt");
            } else if (var4 == Blocks.SAND) {
                var5 = new VariantBlockItem(Blocks.SAND, Blocks.SAND, SandBlock.VARIANTS).setKey("sand");
            } else if (var4 == Blocks.LOG) {
                var5 = new VariantBlockItem(Blocks.LOG, Blocks.LOG, LogBlock.VARIANTS).setKey("log");
            } else if (var4 == Blocks.LOG2) {
                var5 = new VariantBlockItem(Blocks.LOG2, Blocks.LOG2, Log2Block.VARIANTS).setKey("log");
            } else if (var4 == Blocks.PLANKS) {
                var5 = new VariantBlockItem(Blocks.PLANKS, Blocks.PLANKS, PlanksBlock.VARIANTS).setKey("wood");
            } else if (var4 == Blocks.MONSTER_EGG) {
                var5 = new VariantBlockItem(Blocks.MONSTER_EGG, Blocks.MONSTER_EGG, InfestedBlock.VARIANTS).setKey("monsterStoneEgg");
            } else if (var4 == Blocks.STONE_BRICKS) {
                var5 = new VariantBlockItem(Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, StonebrickBlock.VARIANTS).setKey("stonebricksmooth");
            } else if (var4 == Blocks.SANDSTONE) {
                var5 = new VariantBlockItem(Blocks.SANDSTONE, Blocks.SANDSTONE, SandstoneBlock.VARIANTS).setKey("sandStone");
            } else if (var4 == Blocks.QUARTZ_BLOCK) {
                var5 = new VariantBlockItem(Blocks.QUARTZ_BLOCK, Blocks.QUARTZ_BLOCK, QuartzBlock.VARIANTS).setKey("quartzBlock");
            } else if (var4 == Blocks.STONE_SLAB) {
                var5 = new SlabItem(Blocks.STONE_SLAB, Blocks.STONE_SLAB, Blocks.DOUBLE_STONE_SLAB, false).setKey("stoneSlab");
            } else if (var4 == Blocks.DOUBLE_STONE_SLAB) {
                var5 = new SlabItem(Blocks.DOUBLE_STONE_SLAB, Blocks.STONE_SLAB, Blocks.DOUBLE_STONE_SLAB, true).setKey("stoneSlab");
            } else if (var4 == Blocks.WOODEN_SLAB) {
                var5 = new SlabItem(Blocks.WOODEN_SLAB, Blocks.WOODEN_SLAB, Blocks.DOUBLE_WOODEN_SLAB, false).setKey("woodSlab");
            } else if (var4 == Blocks.DOUBLE_WOODEN_SLAB) {
                var5 = new SlabItem(Blocks.DOUBLE_WOODEN_SLAB, Blocks.WOODEN_SLAB, Blocks.DOUBLE_WOODEN_SLAB, true).setKey("woodSlab");
            } else if (var4 == Blocks.SAPLING) {
                var5 = new VariantBlockItem(Blocks.SAPLING, Blocks.SAPLING, SaplingBlock.VARIANTS).setKey("sapling");
            } else if (var4 == Blocks.LEAVES) {
                var5 = new LeavesItem(Blocks.LEAVES).setKey("leaves");
            } else if (var4 == Blocks.LEAVES2) {
                var5 = new LeavesItem(Blocks.LEAVES2).setKey("leaves");
            } else if (var4 == Blocks.VINE) {
                var5 = new PlantBlockItem(Blocks.VINE, false);
            } else if (var4 == Blocks.TALLGRASS) {
                var5 = new PlantBlockItem(Blocks.TALLGRASS, true).setNames(new String[]{"shrub", "grass", "fern"});
            } else if (var4 == Blocks.YELLOW_FLOWER) {
                var5 = new VariantBlockItem(Blocks.YELLOW_FLOWER, Blocks.YELLOW_FLOWER, FlowerBlock.YELLOW_TYPES).setKey("flower");
            } else if (var4 == Blocks.RED_FLOWER) {
                var5 = new VariantBlockItem(Blocks.RED_FLOWER, Blocks.RED_FLOWER, FlowerBlock.RED_TYPES).setKey("rose");
            } else if (var4 == Blocks.SNOW_LAYER) {
                var5 = new SnowLayerItem(Blocks.SNOW_LAYER, Blocks.SNOW_LAYER);
            } else if (var4 == Blocks.LILY_PAD) {
                var5 = new LilyPadItem(Blocks.LILY_PAD);
            } else if (var4 == Blocks.PISTON) {
                var5 = new PistonBlockItem(Blocks.PISTON);
            } else if (var4 == Blocks.STICKY_PISTON) {
                var5 = new PistonBlockItem(Blocks.STICKY_PISTON);
            } else if (var4 == Blocks.COBBLESTONE_WALL) {
                var5 = new VariantBlockItem(Blocks.COBBLESTONE_WALL, Blocks.COBBLESTONE_WALL, WallBlock.VARIANTS).setKey("cobbleWall");
            } else if (var4 == Blocks.ANVIL) {
                var5 = new AnvilItem(Blocks.ANVIL).setKey("anvil");
            } else if (var4 == Blocks.DOUBLE_PLANT) {
                var5 = new BushItem(Blocks.DOUBLE_PLANT, Blocks.DOUBLE_PLANT, DoublePlantBlock.TEXTURES).setKey("doublePlant");
            } else {
                if (var1.contains(var4)) {
                    continue;
                }

                var5 = new BlockItem(var4);
            }

            REGISTRY.register(Block.getId(var4), var3, var5);
        }
    }

    public Item setMaxStackSize(int var1) {
        this.maxStackSize = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public int getAtlasType() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    public Sprite getSprite(int var1) {
        return this.sprite;
    }

    @Environment(EnvType.CLIENT)
    public final Sprite getSprite(ItemStack var1) {
        return this.getSprite(var1.getMetadata());
    }

    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        return false;
    }

    public float getMiningSpeed(ItemStack var1, Block var2) {
        return 1.0F;
    }

    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        return var1;
    }

    public ItemStack finishUsing(ItemStack var1, World var2, PlayerEntity var3) {
        return var1;
    }

    public int getMaxStackSize() {
        return this.maxStackSize;
    }

    public int getBlockMetadata(int var1) {
        return 0;
    }

    public boolean hasCustomData() {
        return this.hasCustomData;
    }

    protected Item setHasCustomData(boolean var1) {
        this.hasCustomData = var1;
        return this;
    }

    public int getMaxDamage() {
        return this.maxDamage;
    }

    protected Item setMaxDamage(int var1) {
        this.maxDamage = var1;
        return this;
    }

    public boolean isDamageable() {
        return this.maxDamage > 0 && !this.hasCustomData;
    }

    public boolean attack(ItemStack var1, LivingEntity var2, LivingEntity var3) {
        return false;
    }

    public boolean mineBlock(ItemStack var1, World var2, Block var3, BlockPos var4, LivingEntity var5) {
        return false;
    }

    public boolean canMineBlock(Block var1) {
        return false;
    }

    public boolean interact(ItemStack var1, PlayerEntity var2, LivingEntity var3) {
        return false;
    }

    public Item setHandheld() {
        this.handheld = true;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean isHandheld() {
        return this.handheld;
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRotate() {
        return false;
    }

    public Item setKey(String var1) {
        this.key = var1;
        return this;
    }

    public String getDescription(ItemStack var1) {
        String var2 = this.getTranslationKey(var1);
        return var2 == null ? "" : I18n.translate(var2);
    }

    public String getTranslationKey() {
        return "item." + this.key;
    }

    public String getTranslationKey(ItemStack var1) {
        return "item." + this.key;
    }

    public Item setRecipeRemainder(Item var1) {
        this.recipeRemainder = var1;
        return this;
    }

    public boolean insertable(ItemStack var1) {
        return true;
    }

    public boolean shouldSyncNbt() {
        return true;
    }

    public Item getRecipeRemainder() {
        return this.recipeRemainder;
    }

    public boolean hasRecipeRemainder() {
        return this.recipeRemainder != null;
    }

    public void tick(ItemStack var1, World var2, Entity var3, int var4, boolean var5) {
    }

    @Environment(EnvType.CLIENT)
    public int getDisplayColor(ItemStack var1, int var2) {
        return 16777215;
    }

    public void onResult(ItemStack var1, World var2, PlayerEntity var3) {
    }

    public boolean isNetworkSynced() {
        return false;
    }

    public UseAction getUseAction(ItemStack var1) {
        return UseAction.NONE;
    }

    public int getUseDuration(ItemStack var1) {
        return 0;
    }

    public void stopUsing(ItemStack var1, World var2, PlayerEntity var3, int var4) {
    }

    protected Item setPotionIngredient(String var1) {
        this.potionIngredient = var1;
        return this;
    }

    public String asPotionIngredient(ItemStack var1) {
        return this.potionIngredient;
    }

    public boolean isPotionIngredient(ItemStack var1) {
        return this.asPotionIngredient(var1) != null;
    }

    @Environment(EnvType.CLIENT)
    public void addHoverText(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
    }

    public String getName(ItemStack var1) {
        return ("" + I18n.translate(this.getDescription(var1) + ".name")).trim();
    }

    public Rarity getRarity(ItemStack var1) {
        return var1.hasEnchantments() ? Rarity.RARE : Rarity.COMMON;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasEnchantmentGlint(ItemStack var1) {
        return var1.hasEnchantments();
    }

    public boolean isEnchantable(ItemStack var1) {
        return this.getMaxStackSize() == 1 && this.isDamageable();
    }

    protected HitResult getUseTarget(World var1, PlayerEntity var2, boolean var3) {
        float var4 = 1.0F;
        float var5 = var2.lastPitch + (var2.pitch - var2.lastPitch) * var4;
        float var6 = var2.lastYaw + (var2.yaw - var2.lastYaw) * var4;
        double var7 = var2.lastX + (var2.x - var2.lastX) * var4;
        double var9 = var2.lastY + (var2.y - var2.lastY) * var4 + 1.62 - var2.eyeHeight;
        double var11 = var2.lastZ + (var2.z - var2.lastZ) * var4;
        Vec3d var13 = new Vec3d(var7, var9, var11);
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

    public int getEnchantability() {
        return 0;
    }

    public Item setCreativeModeTab(CreativeModeTab var1) {
        this.creativeModeTab = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean isLayered() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public Sprite getSprite(int var1, int var2) {
        return this.getSprite(var1);
    }

    @Environment(EnvType.CLIENT)
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
    }

    @Environment(EnvType.CLIENT)
    public CreativeModeTab getCreativeModeTab() {
        return this.creativeModeTab;
    }

    public boolean canUseOnBlockInAdventureMode() {
        return false;
    }

    public boolean isRepairable(ItemStack var1, ItemStack var2) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName());
    }

    public Multimap getDefaultAttributeModifiers() {
        return HashMultimap.create();
    }

    protected Item setSpriteName(String var1) {
        this.spriteName = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    protected String getSpriteName() {
        return this.spriteName == null ? "MISSING_ICON_ITEM_" + REGISTRY.getId(this) + "_" + this.key : this.spriteName;
    }
}

