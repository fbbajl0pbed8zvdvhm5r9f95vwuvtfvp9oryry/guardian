package net.minecraft.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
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
import net.minecraft.block.LogBlock;
import net.minecraft.block.PlanksBlock;
import net.minecraft.block.QuartzBlock;
import net.minecraft.block.SandstoneBlock;
import net.minecraft.block.SaplingBlock;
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
import net.minecraft.locale.I18n;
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

    public static void init() {
        REGISTRY.register(256, "minecraft:iron_shovel", new ShovelItem(Item__Tier.IRON).setKey("shovelIron").setSpriteName("iron_shovel"));
        REGISTRY.register(257, "minecraft:iron_pickaxe", new PickaxeItem(Item__Tier.IRON).setKey("pickaxeIron").setSpriteName("iron_pickaxe"));
        REGISTRY.register(258, "minecraft:iron_axe", new AxeItem(Item__Tier.IRON).setKey("hatchetIron").setSpriteName("iron_axe"));
        REGISTRY.register(259, "minecraft:flint_and_steel", new FlintAndSteelItem().setKey("flintAndSteel").setSpriteName("flint_and_steel"));
        REGISTRY.register(260, "minecraft:apple", new FoodItem(4, 0.3F, false).setKey("apple").setSpriteName("apple"));
        REGISTRY.register(261, "minecraft:bow", new BowItem().setKey("bow").setSpriteName("bow"));
        REGISTRY.register(262, "minecraft:arrow", new Item().setKey("arrow").setCreativeModeTab(CreativeModeTab.COMBAT).setSpriteName("arrow"));
        REGISTRY.register(263, "minecraft:coal", new CoalItem().setKey("coal").setSpriteName("coal"));
        REGISTRY.register(264, "minecraft:diamond", new Item().setKey("diamond").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("diamond"));
        REGISTRY.register(265, "minecraft:iron_ingot", new Item().setKey("ingotIron").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("iron_ingot"));
        REGISTRY.register(266, "minecraft:gold_ingot", new Item().setKey("ingotGold").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("gold_ingot"));
        REGISTRY.register(267, "minecraft:iron_sword", new SwordItem(Item__Tier.IRON).setKey("swordIron").setSpriteName("iron_sword"));
        REGISTRY.register(268, "minecraft:wood_sword", new SwordItem(Item__Tier.WOOD).setKey("swordWood").setSpriteName("wood_sword"));
        REGISTRY.register(269, "minecraft:wood_shovel", new ShovelItem(Item__Tier.WOOD).setKey("shovelWood").setSpriteName("wood_shovel"));
        REGISTRY.register(270, "minecraft:wood_pickaxe", new PickaxeItem(Item__Tier.WOOD).setKey("pickaxeWood").setSpriteName("wood_pickaxe"));
        REGISTRY.register(271, "minecraft:wood_axe", new AxeItem(Item__Tier.WOOD).setKey("hatchetWood").setSpriteName("wood_axe"));
        REGISTRY.register(272, "minecraft:stone_sword", new SwordItem(Item__Tier.STONE).setKey("swordStone").setSpriteName("stone_sword"));
        REGISTRY.register(273, "minecraft:stone_shovel", new ShovelItem(Item__Tier.STONE).setKey("shovelStone").setSpriteName("stone_shovel"));
        REGISTRY.register(274, "minecraft:stone_pickaxe", new PickaxeItem(Item__Tier.STONE).setKey("pickaxeStone").setSpriteName("stone_pickaxe"));
        REGISTRY.register(275, "minecraft:stone_axe", new AxeItem(Item__Tier.STONE).setKey("hatchetStone").setSpriteName("stone_axe"));
        REGISTRY.register(276, "minecraft:diamond_sword", new SwordItem(Item__Tier.DIAMOND).setKey("swordDiamond").setSpriteName("diamond_sword"));
        REGISTRY.register(277, "minecraft:diamond_shovel", new ShovelItem(Item__Tier.DIAMOND).setKey("shovelDiamond").setSpriteName("diamond_shovel"));
        REGISTRY.register(278, "minecraft:diamond_pickaxe", new PickaxeItem(Item__Tier.DIAMOND).setKey("pickaxeDiamond").setSpriteName("diamond_pickaxe"));
        REGISTRY.register(279, "minecraft:diamond_axe", new AxeItem(Item__Tier.DIAMOND).setKey("hatchetDiamond").setSpriteName("diamond_axe"));
        REGISTRY.register(280, "minecraft:stick", new Item().setHandheld().setKey("stick").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("stick"));
        REGISTRY.register(281, "minecraft:bowl", new Item().setKey("bowl").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("bowl"));
        REGISTRY.register(282, "minecraft:mushroom_stew", new StewItem(6).setKey("mushroomStew").setSpriteName("mushroom_stew"));
        REGISTRY.register(283, "minecraft:gold_sword", new SwordItem(Item__Tier.GOLD).setKey("swordGold").setSpriteName("gold_sword"));
        REGISTRY.register(284, "minecraft:gold_shovel", new ShovelItem(Item__Tier.GOLD).setKey("shovelGold").setSpriteName("gold_shovel"));
        REGISTRY.register(285, "minecraft:gold_pickaxe", new PickaxeItem(Item__Tier.GOLD).setKey("pickaxeGold").setSpriteName("gold_pickaxe"));
        REGISTRY.register(286, "minecraft:gold_axe", new AxeItem(Item__Tier.GOLD).setKey("hatchetGold").setSpriteName("gold_axe"));
        REGISTRY.register(
            287, "minecraft:string", new PlaceableItem(Blocks.TRIPWIRE).setKey("string").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("string")
        );
        REGISTRY.register(288, "minecraft:feather", new Item().setKey("feather").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("feather"));
        REGISTRY.register(
            289,
            "minecraft:gunpowder",
            new Item().setKey("sulphur").setPotionIngredient(PotionHelper.GUNPOWDER).setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("gunpowder")
        );
        REGISTRY.register(290, "minecraft:wood_hoe", new HoeItem(Item__Tier.WOOD).setKey("hoeWood").setSpriteName("wood_hoe"));
        REGISTRY.register(291, "minecraft:stone_hoe", new HoeItem(Item__Tier.STONE).setKey("hoeStone").setSpriteName("stone_hoe"));
        REGISTRY.register(292, "minecraft:iron_hoe", new HoeItem(Item__Tier.IRON).setKey("hoeIron").setSpriteName("iron_hoe"));
        REGISTRY.register(293, "minecraft:diamond_hoe", new HoeItem(Item__Tier.DIAMOND).setKey("hoeDiamond").setSpriteName("diamond_hoe"));
        REGISTRY.register(294, "minecraft:gold_hoe", new HoeItem(Item__Tier.GOLD).setKey("hoeGold").setSpriteName("gold_hoe"));
        REGISTRY.register(295, "minecraft:seeds_wheat", new WheatSeedsItem(Blocks.WHEAT, Blocks.FARMLAND).setKey("seeds").setSpriteName("seeds_wheat"));
        REGISTRY.register(296, "minecraft:wheat", new Item().setKey("wheat").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("wheat"));
        REGISTRY.register(297, "minecraft:bread", new FoodItem(5, 0.6F, false).setKey("bread").setSpriteName("bread"));
        REGISTRY.register(298, "minecraft:leather_helmet", new ArmorItem(ArmorItem__Tier.CLOTH, 0, 0).setKey("helmetCloth").setSpriteName("leather_helmet"));
        REGISTRY.register(
            299, "minecraft:leather_chestplate", new ArmorItem(ArmorItem__Tier.CLOTH, 0, 1).setKey("chestplateCloth").setSpriteName("leather_chestplate")
        );
        REGISTRY.register(
            300, "minecraft:leather_leggings", new ArmorItem(ArmorItem__Tier.CLOTH, 0, 2).setKey("leggingsCloth").setSpriteName("leather_leggings")
        );
        REGISTRY.register(301, "minecraft:leather_boots", new ArmorItem(ArmorItem__Tier.CLOTH, 0, 3).setKey("bootsCloth").setSpriteName("leather_boots"));
        REGISTRY.register(302, "minecraft:chainmail_helmet", new ArmorItem(ArmorItem__Tier.CHAIN, 1, 0).setKey("helmetChain").setSpriteName("chainmail_helmet"));
        REGISTRY.register(
            303, "minecraft:chainmail_chestplate", new ArmorItem(ArmorItem__Tier.CHAIN, 1, 1).setKey("chestplateChain").setSpriteName("chainmail_chestplate")
        );
        REGISTRY.register(
            304, "minecraft:chainmail_leggings", new ArmorItem(ArmorItem__Tier.CHAIN, 1, 2).setKey("leggingsChain").setSpriteName("chainmail_leggings")
        );
        REGISTRY.register(305, "minecraft:chainmail_boots", new ArmorItem(ArmorItem__Tier.CHAIN, 1, 3).setKey("bootsChain").setSpriteName("chainmail_boots"));
        REGISTRY.register(306, "minecraft:iron_helmet", new ArmorItem(ArmorItem__Tier.IRON, 2, 0).setKey("helmetIron").setSpriteName("iron_helmet"));
        REGISTRY.register(307, "minecraft:iron_chestplate", new ArmorItem(ArmorItem__Tier.IRON, 2, 1).setKey("chestplateIron").setSpriteName("iron_chestplate"));
        REGISTRY.register(308, "minecraft:iron_leggings", new ArmorItem(ArmorItem__Tier.IRON, 2, 2).setKey("leggingsIron").setSpriteName("iron_leggings"));
        REGISTRY.register(309, "minecraft:iron_boots", new ArmorItem(ArmorItem__Tier.IRON, 2, 3).setKey("bootsIron").setSpriteName("iron_boots"));
        REGISTRY.register(310, "minecraft:diamond_helmet", new ArmorItem(ArmorItem__Tier.DIAMOND, 3, 0).setKey("helmetDiamond").setSpriteName("diamond_helmet"));
        REGISTRY.register(
            311, "minecraft:diamond_chestplate", new ArmorItem(ArmorItem__Tier.DIAMOND, 3, 1).setKey("chestplateDiamond").setSpriteName("diamond_chestplate")
        );
        REGISTRY.register(
            312, "minecraft:diamond_leggings", new ArmorItem(ArmorItem__Tier.DIAMOND, 3, 2).setKey("leggingsDiamond").setSpriteName("diamond_leggings")
        );
        REGISTRY.register(313, "minecraft:diamond_boots", new ArmorItem(ArmorItem__Tier.DIAMOND, 3, 3).setKey("bootsDiamond").setSpriteName("diamond_boots"));
        REGISTRY.register(314, "minecraft:gold_helmet", new ArmorItem(ArmorItem__Tier.GOLD, 4, 0).setKey("helmetGold").setSpriteName("gold_helmet"));
        REGISTRY.register(315, "minecraft:gold_chestplate", new ArmorItem(ArmorItem__Tier.GOLD, 4, 1).setKey("chestplateGold").setSpriteName("gold_chestplate"));
        REGISTRY.register(316, "minecraft:gold_leggings", new ArmorItem(ArmorItem__Tier.GOLD, 4, 2).setKey("leggingsGold").setSpriteName("gold_leggings"));
        REGISTRY.register(317, "minecraft:gold_boots", new ArmorItem(ArmorItem__Tier.GOLD, 4, 3).setKey("bootsGold").setSpriteName("gold_boots"));
        REGISTRY.register(318, "minecraft:flint", new Item().setKey("flint").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("flint"));
        REGISTRY.register(319, "minecraft:porkchop_raw", new FoodItem(3, 0.3F, true).setKey("porkchopRaw").setSpriteName("porkchop_raw"));
        REGISTRY.register(320, "minecraft:porkchop_cooked", new FoodItem(8, 0.8F, true).setKey("porkchopCooked").setSpriteName("porkchop_cooked"));
        REGISTRY.register(321, "minecraft:painting", new DecorationItem(PaintingEntity.class).setKey("painting").setSpriteName("painting"));
        REGISTRY.register(
            322,
            "minecraft:apple_golden",
            new GoldenAppleItem(4, 1.2F, false)
                .setAlwaysEdible()
                .setStatusEffect(StatusEffect.REGENERATION.id, 5, 1, 1.0F)
                .setKey("appleGold")
                .setSpriteName("apple_golden")
        );
        REGISTRY.register(323, "minecraft:sign", new SignItem().setKey("sign").setSpriteName("sign"));
        REGISTRY.register(324, "minecraft:door_wood", new DoorItem(Material.WOOD).setKey("doorWood").setSpriteName("door_wood"));
        Item var0 = new BucketItem(Block.byId(0)).setKey("bucket").setMaxStackSize(16).setSpriteName("bucket_empty");
        REGISTRY.register(325, "minecraft:bucket_empty", var0);
        REGISTRY.register(
            326, "minecraft:bucket_water", new BucketItem(Blocks.FLOWING_WATER).setKey("bucketWater").setRecipeRemainder(var0).setSpriteName("bucket_water")
        );
        REGISTRY.register(
            327, "minecraft:bucket_lava", new BucketItem(Blocks.FLOWING_LAVA).setKey("bucketLava").setRecipeRemainder(var0).setSpriteName("bucket_lava")
        );
        REGISTRY.register(328, "minecraft:minecart_normal", new MinecartItem(0).setKey("minecart").setSpriteName("minecart_normal"));
        REGISTRY.register(329, "minecraft:saddle", new SaddleItem().setKey("saddle").setSpriteName("saddle"));
        REGISTRY.register(330, "minecraft:door_iron", new DoorItem(Material.IRON).setKey("doorIron").setSpriteName("door_iron"));
        REGISTRY.register(
            331, "minecraft:redstone_dust", new RedstoneItem().setKey("redstone").setPotionIngredient(PotionHelper.REDSTONE).setSpriteName("redstone_dust")
        );
        REGISTRY.register(332, "minecraft:snowball", new SnowballItem().setKey("snowball").setSpriteName("snowball"));
        REGISTRY.register(333, "minecraft:boat", new BoatItem().setKey("boat").setSpriteName("boat"));
        REGISTRY.register(334, "minecraft:leather", new Item().setKey("leather").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("leather"));
        REGISTRY.register(335, "minecraft:bucket_milk", new MilkBucketItem().setKey("milk").setRecipeRemainder(var0).setSpriteName("bucket_milk"));
        REGISTRY.register(336, "minecraft:brick", new Item().setKey("brick").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("brick"));
        REGISTRY.register(337, "minecraft:clay_ball", new Item().setKey("clay").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("clay_ball"));
        REGISTRY.register(
            338, "minecraft:reeds", new PlaceableItem(Blocks.REEDS).setKey("reeds").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("reeds")
        );
        REGISTRY.register(339, "minecraft:paper", new Item().setKey("paper").setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("paper"));
        REGISTRY.register(340, "minecraft:book_normal", new BookItem().setKey("book").setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("book_normal"));
        REGISTRY.register(341, "minecraft:slimeball", new Item().setKey("slimeball").setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("slimeball"));
        REGISTRY.register(342, "minecraft:minecart_chest", new MinecartItem(1).setKey("minecartChest").setSpriteName("minecart_chest"));
        REGISTRY.register(343, "minecraft:minecart_furnace", new MinecartItem(2).setKey("minecartFurnace").setSpriteName("minecart_furnace"));
        REGISTRY.register(344, "minecraft:egg", new EggItem().setKey("egg").setSpriteName("egg"));
        REGISTRY.register(345, "minecraft:compass", new Item().setKey("compass").setCreativeModeTab(CreativeModeTab.TOOLS).setSpriteName("compass"));
        REGISTRY.register(346, "minecraft:fishing_rod", new FishingRodItem().setKey("fishingRod").setSpriteName("fishing_rod"));
        REGISTRY.register(347, "minecraft:clock", new Item().setKey("clock").setCreativeModeTab(CreativeModeTab.TOOLS).setSpriteName("clock"));
        REGISTRY.register(
            348,
            "minecraft:glowstone_dust",
            new Item()
                .setKey("yellowDust")
                .setPotionIngredient(PotionHelper.GLOWSTONE)
                .setCreativeModeTab(CreativeModeTab.MATERIALS)
                .setSpriteName("glowstone_dust")
        );
        REGISTRY.register(349, "minecraft:fish_raw", new FishItem(false).setKey("fish").setSpriteName("fish_raw").setHasCustomData(true));
        REGISTRY.register(350, "minecraft:fish_cooked", new FishItem(true).setKey("fish").setSpriteName("fish_cooked").setHasCustomData(true));
        REGISTRY.register(351, "minecraft:dye_powder", new DyeItem().setKey("dyePowder").setSpriteName("dye_powder"));
        REGISTRY.register(352, "minecraft:bone", new Item().setKey("bone").setHandheld().setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("bone"));
        REGISTRY.register(
            353,
            "minecraft:sugar",
            new Item().setKey("sugar").setPotionIngredient(PotionHelper.SUGAR).setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("sugar")
        );
        REGISTRY.register(
            354,
            "minecraft:cake",
            new PlaceableItem(Blocks.CAKE).setMaxStackSize(1).setKey("cake").setCreativeModeTab(CreativeModeTab.FOOD).setSpriteName("cake")
        );
        REGISTRY.register(355, "minecraft:bed", new BedItem().setMaxStackSize(1).setKey("bed").setSpriteName("bed"));
        REGISTRY.register(
            356,
            "minecraft:repeater",
            new PlaceableItem(Blocks.REPEATER).setKey("diode").setCreativeModeTab(CreativeModeTab.REDSTONE).setSpriteName("repeater")
        );
        REGISTRY.register(357, "minecraft:cookie", new FoodItem(2, 0.1F, false).setKey("cookie").setSpriteName("cookie"));
        REGISTRY.register(358, "minecraft:map_filled", new FilledMapItem().setKey("map").setSpriteName("map_filled"));
        REGISTRY.register(359, "minecraft:shears", new ShearsItem().setKey("shears").setSpriteName("shears"));
        REGISTRY.register(360, "minecraft:melon", new FoodItem(2, 0.3F, false).setKey("melon").setSpriteName("melon"));
        REGISTRY.register(
            361, "minecraft:seeds_pumpkin", new WheatSeedsItem(Blocks.PUMPKIN_STEM, Blocks.FARMLAND).setKey("seeds_pumpkin").setSpriteName("seeds_pumpkin")
        );
        REGISTRY.register(
            362, "minecraft:seeds_melon", new WheatSeedsItem(Blocks.MELON_STEM, Blocks.FARMLAND).setKey("seeds_melon").setSpriteName("seeds_melon")
        );
        REGISTRY.register(363, "minecraft:beef_raw", new FoodItem(3, 0.3F, true).setKey("beefRaw").setSpriteName("beef_raw"));
        REGISTRY.register(364, "minecraft:beef_cooked", new FoodItem(8, 0.8F, true).setKey("beefCooked").setSpriteName("beef_cooked"));
        REGISTRY.register(
            365,
            "minecraft:chicken_raw",
            new FoodItem(2, 0.3F, true).setStatusEffect(StatusEffect.HUNGER.id, 30, 0, 0.3F).setKey("chickenRaw").setSpriteName("chicken_raw")
        );
        REGISTRY.register(366, "minecraft:chicken_cooked", new FoodItem(6, 0.6F, true).setKey("chickenCooked").setSpriteName("chicken_cooked"));
        REGISTRY.register(
            367,
            "minecraft:rotten_flesh",
            new FoodItem(4, 0.1F, true).setStatusEffect(StatusEffect.HUNGER.id, 30, 0, 0.8F).setKey("rottenFlesh").setSpriteName("rotten_flesh")
        );
        REGISTRY.register(368, "minecraft:ender_pearl", new EnderPearlItem().setKey("enderPearl").setSpriteName("ender_pearl"));
        REGISTRY.register(369, "minecraft:blaze_rod", new Item().setKey("blazeRod").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("blaze_rod"));
        REGISTRY.register(
            370,
            "minecraft:ghast_tear",
            new Item().setKey("ghastTear").setPotionIngredient(PotionHelper.GHAST_TEAR).setCreativeModeTab(CreativeModeTab.BREWING).setSpriteName("ghast_tear")
        );
        REGISTRY.register(
            371, "minecraft:gold_nugget", new Item().setKey("goldNugget").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("gold_nugget")
        );
        REGISTRY.register(
            372,
            "minecraft:nether_wart",
            new WheatSeedsItem(Blocks.NETHER_WART, Blocks.SOUL_SAND).setKey("netherStalkSeeds").setPotionIngredient("+4").setSpriteName("nether_wart")
        );
        REGISTRY.register(373, "minecraft:potion", new PotionItem().setKey("potion").setSpriteName("potion"));
        REGISTRY.register(374, "minecraft:potion_bottle_empty", new GlassBottleItem().setKey("glassBottle").setSpriteName("potion_bottle_empty"));
        REGISTRY.register(
            375,
            "minecraft:spider_eye",
            new FoodItem(2, 0.8F, false)
                .setStatusEffect(StatusEffect.POISON.id, 5, 0, 1.0F)
                .setKey("spiderEye")
                .setPotionIngredient(PotionHelper.SPIDER_EYE)
                .setSpriteName("spider_eye")
        );
        REGISTRY.register(
            376,
            "minecraft:spider_eye_fermented",
            new Item()
                .setKey("fermentedSpiderEye")
                .setPotionIngredient(PotionHelper.FERMENTED_SPIDER_EYE)
                .setCreativeModeTab(CreativeModeTab.BREWING)
                .setSpriteName("spider_eye_fermented")
        );
        REGISTRY.register(
            377,
            "minecraft:blaze_powder",
            new Item()
                .setKey("blazePowder")
                .setPotionIngredient(PotionHelper.BLAZE_POWDER)
                .setCreativeModeTab(CreativeModeTab.BREWING)
                .setSpriteName("blaze_powder")
        );
        REGISTRY.register(
            378,
            "minecraft:magma_cream",
            new Item()
                .setKey("magmaCream")
                .setPotionIngredient(PotionHelper.MAGMA_CREAM)
                .setCreativeModeTab(CreativeModeTab.BREWING)
                .setSpriteName("magma_cream")
        );
        REGISTRY.register(
            379,
            "minecraft:brewing_stand",
            new PlaceableItem(Blocks.BREWING_STAND).setKey("brewingStand").setCreativeModeTab(CreativeModeTab.BREWING).setSpriteName("brewing_stand")
        );
        REGISTRY.register(
            380,
            "minecraft:cauldron",
            new PlaceableItem(Blocks.CAULDRON).setKey("cauldron").setCreativeModeTab(CreativeModeTab.BREWING).setSpriteName("cauldron")
        );
        REGISTRY.register(381, "minecraft:ender_eye", new EnderEyeItem().setKey("eyeOfEnder").setSpriteName("ender_eye"));
        REGISTRY.register(
            382,
            "minecraft:melon_speckled",
            new Item()
                .setKey("speckledMelon")
                .setPotionIngredient(PotionHelper.GLISTERING_MELON)
                .setCreativeModeTab(CreativeModeTab.BREWING)
                .setSpriteName("melon_speckled")
        );
        REGISTRY.register(383, "minecraft:spawn_egg", new SpawnEggItem().setKey("monsterPlacer").setSpriteName("spawn_egg"));
        REGISTRY.register(384, "minecraft:experience_bottle", new ExperienceBottleItem().setKey("expBottle").setSpriteName("experience_bottle"));
        REGISTRY.register(385, "minecraft:fireball", new FireChargeItem().setKey("fireball").setSpriteName("fireball"));
        REGISTRY.register(
            386,
            "minecraft:book_writable",
            new BookAndQuillItem().setKey("writingBook").setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("book_writable")
        );
        REGISTRY.register(387, "minecraft:book_written", new WrittenBookItem().setKey("writtenBook").setSpriteName("book_written").setMaxStackSize(16));
        REGISTRY.register(388, "minecraft:emerald", new Item().setKey("emerald").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("emerald"));
        REGISTRY.register(389, "minecraft:item_frame", new DecorationItem(ItemFrameEntity.class).setKey("frame").setSpriteName("item_frame"));
        REGISTRY.register(
            390,
            "minecraft:flower_pot",
            new PlaceableItem(Blocks.FLOWER_POT).setKey("flowerPot").setCreativeModeTab(CreativeModeTab.DECORATIONS).setSpriteName("flower_pot")
        );
        REGISTRY.register(391, "minecraft:carrot", new CropItem(4, 0.6F, Blocks.CARROTS, Blocks.FARMLAND).setKey("carrots").setSpriteName("carrot"));
        REGISTRY.register(392, "minecraft:potato", new CropItem(1, 0.3F, Blocks.POTATOES, Blocks.FARMLAND).setKey("potato").setSpriteName("potato"));
        REGISTRY.register(393, "minecraft:potato_baked", new FoodItem(6, 0.6F, false).setKey("potatoBaked").setSpriteName("potato_baked"));
        REGISTRY.register(
            394,
            "minecraft:potato_poisonous",
            new FoodItem(2, 0.3F, false).setStatusEffect(StatusEffect.POISON.id, 5, 0, 0.6F).setKey("potatoPoisonous").setSpriteName("potato_poisonous")
        );
        REGISTRY.register(395, "minecraft:map_empty", new EmptyMapItem().setKey("emptyMap").setSpriteName("map_empty"));
        REGISTRY.register(
            396,
            "minecraft:carrot_golden",
            new FoodItem(6, 1.2F, false).setKey("carrotGolden").setPotionIngredient(PotionHelper.GOLDEN_CARROT).setSpriteName("carrot_golden")
        );
        REGISTRY.register(397, "minecraft:skull", new SkullItem().setKey("skull").setSpriteName("skull"));
        REGISTRY.register(398, "minecraft:carrot_on_a_stick", new CarrotOnAStickItem().setKey("carrotOnAStick").setSpriteName("carrot_on_a_stick"));
        REGISTRY.register(
            399, "minecraft:nether_star", new NetherStarItem().setKey("netherStar").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("nether_star")
        );
        REGISTRY.register(
            400,
            "minecraft:pumpkin_pie",
            new FoodItem(8, 0.3F, false).setKey("pumpkinPie").setCreativeModeTab(CreativeModeTab.FOOD).setSpriteName("pumpkin_pie")
        );
        REGISTRY.register(401, "minecraft:fireworks", new FireworksItem().setKey("fireworks").setSpriteName("fireworks"));
        REGISTRY.register(
            402,
            "minecraft:fireworks_charge",
            new FireworksChargeItem().setKey("fireworksCharge").setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("fireworks_charge")
        );
        REGISTRY.register(403, "minecraft:book_enchanted", new EnchantedBookItem().setMaxStackSize(1).setKey("enchantedBook").setSpriteName("book_enchanted"));
        REGISTRY.register(
            404,
            "minecraft:comparator",
            new PlaceableItem(Blocks.COMPARATOR).setKey("comparator").setCreativeModeTab(CreativeModeTab.REDSTONE).setSpriteName("comparator")
        );
        REGISTRY.register(
            405, "minecraft:netherbrick", new Item().setKey("netherbrick").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("netherbrick")
        );
        REGISTRY.register(406, "minecraft:quartz", new Item().setKey("netherquartz").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("quartz"));
        REGISTRY.register(407, "minecraft:minecart_tnt", new MinecartItem(3).setKey("minecartTnt").setSpriteName("minecart_tnt"));
        REGISTRY.register(408, "minecraft:minecart_hopper", new MinecartItem(5).setKey("minecartHopper").setSpriteName("minecart_hopper"));
        REGISTRY.register(
            417,
            "minecraft:iron_horse_armor",
            new Item().setKey("horsearmormetal").setMaxStackSize(1).setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("iron_horse_armor")
        );
        REGISTRY.register(
            418,
            "minecraft:gold_horse_armor",
            new Item().setKey("horsearmorgold").setMaxStackSize(1).setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("gold_horse_armor")
        );
        REGISTRY.register(
            419,
            "minecraft:diamond_horse_armor",
            new Item().setKey("horsearmordiamond").setMaxStackSize(1).setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("diamond_horse_armor")
        );
        REGISTRY.register(420, "minecraft:lead", new LeadItem().setKey("leash").setSpriteName("lead"));
        REGISTRY.register(421, "minecraft:name_tag", new NameTagItem().setKey("nameTag").setSpriteName("name_tag"));
        REGISTRY.register(2256, "minecraft:record_13", new MusicDiscItem("13").setKey("record").setSpriteName("record_13"));
        REGISTRY.register(2257, "minecraft:record_cat", new MusicDiscItem("cat").setKey("record").setSpriteName("record_cat"));
        REGISTRY.register(2258, "minecraft:record_blocks", new MusicDiscItem("blocks").setKey("record").setSpriteName("record_blocks"));
        REGISTRY.register(2259, "minecraft:record_chirp", new MusicDiscItem("chirp").setKey("record").setSpriteName("record_chirp"));
        REGISTRY.register(2260, "minecraft:record_far", new MusicDiscItem("far").setKey("record").setSpriteName("record_far"));
        REGISTRY.register(2261, "minecraft:record_mall", new MusicDiscItem("mall").setKey("record").setSpriteName("record_mall"));
        REGISTRY.register(2262, "minecraft:record_mellohi", new MusicDiscItem("mellohi").setKey("record").setSpriteName("record_mellohi"));
        REGISTRY.register(2263, "minecraft:record_stal", new MusicDiscItem("stal").setKey("record").setSpriteName("record_stal"));
        REGISTRY.register(2264, "minecraft:record_strad", new MusicDiscItem("strad").setKey("record").setSpriteName("record_strad"));
        REGISTRY.register(2265, "minecraft:record_ward", new MusicDiscItem("ward").setKey("record").setSpriteName("record_ward"));
        REGISTRY.register(2266, "minecraft:record_11", new MusicDiscItem("11").setKey("record").setSpriteName("record_11"));
        REGISTRY.register(2267, "minecraft:record_wait", new MusicDiscItem("wait").setKey("record").setSpriteName("record_wait"));

        for (String var2 : Block.REGISTRY.keySet()) {
            Block var3 = (Block)Block.REGISTRY.get(var2);
            BlockItem var4;
            if (var3 == Blocks.WOOL) {
                var4 = new ColoredBlockItem(Blocks.WOOL).setKey("cloth");
            } else if (var3 == Blocks.STAINED_HARDENED_CLAY) {
                var4 = new ColoredBlockItem(Blocks.STAINED_HARDENED_CLAY).setKey("clayHardenedStained");
            } else if (var3 == Blocks.CARPET) {
                var4 = new ColoredBlockItem(Blocks.CARPET).setKey("woolCarpet");
            } else if (var3 == Blocks.DIRT) {
                var4 = new VariantBlockItem(Blocks.DIRT, Blocks.DIRT, DirtBlock.VARIANTS).setKey("dirt");
            } else if (var3 == Blocks.LOG) {
                var4 = new VariantBlockItem(Blocks.LOG, Blocks.LOG, LogBlock.VARIANTS).setKey("log");
            } else if (var3 == Blocks.PLANKS) {
                var4 = new VariantBlockItem(Blocks.PLANKS, Blocks.PLANKS, PlanksBlock.VARIANTS).setKey("wood");
            } else if (var3 == Blocks.MONSTER_EGG) {
                var4 = new VariantBlockItem(Blocks.MONSTER_EGG, Blocks.MONSTER_EGG, InfestedBlock.VARIANTS).setKey("monsterStoneEgg");
            } else if (var3 == Blocks.STONE_BRICKS) {
                var4 = new VariantBlockItem(Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, StonebrickBlock.VARIANTS).setKey("stonebricksmooth");
            } else if (var3 == Blocks.SANDSTONE) {
                var4 = new VariantBlockItem(Blocks.SANDSTONE, Blocks.SANDSTONE, SandstoneBlock.VARIANTS).setKey("sandStone");
            } else if (var3 == Blocks.QUARTZ_BLOCK) {
                var4 = new VariantBlockItem(Blocks.QUARTZ_BLOCK, Blocks.QUARTZ_BLOCK, QuartzBlock.VARIANTS).setKey("quartzBlock");
            } else if (var3 == Blocks.STONE_SLAB) {
                var4 = new SlabItem(Blocks.STONE_SLAB, Blocks.STONE_SLAB, Blocks.DOUBLE_STONE_SLAB, false).setKey("stoneSlab");
            } else if (var3 == Blocks.DOUBLE_STONE_SLAB) {
                var4 = new SlabItem(Blocks.DOUBLE_STONE_SLAB, Blocks.STONE_SLAB, Blocks.DOUBLE_STONE_SLAB, true).setKey("stoneSlab");
            } else if (var3 == Blocks.WOODEN_SLAB) {
                var4 = new SlabItem(Blocks.WOODEN_SLAB, Blocks.WOODEN_SLAB, Blocks.DOUBLE_WOODEN_SLAB, false).setKey("woodSlab");
            } else if (var3 == Blocks.DOUBLE_WOODEN_SLAB) {
                var4 = new SlabItem(Blocks.DOUBLE_WOODEN_SLAB, Blocks.WOODEN_SLAB, Blocks.DOUBLE_WOODEN_SLAB, true).setKey("woodSlab");
            } else if (var3 == Blocks.SAPLING) {
                var4 = new VariantBlockItem(Blocks.SAPLING, Blocks.SAPLING, SaplingBlock.VARIANTS).setKey("sapling");
            } else if (var3 == Blocks.LEAVES) {
                var4 = new LeavesItem(Blocks.LEAVES).setKey("leaves");
            } else if (var3 == Blocks.VINE) {
                var4 = new PlantBlockItem(Blocks.VINE, false);
            } else if (var3 == Blocks.TALLGRASS) {
                var4 = new PlantBlockItem(Blocks.TALLGRASS, true).setNames(new String[]{"shrub", "grass", "fern"});
            } else if (var3 == Blocks.YELLOW_FLOWER) {
                var4 = new VariantBlockItem(Blocks.YELLOW_FLOWER, Blocks.YELLOW_FLOWER, FlowerBlock.YELLOW_TYPES).setKey("flower");
            } else if (var3 == Blocks.RED_FLOWER) {
                var4 = new VariantBlockItem(Blocks.RED_FLOWER, Blocks.RED_FLOWER, FlowerBlock.RED_TYPES).setKey("rose");
            } else if (var3 == Blocks.SNOW_LAYER) {
                var4 = new SnowLayerItem(Blocks.SNOW_LAYER, Blocks.SNOW_LAYER);
            } else if (var3 == Blocks.LILY_PAD) {
                var4 = new LilyPadItem(Blocks.LILY_PAD);
            } else if (var3 == Blocks.PISTON) {
                var4 = new PistonBlockItem(Blocks.PISTON);
            } else if (var3 == Blocks.STICKY_PISTON) {
                var4 = new PistonBlockItem(Blocks.STICKY_PISTON);
            } else if (var3 == Blocks.COBBLESTONE_WALL) {
                var4 = new VariantBlockItem(Blocks.COBBLESTONE_WALL, Blocks.COBBLESTONE_WALL, WallBlock.VARIANTS).setKey("cobbleWall");
            } else if (var3 == Blocks.ANVIL) {
                var4 = new AnvilItem(Blocks.ANVIL).setKey("anvil");
            } else if (var3 == Blocks.DOUBLE_PLANT) {
                var4 = new BushItem(Blocks.DOUBLE_PLANT, Blocks.DOUBLE_PLANT, DoublePlantBlock.TEXTURES).setKey("doublePlant");
            } else {
                var4 = new BlockItem(var3);
            }

            var2 = var2.replace(":", ":tile_");
            REGISTRY.register(Block.getId(var3), var2, var4);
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

    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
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

    public boolean mineBlock(ItemStack var1, World var2, Block var3, int var4, int var5, int var6, LivingEntity var7) {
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

    public boolean isEnchantable(ItemStack var1) {
        return this.getMaxStackSize() == 1 && this.isDamageable();
    }

    @Environment(EnvType.CLIENT)
    public boolean hasEnchantmentGlint(ItemStack var1) {
        return var1.hasEnchantments();
    }

    @Environment(EnvType.CLIENT)
    public Rarity getRarity(ItemStack var1) {
        return var1.hasEnchantments() ? Rarity.RARE : Rarity.COMMON;
    }

    protected HitResult getUseTarget(World var1, PlayerEntity var2, boolean var3) {
        float var4 = 1.0F;
        float var5 = var2.lastPitch + (var2.pitch - var2.lastPitch) * var4;
        float var6 = var2.lastYaw + (var2.yaw - var2.lastYaw) * var4;
        double var7 = var2.lastX + (var2.x - var2.lastX) * var4;
        double var9 = var2.lastY + (var2.y - var2.lastY) * var4 + 1.62 - var2.eyeHeight;
        double var11 = var2.lastZ + (var2.z - var2.lastZ) * var4;
        Vec3d var13 = var1.getVec3dPool().create(var7, var9, var11);
        float var14 = MathHelper.cos(-var6 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var15 = MathHelper.sin(-var6 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var16 = -MathHelper.cos(-var5 * (float) (Math.PI / 180.0));
        float var17 = MathHelper.sin(-var5 * (float) (Math.PI / 180.0));
        float var18 = var15 * var16;
        float var19 = var17;
        float var20 = var14 * var16;
        double var21 = 5.0;
        Vec3d var23 = var13.add(var18 * var21, var19 * var21, var20 * var21);
        return var1.rayTrace(var13, var23, var3, !var3);
    }

    public int getEnchantability() {
        return 0;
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

    public Item setCreativeModeTab(CreativeModeTab var1) {
        this.creativeModeTab = var1;
        return this;
    }

    public boolean canUseOnBlockInAdventureMode() {
        return true;
    }

    public boolean isRepairable(ItemStack var1, ItemStack var2) {
        return false;
    }

    public Multimap getDefaultAttributeModifiers() {
        return HashMultimap.create();
    }

    @Environment(EnvType.CLIENT)
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName());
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

