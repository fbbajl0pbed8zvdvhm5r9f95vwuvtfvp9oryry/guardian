package net.minecraft.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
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
import net.minecraft.locale.Language;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class Item {
    protected static final UUID ATTACK_DAMAGE_MODIFIER_UUID = UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF");
    private CreativeModeTab creativeModeTab = null;
    protected static Random random = new Random();
    public static Item[] BY_ID = new Item[32000];
    public static Item IRON_SHOVEL = new ShovelItem(0, Item__Tier.IRON).setKey("shovelIron").setSpriteName("iron_shovel");
    public static Item IRON_PICKAXE = new PickaxeItem(1, Item__Tier.IRON).setKey("pickaxeIron").setSpriteName("iron_pickaxe");
    public static Item IRON_AXE = new AxeItem(2, Item__Tier.IRON).setKey("hatchetIron").setSpriteName("iron_axe");
    public static Item FLINT_AND_STEEL = new FlintAndSteelItem(3).setKey("flintAndSteel").setSpriteName("flint_and_steel");
    public static Item APPLE = new FoodItem(4, 4, 0.3F, false).setKey("apple").setSpriteName("apple");
    public static BowItem BOW = (BowItem)new BowItem(5).setKey("bow").setSpriteName("bow");
    public static Item ARROW = new Item(6).setKey("arrow").setCreativeModeTab(CreativeModeTab.COMBAT).setSpriteName("arrow");
    public static Item COAL = new CoalItem(7).setKey("coal").setSpriteName("coal");
    public static Item DIAMOND = new Item(8).setKey("diamond").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("diamond");
    public static Item IRON_INGOT = new Item(9).setKey("ingotIron").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("iron_ingot");
    public static Item GOLD_INGOT = new Item(10).setKey("ingotGold").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("gold_ingot");
    public static Item IRON_SWORD = new SwordItem(11, Item__Tier.IRON).setKey("swordIron").setSpriteName("iron_sword");
    public static Item WOODEN_SWORD = new SwordItem(12, Item__Tier.WOOD).setKey("swordWood").setSpriteName("wood_sword");
    public static Item WOODEN_SHOVEL = new ShovelItem(13, Item__Tier.WOOD).setKey("shovelWood").setSpriteName("wood_shovel");
    public static Item WOODEN_PICKAXE = new PickaxeItem(14, Item__Tier.WOOD).setKey("pickaxeWood").setSpriteName("wood_pickaxe");
    public static Item WOODEN_AXE = new AxeItem(15, Item__Tier.WOOD).setKey("hatchetWood").setSpriteName("wood_axe");
    public static Item STONE_SWORD = new SwordItem(16, Item__Tier.STONE).setKey("swordStone").setSpriteName("stone_sword");
    public static Item STONE_SHOVEL = new ShovelItem(17, Item__Tier.STONE).setKey("shovelStone").setSpriteName("stone_shovel");
    public static Item STONE_PICKAXE = new PickaxeItem(18, Item__Tier.STONE).setKey("pickaxeStone").setSpriteName("stone_pickaxe");
    public static Item STONE_AXE = new AxeItem(19, Item__Tier.STONE).setKey("hatchetStone").setSpriteName("stone_axe");
    public static Item DIAMOND_SWORD = new SwordItem(20, Item__Tier.DIAMOND).setKey("swordDiamond").setSpriteName("diamond_sword");
    public static Item DIAMOND_SHOVEL = new ShovelItem(21, Item__Tier.DIAMOND).setKey("shovelDiamond").setSpriteName("diamond_shovel");
    public static Item DIAMOND_PICKAXE = new PickaxeItem(22, Item__Tier.DIAMOND).setKey("pickaxeDiamond").setSpriteName("diamond_pickaxe");
    public static Item DIAMOND_AXE = new AxeItem(23, Item__Tier.DIAMOND).setKey("hatchetDiamond").setSpriteName("diamond_axe");
    public static Item STICK = new Item(24).setHandheld().setKey("stick").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("stick");
    public static Item BOWL = new Item(25).setKey("bowl").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("bowl");
    public static Item MUSHROOM_STEW = new StewItem(26, 6).setKey("mushroomStew").setSpriteName("mushroom_stew");
    public static Item GOLDEN_SWORD = new SwordItem(27, Item__Tier.GOLD).setKey("swordGold").setSpriteName("gold_sword");
    public static Item GOLDEN_SHOVEL = new ShovelItem(28, Item__Tier.GOLD).setKey("shovelGold").setSpriteName("gold_shovel");
    public static Item GOLDEN_PICKAXE = new PickaxeItem(29, Item__Tier.GOLD).setKey("pickaxeGold").setSpriteName("gold_pickaxe");
    public static Item GOLDEN_AXE = new AxeItem(30, Item__Tier.GOLD).setKey("hatchetGold").setSpriteName("gold_axe");
    public static Item STRING = new PlaceableItem(31, Block.TRIPWIRE).setKey("string").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("string");
    public static Item FEATHER = new Item(32).setKey("feather").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("feather");
    public static Item GUNPOWDER = new Item(33)
        .setKey("sulphur")
        .setPotionIngredient(PotionHelper.GUNPOWDER)
        .setCreativeModeTab(CreativeModeTab.MATERIALS)
        .setSpriteName("gunpowder");
    public static Item WOODEN_HOE = new HoeItem(34, Item__Tier.WOOD).setKey("hoeWood").setSpriteName("wood_hoe");
    public static Item STONE_HOE = new HoeItem(35, Item__Tier.STONE).setKey("hoeStone").setSpriteName("stone_hoe");
    public static Item IRON_HOE = new HoeItem(36, Item__Tier.IRON).setKey("hoeIron").setSpriteName("iron_hoe");
    public static Item DIAMOND_HOE = new HoeItem(37, Item__Tier.DIAMOND).setKey("hoeDiamond").setSpriteName("diamond_hoe");
    public static Item GOLDEN_HOE = new HoeItem(38, Item__Tier.GOLD).setKey("hoeGold").setSpriteName("gold_hoe");
    public static Item WHEAT_SEEDS;
    public static Item WHEAT = new Item(40).setKey("wheat").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("wheat");
    public static Item BREAD = new FoodItem(41, 5, 0.6F, false).setKey("bread").setSpriteName("bread");
    public static ArmorItem LEATHER_HELMET = (ArmorItem)new ArmorItem(42, ArmorItem__Tier.CLOTH, 0, 0).setKey("helmetCloth").setSpriteName("leather_helmet");
    public static ArmorItem LEATHER_CHESTPLATE = (ArmorItem)new ArmorItem(43, ArmorItem__Tier.CLOTH, 0, 1)
        .setKey("chestplateCloth")
        .setSpriteName("leather_chestplate");
    public static ArmorItem LEATHER_LEGGINGS = (ArmorItem)new ArmorItem(44, ArmorItem__Tier.CLOTH, 0, 2)
        .setKey("leggingsCloth")
        .setSpriteName("leather_leggings");
    public static ArmorItem LEATHER_BOOTS = (ArmorItem)new ArmorItem(45, ArmorItem__Tier.CLOTH, 0, 3).setKey("bootsCloth").setSpriteName("leather_boots");
    public static ArmorItem CHAINMAIL_HELMET = (ArmorItem)new ArmorItem(46, ArmorItem__Tier.CHAIN, 1, 0)
        .setKey("helmetChain")
        .setSpriteName("chainmail_helmet");
    public static ArmorItem CHAINMAIL_CHESTPLATE = (ArmorItem)new ArmorItem(47, ArmorItem__Tier.CHAIN, 1, 1)
        .setKey("chestplateChain")
        .setSpriteName("chainmail_chestplate");
    public static ArmorItem CHAINMAIL_LEGGINGS = (ArmorItem)new ArmorItem(48, ArmorItem__Tier.CHAIN, 1, 2)
        .setKey("leggingsChain")
        .setSpriteName("chainmail_leggings");
    public static ArmorItem CHAINMAIL_BOOTS = (ArmorItem)new ArmorItem(49, ArmorItem__Tier.CHAIN, 1, 3).setKey("bootsChain").setSpriteName("chainmail_boots");
    public static ArmorItem IRON_HELMET = (ArmorItem)new ArmorItem(50, ArmorItem__Tier.IRON, 2, 0).setKey("helmetIron").setSpriteName("iron_helmet");
    public static ArmorItem IRON_CHESTPLATE = (ArmorItem)new ArmorItem(51, ArmorItem__Tier.IRON, 2, 1)
        .setKey("chestplateIron")
        .setSpriteName("iron_chestplate");
    public static ArmorItem IRON_LEGGINGS = (ArmorItem)new ArmorItem(52, ArmorItem__Tier.IRON, 2, 2).setKey("leggingsIron").setSpriteName("iron_leggings");
    public static ArmorItem IRON_BOOTS = (ArmorItem)new ArmorItem(53, ArmorItem__Tier.IRON, 2, 3).setKey("bootsIron").setSpriteName("iron_boots");
    public static ArmorItem DIAMOND_HELMET = (ArmorItem)new ArmorItem(54, ArmorItem__Tier.DIAMOND, 3, 0)
        .setKey("helmetDiamond")
        .setSpriteName("diamond_helmet");
    public static ArmorItem DIAMOND_CHESTPLATE = (ArmorItem)new ArmorItem(55, ArmorItem__Tier.DIAMOND, 3, 1)
        .setKey("chestplateDiamond")
        .setSpriteName("diamond_chestplate");
    public static ArmorItem DIAMOND_LEGGINGS = (ArmorItem)new ArmorItem(56, ArmorItem__Tier.DIAMOND, 3, 2)
        .setKey("leggingsDiamond")
        .setSpriteName("diamond_leggings");
    public static ArmorItem DIAMOND_BOOTS = (ArmorItem)new ArmorItem(57, ArmorItem__Tier.DIAMOND, 3, 3).setKey("bootsDiamond").setSpriteName("diamond_boots");
    public static ArmorItem GOLDEN_HELMET = (ArmorItem)new ArmorItem(58, ArmorItem__Tier.GOLD, 4, 0).setKey("helmetGold").setSpriteName("gold_helmet");
    public static ArmorItem GOLDEN_CHESTPLATE = (ArmorItem)new ArmorItem(59, ArmorItem__Tier.GOLD, 4, 1)
        .setKey("chestplateGold")
        .setSpriteName("gold_chestplate");
    public static ArmorItem GOLDEN_LEGGINGS = (ArmorItem)new ArmorItem(60, ArmorItem__Tier.GOLD, 4, 2).setKey("leggingsGold").setSpriteName("gold_leggings");
    public static ArmorItem GOLDEN_BOOTS = (ArmorItem)new ArmorItem(61, ArmorItem__Tier.GOLD, 4, 3).setKey("bootsGold").setSpriteName("gold_boots");
    public static Item FLINT = new Item(62).setKey("flint").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("flint");
    public static Item PORKCHOP = new FoodItem(63, 3, 0.3F, true).setKey("porkchopRaw").setSpriteName("porkchop_raw");
    public static Item COOKED_PORKCHOP = new FoodItem(64, 8, 0.8F, true).setKey("porkchopCooked").setSpriteName("porkchop_cooked");
    public static Item PAINTING = new DecorationItem(65, PaintingEntity.class).setKey("painting").setSpriteName("painting");
    public static Item GOLDEN_APPLE;
    public static Item SIGN = new SignItem(67).setKey("sign").setSpriteName("sign");
    public static Item WOODEN_DOOR = new DoorItem(68, Material.WOOD).setKey("doorWood").setSpriteName("door_wood");
    public static Item BUCKET = new BucketItem(69, 0).setKey("bucket").setMaxStackSize(16).setSpriteName("bucket_empty");
    public static Item WATER_BUCKET;
    public static Item LAVA_BUCKET;
    public static Item MINECART = new MinecartItem(72, 0).setKey("minecart").setSpriteName("minecart_normal");
    public static Item SADDLE = new SaddleItem(73).setKey("saddle").setSpriteName("saddle");
    public static Item IRON_DOOR = new DoorItem(74, Material.IRON).setKey("doorIron").setSpriteName("door_iron");
    public static Item REDSTONE = new RedstoneItem(75).setKey("redstone").setPotionIngredient(PotionHelper.REDSTONE).setSpriteName("redstone_dust");
    public static Item SNOWBALL = new SnowballItem(76).setKey("snowball").setSpriteName("snowball");
    public static Item BOAT = new BoatItem(77).setKey("boat").setSpriteName("boat");
    public static Item LEATHER = new Item(78).setKey("leather").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("leather");
    public static Item MILK_BUCKET = new MilkBucketItem(79).setKey("milk").setRecipeRemainder(BUCKET).setSpriteName("bucket_milk");
    public static Item BRICK = new Item(80).setKey("brick").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("brick");
    public static Item CLAY = new Item(81).setKey("clay").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("clay_ball");
    public static Item REEDS = new PlaceableItem(82, Block.REEDS).setKey("reeds").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("reeds");
    public static Item PAPER = new Item(83).setKey("paper").setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("paper");
    public static Item BOOK = new BookItem(84).setKey("book").setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("book_normal");
    public static Item SLIMEBALL = new Item(85).setKey("slimeball").setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("slimeball");
    public static Item CHEST_MINECART = new MinecartItem(86, 1).setKey("minecartChest").setSpriteName("minecart_chest");
    public static Item FURNACE_MINECART = new MinecartItem(87, 2).setKey("minecartFurnace").setSpriteName("minecart_furnace");
    public static Item EGG = new EggItem(88).setKey("egg").setSpriteName("egg");
    public static Item COMPASS = new Item(89).setKey("compass").setCreativeModeTab(CreativeModeTab.TOOLS).setSpriteName("compass");
    public static FishingRodItem FISHING_ROD = (FishingRodItem)new FishingRodItem(90).setKey("fishingRod").setSpriteName("fishing_rod");
    public static Item CLOCK = new Item(91).setKey("clock").setCreativeModeTab(CreativeModeTab.TOOLS).setSpriteName("clock");
    public static Item GLOWSTONE_DUST = new Item(92)
        .setKey("yellowDust")
        .setPotionIngredient(PotionHelper.GLOWSTONE)
        .setCreativeModeTab(CreativeModeTab.MATERIALS)
        .setSpriteName("glowstone_dust");
    public static Item FISH = new FoodItem(93, 2, 0.3F, false).setKey("fishRaw").setSpriteName("fish_raw");
    public static Item COOKED_FISH = new FoodItem(94, 5, 0.6F, false).setKey("fishCooked").setSpriteName("fish_cooked");
    public static Item DYE = new DyeItem(95).setKey("dyePowder").setSpriteName("dye_powder");
    public static Item BONE = new Item(96).setKey("bone").setHandheld().setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("bone");
    public static Item SUGAR = new Item(97)
        .setKey("sugar")
        .setPotionIngredient(PotionHelper.SUGAR)
        .setCreativeModeTab(CreativeModeTab.MATERIALS)
        .setSpriteName("sugar");
    public static Item CAKE = new PlaceableItem(98, Block.CAKE)
        .setMaxStackSize(1)
        .setKey("cake")
        .setCreativeModeTab(CreativeModeTab.FOOD)
        .setSpriteName("cake");
    public static Item BED = new BedItem(99).setMaxStackSize(1).setKey("bed").setSpriteName("bed");
    public static Item REPEATER = new PlaceableItem(100, Block.REPEATER).setKey("diode").setCreativeModeTab(CreativeModeTab.REDSTONE).setSpriteName("repeater");
    public static Item COOKIE = new FoodItem(101, 2, 0.1F, false).setKey("cookie").setSpriteName("cookie");
    public static FilledMapItem FILLED_MAP = (FilledMapItem)new FilledMapItem(102).setKey("map").setSpriteName("map_filled");
    public static ShearsItem SHEARS = (ShearsItem)new ShearsItem(103).setKey("shears").setSpriteName("shears");
    public static Item MELON = new FoodItem(104, 2, 0.3F, false).setKey("melon").setSpriteName("melon");
    public static Item PUMPKIN_SEEDS;
    public static Item MELON_SEEDS;
    public static Item BEEF = new FoodItem(107, 3, 0.3F, true).setKey("beefRaw").setSpriteName("beef_raw");
    public static Item COOKED_BEEF = new FoodItem(108, 8, 0.8F, true).setKey("beefCooked").setSpriteName("beef_cooked");
    public static Item CHICKEN;
    public static Item COOKED_CHICKEN = new FoodItem(110, 6, 0.6F, true).setKey("chickenCooked").setSpriteName("chicken_cooked");
    public static Item ROTTEN_FLESH;
    public static Item ENDER_PEARL = new EnderPearlItem(112).setKey("enderPearl").setSpriteName("ender_pearl");
    public static Item BLAZE_ROD = new Item(113).setKey("blazeRod").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("blaze_rod");
    public static Item GHAST_TEAR = new Item(114)
        .setKey("ghastTear")
        .setPotionIngredient(PotionHelper.GHAST_TEAR)
        .setCreativeModeTab(CreativeModeTab.BREWING)
        .setSpriteName("ghast_tear");
    public static Item GOLD_NUGGET = new Item(115).setKey("goldNugget").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("gold_nugget");
    public static Item NETHER_WART;
    public static PotionItem POTION = (PotionItem)new PotionItem(117).setKey("potion").setSpriteName("potion");
    public static Item GLASS_BOTTLE = new GlassBottleItem(118).setKey("glassBottle").setSpriteName("potion_bottle_empty");
    public static Item SPIDER_EYE;
    public static Item FERMENTED_SPIDER_EYE = new Item(120)
        .setKey("fermentedSpiderEye")
        .setPotionIngredient(PotionHelper.FERMENTED_SPIDER_EYE)
        .setCreativeModeTab(CreativeModeTab.BREWING)
        .setSpriteName("spider_eye_fermented");
    public static Item BLAZE_POWDER = new Item(121)
        .setKey("blazePowder")
        .setPotionIngredient(PotionHelper.BLAZE_POWDER)
        .setCreativeModeTab(CreativeModeTab.BREWING)
        .setSpriteName("blaze_powder");
    public static Item MAGMA_CREAM = new Item(122)
        .setKey("magmaCream")
        .setPotionIngredient(PotionHelper.MAGMA_CREAM)
        .setCreativeModeTab(CreativeModeTab.BREWING)
        .setSpriteName("magma_cream");
    public static Item BREWING_STAND = new PlaceableItem(123, Block.BREWING_STAND)
        .setKey("brewingStand")
        .setCreativeModeTab(CreativeModeTab.BREWING)
        .setSpriteName("brewing_stand");
    public static Item CAULDRON = new PlaceableItem(124, Block.CAULDRON)
        .setKey("cauldron")
        .setCreativeModeTab(CreativeModeTab.BREWING)
        .setSpriteName("cauldron");
    public static Item EYE_OF_ENDER = new EnderEyeItem(125).setKey("eyeOfEnder").setSpriteName("ender_eye");
    public static Item SPECKLED_MELON = new Item(126)
        .setKey("speckledMelon")
        .setPotionIngredient(PotionHelper.GLISTERING_MELON)
        .setCreativeModeTab(CreativeModeTab.BREWING)
        .setSpriteName("melon_speckled");
    public static Item SPAWN_EGG = new SpawnEggItem(127).setKey("monsterPlacer").setSpriteName("spawn_egg");
    public static Item EXPERIENCE_BOTTLE = new ExperienceBottleItem(128).setKey("expBottle").setSpriteName("experience_bottle");
    public static Item FIRE_CHARGE = new FireChargeItem(129).setKey("fireball").setSpriteName("fireball");
    public static Item BOOK_AND_QUILL = new BookAndQuillItem(130).setKey("writingBook").setCreativeModeTab(CreativeModeTab.MISC).setSpriteName("book_writable");
    public static Item WRITTEN_BOOK = new WrittenBookItem(131).setKey("writtenBook").setSpriteName("book_written");
    public static Item EMERALD = new Item(132).setKey("emerald").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("emerald");
    public static Item ITEM_FRAME = new DecorationItem(133, ItemFrameEntity.class).setKey("frame").setSpriteName("item_frame");
    public static Item FLOWER_POT = new PlaceableItem(134, Block.FLOWER_POT)
        .setKey("flowerPot")
        .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        .setSpriteName("flower_pot");
    public static Item CARROT;
    public static Item POTATO;
    public static Item BAKED_POTATO = new FoodItem(137, 6, 0.6F, false).setKey("potatoBaked").setSpriteName("potato_baked");
    public static Item POISONOUS_POTATO;
    public static EmptyMapItem EMPTY_MAP = (EmptyMapItem)new EmptyMapItem(139).setKey("emptyMap").setSpriteName("map_empty");
    public static Item GOLDEN_CARROT = new FoodItem(140, 6, 1.2F, false)
        .setKey("carrotGolden")
        .setPotionIngredient(PotionHelper.GOLDEN_CARROT)
        .setSpriteName("carrot_golden");
    public static Item SKULL = new SkullItem(141).setKey("skull").setSpriteName("skull");
    public static Item CARROT_ON_A_STICK = new CarrotOnAStickItem(142).setKey("carrotOnAStick").setSpriteName("carrot_on_a_stick");
    public static Item NETHER_STAR = new NetherStarItem(143).setKey("netherStar").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("nether_star");
    public static Item PUMPKIN_PIE = new FoodItem(144, 8, 0.3F, false)
        .setKey("pumpkinPie")
        .setCreativeModeTab(CreativeModeTab.FOOD)
        .setSpriteName("pumpkin_pie");
    public static Item FIREWORKS = new FireworksItem(145).setKey("fireworks").setSpriteName("fireworks");
    public static Item FIREWORKS_CHARGE = new FireworksChargeItem(146)
        .setKey("fireworksCharge")
        .setCreativeModeTab(CreativeModeTab.MISC)
        .setSpriteName("fireworks_charge");
    public static EnchantedBookItem ENCHANTED_BOOK = (EnchantedBookItem)new EnchantedBookItem(147)
        .setMaxStackSize(1)
        .setKey("enchantedBook")
        .setSpriteName("book_enchanted");
    public static Item COMPARATOR = new PlaceableItem(148, Block.COMPARATOR)
        .setKey("comparator")
        .setCreativeModeTab(CreativeModeTab.REDSTONE)
        .setSpriteName("comparator");
    public static Item NETHERBRICK = new Item(149).setKey("netherbrick").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("netherbrick");
    public static Item QUARTZ = new Item(150).setKey("netherquartz").setCreativeModeTab(CreativeModeTab.MATERIALS).setSpriteName("quartz");
    public static Item TNT_MINECART = new MinecartItem(151, 3).setKey("minecartTnt").setSpriteName("minecart_tnt");
    public static Item HOPPER_MINECART = new MinecartItem(152, 5).setKey("minecartHopper").setSpriteName("minecart_hopper");
    public static Item IRON_HORSE_ARMOR = new Item(161)
        .setKey("horsearmormetal")
        .setMaxStackSize(1)
        .setCreativeModeTab(CreativeModeTab.MISC)
        .setSpriteName("iron_horse_armor");
    public static Item GOLDEN_HORSE_ARMOR = new Item(162)
        .setKey("horsearmorgold")
        .setMaxStackSize(1)
        .setCreativeModeTab(CreativeModeTab.MISC)
        .setSpriteName("gold_horse_armor");
    public static Item DIAMOND_HORSE_ARMOR = new Item(163)
        .setKey("horsearmordiamond")
        .setMaxStackSize(1)
        .setCreativeModeTab(CreativeModeTab.MISC)
        .setSpriteName("diamond_horse_armor");
    public static Item LEAD = new LeadItem(164).setKey("leash").setSpriteName("lead");
    public static Item NAME_TAG = new NameTagItem(165).setKey("nameTag").setSpriteName("name_tag");
    public static Item RECORD_13 = new MusicDiscItem(2000, "13").setKey("record").setSpriteName("record_13");
    public static Item RECORD_CAT = new MusicDiscItem(2001, "cat").setKey("record").setSpriteName("record_cat");
    public static Item RECORD_BLOCKS = new MusicDiscItem(2002, "blocks").setKey("record").setSpriteName("record_blocks");
    public static Item RECORD_CHIRP = new MusicDiscItem(2003, "chirp").setKey("record").setSpriteName("record_chirp");
    public static Item RECORD_FAR = new MusicDiscItem(2004, "far").setKey("record").setSpriteName("record_far");
    public static Item RECORD_MALL = new MusicDiscItem(2005, "mall").setKey("record").setSpriteName("record_mall");
    public static Item RECORD_MELLOHI = new MusicDiscItem(2006, "mellohi").setKey("record").setSpriteName("record_mellohi");
    public static Item RECORD_STAL = new MusicDiscItem(2007, "stal").setKey("record").setSpriteName("record_stal");
    public static Item RECORD_STRAD = new MusicDiscItem(2008, "strad").setKey("record").setSpriteName("record_strad");
    public static Item RECORD_WARD = new MusicDiscItem(2009, "ward").setKey("record").setSpriteName("record_ward");
    public static Item RECORD_11 = new MusicDiscItem(2010, "11").setKey("record").setSpriteName("record_11");
    public static Item RECORD_WAIT = new MusicDiscItem(2011, "wait").setKey("record").setSpriteName("record_wait");
    public final int id;
    protected int maxStackSize = 64;
    private int maxDamage = 0;
    protected boolean handheld = false;
    protected boolean hasCustomData = false;
    private Item recipeRemainder = null;
    private String potionIngredient = null;
    private String key;
    @Environment(EnvType.CLIENT)
    protected Sprite sprite;
    protected String spriteName;

    protected Item(int var1) {
        this.id = 256 + var1;
        if (BY_ID[256 + var1] != null) {
            System.out.println("CONFLICT @ " + var1);
        }

        BY_ID[256 + var1] = this;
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

    public boolean mineBlock(ItemStack var1, World var2, int var3, int var4, int var5, int var6, LivingEntity var7) {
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

    public String getDisplayName() {
        return I18n.translate(this.getTranslationKey() + ".name");
    }

    public String getDisplayName(ItemStack var1) {
        return I18n.translate(this.getTranslationKey(var1) + ".name");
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

    public String asPotionIngredient() {
        return this.potionIngredient;
    }

    public boolean isPotionIngredient() {
        return this.potionIngredient != null;
    }

    @Environment(EnvType.CLIENT)
    public void addHoverText(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
    }

    public String getName(ItemStack var1) {
        return ("" + Language.getInstance().translateName(this.getDescription(var1))).trim();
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
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List var3) {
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

    static {
        WHEAT_SEEDS = new WheatSeedsItem(39, Block.WHEAT.id, Block.FARMLAND.id).setKey("seeds").setSpriteName("seeds_wheat");
        GOLDEN_APPLE = new GoldenAppleItem(66, 4, 1.2F, false)
            .setAlwaysEdible()
            .setStatusEffect(StatusEffect.REGENERATION.id, 10, 1, 1.0F)
            .setKey("appleGold")
            .setSpriteName("apple_golden");
        WATER_BUCKET = new BucketItem(70, Block.FLOWING_WATER.id).setKey("bucketWater").setRecipeRemainder(BUCKET).setSpriteName("bucket_water");
        LAVA_BUCKET = new BucketItem(71, Block.FLOWING_LAVA.id).setKey("bucketLava").setRecipeRemainder(BUCKET).setSpriteName("bucket_lava");
        PUMPKIN_SEEDS = new WheatSeedsItem(105, Block.PUMPKIN_STEM.id, Block.FARMLAND.id).setKey("seeds_pumpkin").setSpriteName("seeds_pumpkin");
        MELON_SEEDS = new WheatSeedsItem(106, Block.MELON_STEM.id, Block.FARMLAND.id).setKey("seeds_melon").setSpriteName("seeds_melon");
        CHICKEN = new FoodItem(109, 2, 0.3F, true).setStatusEffect(StatusEffect.HUNGER.id, 30, 0, 0.3F).setKey("chickenRaw").setSpriteName("chicken_raw");
        ROTTEN_FLESH = new FoodItem(111, 4, 0.1F, true)
            .setStatusEffect(StatusEffect.HUNGER.id, 30, 0, 0.8F)
            .setKey("rottenFlesh")
            .setSpriteName("rotten_flesh");
        NETHER_WART = new WheatSeedsItem(116, Block.NETHER_WART.id, Block.SOUL_SAND.id)
            .setKey("netherStalkSeeds")
            .setPotionIngredient("+4")
            .setSpriteName("nether_wart");
        SPIDER_EYE = new FoodItem(119, 2, 0.8F, false)
            .setStatusEffect(StatusEffect.POISON.id, 5, 0, 1.0F)
            .setKey("spiderEye")
            .setPotionIngredient(PotionHelper.SPIDER_EYE)
            .setSpriteName("spider_eye");
        CARROT = new CropItem(135, 4, 0.6F, Block.CARROTS.id, Block.FARMLAND.id).setKey("carrots").setSpriteName("carrot");
        POTATO = new CropItem(136, 1, 0.3F, Block.POTATOES.id, Block.FARMLAND.id).setKey("potato").setSpriteName("potato");
        POISONOUS_POTATO = new FoodItem(138, 2, 0.3F, false)
            .setStatusEffect(StatusEffect.POISON.id, 5, 0, 0.6F)
            .setKey("potatoPoisonous")
            .setSpriteName("potato_poisonous");
        Stats.initItemStats();
    }

    @Environment(EnvType.CLIENT)
    protected String getSpriteName() {
        return this.spriteName == null ? "MISSING_ICON_ITEM_" + this.id + "_" + this.key : this.spriteName;
    }
}

