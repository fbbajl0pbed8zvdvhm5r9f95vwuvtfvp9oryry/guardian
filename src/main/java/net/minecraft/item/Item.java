package net.minecraft.item;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.effect.PotionHelper;
import net.minecraft.entity.mob.effect.StatusEffect;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.locale.Language;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class Item {
    private CreativeModeTab creativeModeTab = null;
    protected static Random random = new Random();
    public static Item[] BY_ID = new Item[32000];
    public static Item IRON_SHOVEL = new ShovelItem(0, Item__Tier.IRON).setSprite(2, 5).setKey("shovelIron");
    public static Item IRON_PICKAXE = new PickaxeItem(1, Item__Tier.IRON).setSprite(2, 6).setKey("pickaxeIron");
    public static Item IRON_AXE = new AxeItem(2, Item__Tier.IRON).setSprite(2, 7).setKey("hatchetIron");
    public static Item FLINT_AND_STEEL = new FlintAndSteelItem(3).setSprite(5, 0).setKey("flintAndSteel");
    public static Item APPLE = new FoodItem(4, 4, 0.3F, false).setSprite(10, 0).setKey("apple");
    public static Item BOW = new BowItem(5).setSprite(5, 1).setKey("bow");
    public static Item ARROW = new Item(6).setSprite(5, 2).setKey("arrow").setCreativeModeTab(CreativeModeTab.COMBAT);
    public static Item COAL = new CoalItem(7).setSprite(7, 0).setKey("coal");
    public static Item DIAMOND = new Item(8).setSprite(7, 3).setKey("diamond").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item IRON_INGOT = new Item(9).setSprite(7, 1).setKey("ingotIron").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item GOLD_INGOT = new Item(10).setSprite(7, 2).setKey("ingotGold").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item IRON_SWORD = new SwordItem(11, Item__Tier.IRON).setSprite(2, 4).setKey("swordIron");
    public static Item WOODEN_SWORD = new SwordItem(12, Item__Tier.WOOD).setSprite(0, 4).setKey("swordWood");
    public static Item WOODEN_SHOVEL = new ShovelItem(13, Item__Tier.WOOD).setSprite(0, 5).setKey("shovelWood");
    public static Item WOODEN_PICKAXE = new PickaxeItem(14, Item__Tier.WOOD).setSprite(0, 6).setKey("pickaxeWood");
    public static Item WOODEN_AXE = new AxeItem(15, Item__Tier.WOOD).setSprite(0, 7).setKey("hatchetWood");
    public static Item STONE_SWORD = new SwordItem(16, Item__Tier.STONE).setSprite(1, 4).setKey("swordStone");
    public static Item STONE_SHOVEL = new ShovelItem(17, Item__Tier.STONE).setSprite(1, 5).setKey("shovelStone");
    public static Item STONE_PICKAXE = new PickaxeItem(18, Item__Tier.STONE).setSprite(1, 6).setKey("pickaxeStone");
    public static Item STONE_AXE = new AxeItem(19, Item__Tier.STONE).setSprite(1, 7).setKey("hatchetStone");
    public static Item DIAMOND_SWORD = new SwordItem(20, Item__Tier.DIAMOND).setSprite(3, 4).setKey("swordDiamond");
    public static Item DIAMOND_SHOVEL = new ShovelItem(21, Item__Tier.DIAMOND).setSprite(3, 5).setKey("shovelDiamond");
    public static Item DIAMOND_PICKAXE = new PickaxeItem(22, Item__Tier.DIAMOND).setSprite(3, 6).setKey("pickaxeDiamond");
    public static Item DIAMOND_AXE = new AxeItem(23, Item__Tier.DIAMOND).setSprite(3, 7).setKey("hatchetDiamond");
    public static Item STICK = new Item(24).setSprite(5, 3).setHandheld().setKey("stick").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item BOWL = new Item(25).setSprite(7, 4).setKey("bowl").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item MUSHROOM_STEW = new StewItem(26, 6).setSprite(8, 4).setKey("mushroomStew");
    public static Item GOLDEN_SWORD = new SwordItem(27, Item__Tier.GOLD).setSprite(4, 4).setKey("swordGold");
    public static Item GOLDEN_SHOVEL = new ShovelItem(28, Item__Tier.GOLD).setSprite(4, 5).setKey("shovelGold");
    public static Item GOLDEN_PICKAXE = new PickaxeItem(29, Item__Tier.GOLD).setSprite(4, 6).setKey("pickaxeGold");
    public static Item GOLDEN_AXE = new AxeItem(30, Item__Tier.GOLD).setSprite(4, 7).setKey("hatchetGold");
    public static Item STRING = new PlaceableItem(31, Block.TRIPWIRE).setSprite(8, 0).setKey("string").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item FEATHER = new Item(32).setSprite(8, 1).setKey("feather").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item GUNPOWDER = new Item(33)
        .setSprite(8, 2)
        .setKey("sulphur")
        .setPotionIngredient(PotionHelper.GUNPOWDER)
        .setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item WOODEN_HOE = new HoeItem(34, Item__Tier.WOOD).setSprite(0, 8).setKey("hoeWood");
    public static Item STONE_HOE = new HoeItem(35, Item__Tier.STONE).setSprite(1, 8).setKey("hoeStone");
    public static Item IRON_HOE = new HoeItem(36, Item__Tier.IRON).setSprite(2, 8).setKey("hoeIron");
    public static Item DIAMOND_HOE = new HoeItem(37, Item__Tier.DIAMOND).setSprite(3, 8).setKey("hoeDiamond");
    public static Item GOLDEN_HOE = new HoeItem(38, Item__Tier.GOLD).setSprite(4, 8).setKey("hoeGold");
    public static Item WHEAT_SEEDS;
    public static Item WHEAT = new Item(40).setSprite(9, 1).setKey("wheat").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item BREAD = new FoodItem(41, 5, 0.6F, false).setSprite(9, 2).setKey("bread");
    public static Item LEATHER_HELMET = new ArmorItem(42, ArmorItem__Tier.CLOTH, 0, 0).setSprite(0, 0).setKey("helmetCloth");
    public static Item LEATHER_CHESTPLATE = new ArmorItem(43, ArmorItem__Tier.CLOTH, 0, 1).setSprite(0, 1).setKey("chestplateCloth");
    public static Item LEATHER_LEGGINGS = new ArmorItem(44, ArmorItem__Tier.CLOTH, 0, 2).setSprite(0, 2).setKey("leggingsCloth");
    public static Item LEATHER_BOOTS = new ArmorItem(45, ArmorItem__Tier.CLOTH, 0, 3).setSprite(0, 3).setKey("bootsCloth");
    public static Item CHAINMAIL_HELMET = new ArmorItem(46, ArmorItem__Tier.CHAIN, 1, 0).setSprite(1, 0).setKey("helmetChain");
    public static Item CHAINMAIL_CHESTPLATE = new ArmorItem(47, ArmorItem__Tier.CHAIN, 1, 1).setSprite(1, 1).setKey("chestplateChain");
    public static Item CHAINMAIL_LEGGINGS = new ArmorItem(48, ArmorItem__Tier.CHAIN, 1, 2).setSprite(1, 2).setKey("leggingsChain");
    public static Item CHAINMAIL_BOOTS = new ArmorItem(49, ArmorItem__Tier.CHAIN, 1, 3).setSprite(1, 3).setKey("bootsChain");
    public static Item IRON_HELMET = new ArmorItem(50, ArmorItem__Tier.IRON, 2, 0).setSprite(2, 0).setKey("helmetIron");
    public static Item IRON_CHESTPLATE = new ArmorItem(51, ArmorItem__Tier.IRON, 2, 1).setSprite(2, 1).setKey("chestplateIron");
    public static Item IRON_LEGGINGS = new ArmorItem(52, ArmorItem__Tier.IRON, 2, 2).setSprite(2, 2).setKey("leggingsIron");
    public static Item IRON_BOOTS = new ArmorItem(53, ArmorItem__Tier.IRON, 2, 3).setSprite(2, 3).setKey("bootsIron");
    public static Item DIAMOND_HELMET = new ArmorItem(54, ArmorItem__Tier.DIAMOND, 3, 0).setSprite(3, 0).setKey("helmetDiamond");
    public static Item DIAMOND_CHESTPLATE = new ArmorItem(55, ArmorItem__Tier.DIAMOND, 3, 1).setSprite(3, 1).setKey("chestplateDiamond");
    public static Item DIAMOND_LEGGINGS = new ArmorItem(56, ArmorItem__Tier.DIAMOND, 3, 2).setSprite(3, 2).setKey("leggingsDiamond");
    public static Item DIAMOND_BOOTS = new ArmorItem(57, ArmorItem__Tier.DIAMOND, 3, 3).setSprite(3, 3).setKey("bootsDiamond");
    public static Item GOLDEN_HELMET = new ArmorItem(58, ArmorItem__Tier.GOLD, 4, 0).setSprite(4, 0).setKey("helmetGold");
    public static Item GOLDEN_CHESTPLATE = new ArmorItem(59, ArmorItem__Tier.GOLD, 4, 1).setSprite(4, 1).setKey("chestplateGold");
    public static Item GOLDEN_LEGGINGS = new ArmorItem(60, ArmorItem__Tier.GOLD, 4, 2).setSprite(4, 2).setKey("leggingsGold");
    public static Item GOLDEN_BOOTS = new ArmorItem(61, ArmorItem__Tier.GOLD, 4, 3).setSprite(4, 3).setKey("bootsGold");
    public static Item FLINT = new Item(62).setSprite(6, 0).setKey("flint").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item PORKCHOP = new FoodItem(63, 3, 0.3F, true).setSprite(7, 5).setKey("porkchopRaw");
    public static Item COOKED_PORKCHOP = new FoodItem(64, 8, 0.8F, true).setSprite(8, 5).setKey("porkchopCooked");
    public static Item PAINTING = new DecorationItem(65, PaintingEntity.class).setSprite(10, 1).setKey("painting");
    public static Item GOLDEN_APPLE;
    public static Item SIGN = new SignItem(67).setSprite(10, 2).setKey("sign");
    public static Item WOODEN_DOOR = new DoorItem(68, Material.WOOD).setSprite(11, 2).setKey("doorWood");
    public static Item BUCKET = new BucketItem(69, 0).setSprite(10, 4).setKey("bucket").setMaxStackSize(16);
    public static Item WATER_BUCKET;
    public static Item LAVA_BUCKET;
    public static Item MINECART = new MinecartItem(72, 0).setSprite(7, 8).setKey("minecart");
    public static Item SADDLE = new SaddleItem(73).setSprite(8, 6).setKey("saddle");
    public static Item IRON_DOOR = new DoorItem(74, Material.IRON).setSprite(12, 2).setKey("doorIron");
    public static Item REDSTONE = new RedstoneItem(75).setSprite(8, 3).setKey("redstone").setPotionIngredient(PotionHelper.REDSTONE);
    public static Item SNOWBALL = new SnowballItem(76).setSprite(14, 0).setKey("snowball");
    public static Item BOAT = new BoatItem(77).setSprite(8, 8).setKey("boat");
    public static Item LEATHER = new Item(78).setSprite(7, 6).setKey("leather").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item MILK_BUCKET = new MilkBucketItem(79).setSprite(13, 4).setKey("milk").setRecipeRemainder(BUCKET);
    public static Item BRICK = new Item(80).setSprite(6, 1).setKey("brick").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item CLAY = new Item(81).setSprite(9, 3).setKey("clay").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item REEDS = new PlaceableItem(82, Block.REEDS).setSprite(11, 1).setKey("reeds").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item PAPER = new Item(83).setSprite(10, 3).setKey("paper").setCreativeModeTab(CreativeModeTab.MISC);
    public static Item BOOK = new BookItem(84).setSprite(11, 3).setKey("book").setCreativeModeTab(CreativeModeTab.MISC);
    public static Item SLIMEBALL = new Item(85).setSprite(14, 1).setKey("slimeball").setCreativeModeTab(CreativeModeTab.MISC);
    public static Item CHEST_MINECART = new MinecartItem(86, 1).setSprite(7, 9).setKey("minecartChest");
    public static Item FURNACE_MINECART = new MinecartItem(87, 2).setSprite(7, 10).setKey("minecartFurnace");
    public static Item EGG = new EggItem(88).setSprite(12, 0).setKey("egg");
    public static Item COMPASS = new Item(89).setSprite(6, 3).setKey("compass").setCreativeModeTab(CreativeModeTab.TOOLS);
    public static Item FISHING_ROD = new FishingRodItem(90).setSprite(5, 4).setKey("fishingRod");
    public static Item CLOCK = new Item(91).setSprite(6, 4).setKey("clock").setCreativeModeTab(CreativeModeTab.TOOLS);
    public static Item GLOWSTONE_DUST = new Item(92)
        .setSprite(9, 4)
        .setKey("yellowDust")
        .setPotionIngredient(PotionHelper.GLOWSTONE)
        .setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item FISH = new FoodItem(93, 2, 0.3F, false).setSprite(9, 5).setKey("fishRaw");
    public static Item COOKED_FISH = new FoodItem(94, 5, 0.6F, false).setSprite(10, 5).setKey("fishCooked");
    public static Item DYE = new DyeItem(95).setSprite(14, 4).setKey("dyePowder");
    public static Item BONE = new Item(96).setSprite(12, 1).setKey("bone").setHandheld().setCreativeModeTab(CreativeModeTab.MISC);
    public static Item SUGAR = new Item(97)
        .setSprite(13, 0)
        .setKey("sugar")
        .setPotionIngredient(PotionHelper.SUGAR)
        .setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item CAKE = new PlaceableItem(98, Block.CAKE).setMaxStackSize(1).setSprite(13, 1).setKey("cake").setCreativeModeTab(CreativeModeTab.FOOD);
    public static Item BED = new BedItem(99).setMaxStackSize(1).setSprite(13, 2).setKey("bed");
    public static Item REPEATER = new PlaceableItem(100, Block.REPEATER).setSprite(6, 5).setKey("diode").setCreativeModeTab(CreativeModeTab.REDSTONE);
    public static Item COOKIE = new FoodItem(101, 2, 0.1F, false).setSprite(12, 5).setKey("cookie");
    public static FilledMapItem FILLED_MAP = (FilledMapItem)new FilledMapItem(102).setSprite(12, 3).setKey("map");
    public static ShearsItem SHEARS = (ShearsItem)new ShearsItem(103).setSprite(13, 5).setKey("shears");
    public static Item MELON = new FoodItem(104, 2, 0.3F, false).setSprite(13, 6).setKey("melon");
    public static Item PUMPKIN_SEEDS;
    public static Item MELON_SEEDS;
    public static Item BEEF = new FoodItem(107, 3, 0.3F, true).setSprite(9, 6).setKey("beefRaw");
    public static Item COOKED_BEEF = new FoodItem(108, 8, 0.8F, true).setSprite(10, 6).setKey("beefCooked");
    public static Item CHICKEN;
    public static Item COOKED_CHICKEN = new FoodItem(110, 6, 0.6F, true).setSprite(10, 7).setKey("chickenCooked");
    public static Item ROTTEN_FLESH;
    public static Item ENDER_PEARL = new EnderPearlItem(112).setSprite(11, 6).setKey("enderPearl");
    public static Item BLAZE_ROD = new Item(113).setSprite(12, 6).setKey("blazeRod").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item GHAST_TEAR = new Item(114)
        .setSprite(11, 7)
        .setKey("ghastTear")
        .setPotionIngredient(PotionHelper.GHAST_TEAR)
        .setCreativeModeTab(CreativeModeTab.BREWING);
    public static Item GOLD_NUGGET = new Item(115).setSprite(12, 7).setKey("goldNugget").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item NETHER_WART;
    public static PotionItem POTION = (PotionItem)new PotionItem(117).setSprite(13, 8).setKey("potion");
    public static Item GLASS_BOTTLE = new GlassBottleItem(118).setSprite(12, 8).setKey("glassBottle");
    public static Item SPIDER_EYE;
    public static Item FERMENTED_SPIDER_EYE = new Item(120)
        .setSprite(10, 8)
        .setKey("fermentedSpiderEye")
        .setPotionIngredient(PotionHelper.FERMENTED_SPIDER_EYE)
        .setCreativeModeTab(CreativeModeTab.BREWING);
    public static Item BLAZE_POWDER = new Item(121)
        .setSprite(13, 9)
        .setKey("blazePowder")
        .setPotionIngredient(PotionHelper.BLAZE_POWDER)
        .setCreativeModeTab(CreativeModeTab.BREWING);
    public static Item MAGMA_CREAM = new Item(122)
        .setSprite(13, 10)
        .setKey("magmaCream")
        .setPotionIngredient(PotionHelper.MAGMA_CREAM)
        .setCreativeModeTab(CreativeModeTab.BREWING);
    public static Item BREWING_STAND = new PlaceableItem(123, Block.BREWING_STAND)
        .setSprite(12, 10)
        .setKey("brewingStand")
        .setCreativeModeTab(CreativeModeTab.BREWING);
    public static Item CAULDRON = new PlaceableItem(124, Block.CAULDRON).setSprite(12, 9).setKey("cauldron").setCreativeModeTab(CreativeModeTab.BREWING);
    public static Item EYE_OF_ENDER = new EnderEyeItem(125).setSprite(11, 9).setKey("eyeOfEnder");
    public static Item SPECKLED_MELON = new Item(126)
        .setSprite(9, 8)
        .setKey("speckledMelon")
        .setPotionIngredient(PotionHelper.GLISTERING_MELON)
        .setCreativeModeTab(CreativeModeTab.BREWING);
    public static Item SPAWN_EGG = new SpawnEggItem(127).setSprite(9, 9).setKey("monsterPlacer");
    public static Item EXPERIENCE_BOTTLE = new ExperienceBottleItem(128).setSprite(11, 10).setKey("expBottle");
    public static Item FIRE_CHARGE = new FireChargeItem(129).setSprite(14, 2).setKey("fireball");
    public static Item BOOK_AND_QUILL = new BookAndQuillItem(130).setSprite(11, 11).setKey("writingBook").setCreativeModeTab(CreativeModeTab.MISC);
    public static Item WRITTEN_BOOK = new WrittenBookItem(131).setSprite(12, 11).setKey("writtenBook");
    public static Item EMERALD = new Item(132).setSprite(10, 11).setKey("emerald").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item ITEM_FRAME = new DecorationItem(133, ItemFrameEntity.class).setSprite(14, 12).setKey("frame");
    public static Item FLOWER_POT = new PlaceableItem(134, Block.FLOWER_POT)
        .setSprite(13, 11)
        .setKey("flowerPot")
        .setCreativeModeTab(CreativeModeTab.DECORATIONS);
    public static Item CARROT;
    public static Item POTATO;
    public static Item BAKED_POTATO = new FoodItem(137, 6, 0.6F, false).setSprite(6, 7).setKey("potatoBaked");
    public static Item POISONOUS_POTATO;
    public static EmptyMapItem EMPTY_MAP = (EmptyMapItem)new EmptyMapItem(139).setSprite(13, 12).setKey("emptyMap");
    public static Item GOLDEN_CARROT = new FoodItem(140, 6, 1.2F, false).setSprite(6, 9).setKey("carrotGolden").setPotionIngredient(PotionHelper.GOLDEN_CARROT);
    public static Item SKULL = new SkullItem(141).setKey("skull");
    public static Item CARROT_ON_A_STICK = new CarrotOnAStickItem(142).setSprite(6, 6).setKey("carrotOnAStick");
    public static Item NETHER_STAR = new NetherStarItem(143).setSprite(9, 11).setKey("netherStar").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item PUMPKIN_PIE = new FoodItem(144, 8, 0.3F, false).setSprite(8, 9).setKey("pumpkinPie").setCreativeModeTab(CreativeModeTab.FOOD);
    public static Item FIREWORKS = new FireworksItem(145).setSprite(9, 12).setKey("fireworks");
    public static Item FIREWORKS_CHARGE = new FireworksChargeItem(146).setSprite(10, 12).setKey("fireworksCharge").setCreativeModeTab(CreativeModeTab.MISC);
    public static EnchantedBookItem ENCHANTED_BOOK = (EnchantedBookItem)new EnchantedBookItem(147).setSprite(15, 12).setMaxStackSize(1).setKey("enchantedBook");
    public static Item COMPARATOR = new PlaceableItem(148, Block.COMPARATOR).setSprite(5, 9).setKey("comparator").setCreativeModeTab(CreativeModeTab.REDSTONE);
    public static Item NETHERBRICK = new Item(149).setKey("netherbrick").setSprite(5, 10).setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item QUARTZ = new Item(150).setKey("netherquartz").setSprite(12, 12).setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item RECORD_13 = new MusicDiscItem(2000, "13").setSprite(0, 15).setKey("record");
    public static Item RECORD_CAT = new MusicDiscItem(2001, "cat").setSprite(1, 15).setKey("record");
    public static Item RECORD_BLOCKS = new MusicDiscItem(2002, "blocks").setSprite(2, 15).setKey("record");
    public static Item RECORD_CHIRP = new MusicDiscItem(2003, "chirp").setSprite(3, 15).setKey("record");
    public static Item RECORD_FAR = new MusicDiscItem(2004, "far").setSprite(4, 15).setKey("record");
    public static Item RECORD_MALL = new MusicDiscItem(2005, "mall").setSprite(5, 15).setKey("record");
    public static Item RECORD_MELLOHI = new MusicDiscItem(2006, "mellohi").setSprite(6, 15).setKey("record");
    public static Item RECORD_STAL = new MusicDiscItem(2007, "stal").setSprite(7, 15).setKey("record");
    public static Item RECORD_STRAD = new MusicDiscItem(2008, "strad").setSprite(8, 15).setKey("record");
    public static Item RECORD_WARD = new MusicDiscItem(2009, "ward").setSprite(9, 15).setKey("record");
    public static Item RECORD_11 = new MusicDiscItem(2010, "11").setSprite(10, 15).setKey("record");
    public static Item RECORD_WAIT = new MusicDiscItem(2011, "wait").setSprite(11, 15).setKey("record");
    public final int id;
    protected int maxStackSize = 64;
    private int maxDamage = 0;
    protected int sprite;
    protected boolean handheld = false;
    protected boolean hasCustomData = false;
    private Item recipeRemainder = null;
    private String potionIngredient = null;
    private String key;

    protected Item(int var1) {
        this.id = 256 + var1;
        if (BY_ID[256 + var1] != null) {
            System.out.println("CONFLICT @ " + var1);
        }

        BY_ID[256 + var1] = this;
    }

    public Item setSprite(int var1) {
        this.sprite = var1;
        return this;
    }

    public Item setMaxStackSize(int var1) {
        this.maxStackSize = var1;
        return this;
    }

    public Item setSprite(int var1, int var2) {
        this.sprite = var1 + var2 * 16;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public int getSprite(int var1) {
        return this.sprite;
    }

    @Environment(EnvType.CLIENT)
    public final int getSprite(ItemStack var1) {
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

    public boolean attack(ItemStack var1, MobEntity var2, MobEntity var3) {
        return false;
    }

    public boolean mineBlock(ItemStack var1, World var2, int var3, int var4, int var5, int var6, MobEntity var7) {
        return false;
    }

    public int getAttackDamage(Entity var1) {
        return 1;
    }

    public boolean canMineBlock(Block var1) {
        return false;
    }

    public boolean interact(ItemStack var1, MobEntity var2) {
        return false;
    }

    public Item setHandheld() {
        this.handheld = true;
        return this;
    }

    public Item setKey(String var1) {
        this.key = "item." + var1;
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

    public String getDescription(ItemStack var1) {
        String var2 = this.getTranslationKey(var1);
        return var2 == null ? "" : I18n.translate(var2);
    }

    public String getTranslationKey() {
        return this.key;
    }

    public String getTranslationKey(ItemStack var1) {
        return this.key;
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

    @Environment(EnvType.CLIENT)
    public int getDisplayColor(ItemStack var1, int var2) {
        return 16777215;
    }

    public void tick(ItemStack var1, World var2, Entity var3, int var4, boolean var5) {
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

    public String getName(ItemStack var1) {
        return ("" + Language.getInstance().translateName(this.getDescription(var1))).trim();
    }

    @Environment(EnvType.CLIENT)
    public void addHoverText(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
    }

    @Environment(EnvType.CLIENT)
    public boolean hasEnchantmentGlint(ItemStack var1) {
        return var1.hasEnchantments();
    }

    @Environment(EnvType.CLIENT)
    public Rarity getRarity(ItemStack var1) {
        return var1.hasEnchantments() ? Rarity.RARE : Rarity.COMMON;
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

    public Item setCreativeModeTab(CreativeModeTab var1) {
        this.creativeModeTab = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean isLayered() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public int getSprite(int var1, int var2) {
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

    public boolean canUseOnBlockInAdventureMode() {
        return true;
    }

    public boolean isRepairable(ItemStack var1, ItemStack var2) {
        return false;
    }

    static {
        WHEAT_SEEDS = new WheatSeedsItem(39, Block.WHEAT.id, Block.FARMLAND.id).setSprite(9, 0).setKey("seeds");
        GOLDEN_APPLE = new GoldenAppleItem(66, 4, 1.2F, false)
            .setAlwaysEdible()
            .setStatusEffect(StatusEffect.REGENERATION.id, 5, 0, 1.0F)
            .setSprite(11, 0)
            .setKey("appleGold");
        WATER_BUCKET = new BucketItem(70, Block.FLOWING_WATER.id).setSprite(11, 4).setKey("bucketWater").setRecipeRemainder(BUCKET);
        LAVA_BUCKET = new BucketItem(71, Block.FLOWING_LAVA.id).setSprite(12, 4).setKey("bucketLava").setRecipeRemainder(BUCKET);
        PUMPKIN_SEEDS = new WheatSeedsItem(105, Block.PUMPKIN_STEM.id, Block.FARMLAND.id).setSprite(13, 3).setKey("seeds_pumpkin");
        MELON_SEEDS = new WheatSeedsItem(106, Block.MELON_STEM.id, Block.FARMLAND.id).setSprite(14, 3).setKey("seeds_melon");
        CHICKEN = new FoodItem(109, 2, 0.3F, true).setStatusEffect(StatusEffect.HUNGER.id, 30, 0, 0.3F).setSprite(9, 7).setKey("chickenRaw");
        ROTTEN_FLESH = new FoodItem(111, 4, 0.1F, true).setStatusEffect(StatusEffect.HUNGER.id, 30, 0, 0.8F).setSprite(11, 5).setKey("rottenFlesh");
        NETHER_WART = new WheatSeedsItem(116, Block.NETHER_WART.id, Block.SOUL_SAND.id).setSprite(13, 7).setKey("netherStalkSeeds").setPotionIngredient("+4");
        SPIDER_EYE = new FoodItem(119, 2, 0.8F, false)
            .setStatusEffect(StatusEffect.POISON.id, 5, 0, 1.0F)
            .setSprite(11, 8)
            .setKey("spiderEye")
            .setPotionIngredient(PotionHelper.SPIDER_EYE);
        CARROT = new CropItem(135, 4, 0.6F, Block.CARROTS.id, Block.FARMLAND.id).setSprite(8, 7).setKey("carrots");
        POTATO = new CropItem(136, 1, 0.3F, Block.POTATOES.id, Block.FARMLAND.id).setSprite(7, 7).setKey("potato");
        POISONOUS_POTATO = new FoodItem(138, 2, 0.3F, false).setStatusEffect(StatusEffect.POISON.id, 5, 0, 0.6F).setSprite(6, 8).setKey("potatoPoisonous");
        Stats.initItemStats();
    }
}

