package net.minecraft.item;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectStrings;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Language;
import net.minecraft.util.Rarity;
import net.minecraft.util.UseAction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The Item class provides useful methods and fields for creation of Items.
 *  All items extend the Item class.
 *  The Item class also registers all items.
 * @see net.minecraft.item.Items
 */
public class Item {
    /**
     * The Item's ItemGroup
     */
    private ItemGroup group = null;
    protected static Random RANDOM = new Random();
    public static Item[] ITEMS = new Item[32000];
    public static Item IRON_SHOVEL = new ShovelItem(0, ToolMaterial.IRON).method_3364(2, 5).setName("shovelIron");
    public static Item IRON_PICKAXE = new PickaxeItem(1, ToolMaterial.IRON).method_3364(2, 6).setName("pickaxeIron");
    public static Item IRON_AXE = new AxeItem(2, ToolMaterial.IRON).method_3364(2, 7).setName("hatchetIron");
    public static Item FLINT_AND_STEEL = new FlintAndSteelItem(3).method_3364(5, 0).setName("flintAndSteel");
    public static Item APPLE = new FoodItem(4, 4, 0.3F, false).method_3364(10, 0).setName("apple");
    public static Item field_4349 = new BowItem(5).method_3364(5, 1).setName("bow");
    public static Item ARROW = new Item(6).method_3364(5, 2).setName("arrow").setItemGroup(ItemGroup.COMBAT);
    public static Item COAL = new CoalItem(7).method_3364(7, 0).setName("coal");
    public static Item DIAMOND = new Item(8).method_3364(7, 3).setName("diamond").setItemGroup(ItemGroup.MATERIALS);
    public static Item IRON_INGOT = new Item(9).method_3364(7, 1).setName("ingotIron").setItemGroup(ItemGroup.MATERIALS);
    public static Item GOLD_INGOT = new Item(10).method_3364(7, 2).setName("ingotGold").setItemGroup(ItemGroup.MATERIALS);
    public static Item IRON_SWORD = new SwordItem(11, ToolMaterial.IRON).method_3364(2, 4).setName("swordIron");
    public static Item WOOD_SWORD = new SwordItem(12, ToolMaterial.WOOD).method_3364(0, 4).setName("swordWood");
    public static Item WOOD_SHOVEL = new ShovelItem(13, ToolMaterial.WOOD).method_3364(0, 5).setName("shovelWood");
    public static Item WOOD_PICKAXE = new PickaxeItem(14, ToolMaterial.WOOD).method_3364(0, 6).setName("pickaxeWood");
    public static Item WOOD_AXE = new AxeItem(15, ToolMaterial.WOOD).method_3364(0, 7).setName("hatchetWood");
    public static Item STONE_SWORD = new SwordItem(16, ToolMaterial.STONE).method_3364(1, 4).setName("swordStone");
    public static Item STONE_SHOVEL = new ShovelItem(17, ToolMaterial.STONE).method_3364(1, 5).setName("shovelStone");
    public static Item STONE_PICKAXE = new PickaxeItem(18, ToolMaterial.STONE).method_3364(1, 6).setName("pickaxeStone");
    public static Item STONE_AXE = new AxeItem(19, ToolMaterial.STONE).method_3364(1, 7).setName("hatchetStone");
    public static Item DIAMOND_SWORD = new SwordItem(20, ToolMaterial.DIAMOND).method_3364(3, 4).setName("swordDiamond");
    public static Item DIAMOND_SHOVEL = new ShovelItem(21, ToolMaterial.DIAMOND).method_3364(3, 5).setName("shovelDiamond");
    public static Item DIAMOND_PICKAXE = new PickaxeItem(22, ToolMaterial.DIAMOND).method_3364(3, 6).setName("pickaxeDiamond");
    public static Item DIAMOND_AXE = new AxeItem(23, ToolMaterial.DIAMOND).method_3364(3, 7).setName("hatchetDiamond");
    public static Item STICK = new Item(24).method_3364(5, 3).setHandheld().setName("stick").setItemGroup(ItemGroup.MATERIALS);
    public static Item BOWL = new Item(25).method_3364(7, 4).setName("bowl").setItemGroup(ItemGroup.MATERIALS);
    public static Item MUSHROOM_STEW = new StewItem(26, 6).method_3364(8, 4).setName("mushroomStew");
    public static Item GOLD_SWORD = new SwordItem(27, ToolMaterial.GOLD).method_3364(4, 4).setName("swordGold");
    public static Item GOLD_SHOVEL = new ShovelItem(28, ToolMaterial.GOLD).method_3364(4, 5).setName("shovelGold");
    public static Item GOLD_PICKAXE = new PickaxeItem(29, ToolMaterial.GOLD).method_3364(4, 6).setName("pickaxeGold");
    public static Item GOLD_AXE = new AxeItem(30, ToolMaterial.GOLD).method_3364(4, 7).setName("hatchetGold");
    public static Item STRING = new PlaceableItem(31, Block.TRIPWIRE).method_3364(8, 0).setName("string").setItemGroup(ItemGroup.MATERIALS);
    public static Item FEATHER = new Item(32).method_3364(8, 1).setName("feather").setItemGroup(ItemGroup.MATERIALS);
    public static Item GUNPOWDER = new Item(33)
        .method_3364(8, 2)
        .setName("sulphur")
        .setStatusEffectString(StatusEffectStrings.GUNPOWDER)
        .setItemGroup(ItemGroup.MATERIALS);
    public static Item WOOD_HOE = new HoeItem(34, ToolMaterial.WOOD).method_3364(0, 8).setName("hoeWood");
    public static Item STONE_HOE = new HoeItem(35, ToolMaterial.STONE).method_3364(1, 8).setName("hoeStone");
    public static Item IRON_HOE = new HoeItem(36, ToolMaterial.IRON).method_3364(2, 8).setName("hoeIron");
    public static Item DIAMOND_HOE = new HoeItem(37, ToolMaterial.DIAMOND).method_3364(3, 8).setName("hoeDiamond");
    public static Item GOLD_HOE = new HoeItem(38, ToolMaterial.GOLD).method_3364(4, 8).setName("hoeGold");
    public static Item WHEAT_SEEDS;
    public static Item WHEAT = new Item(40).method_3364(9, 1).setName("wheat").setItemGroup(ItemGroup.MATERIALS);
    public static Item BREAD = new FoodItem(41, 5, 0.6F, false).method_3364(9, 2).setName("bread");
    public static Item HELMET_CLOTH = new ArmorItem(42, ArmorMaterial.CLOTH, 0, 0).method_3364(0, 0).setName("helmetCloth");
    public static Item CHESTPLATE_CLOTH = new ArmorItem(43, ArmorMaterial.CLOTH, 0, 1).method_3364(0, 1).setName("chestplateCloth");
    public static Item LEGGINGS_CLOTH = new ArmorItem(44, ArmorMaterial.CLOTH, 0, 2).method_3364(0, 2).setName("leggingsCloth");
    public static Item BOOTS_CLOTH = new ArmorItem(45, ArmorMaterial.CLOTH, 0, 3).method_3364(0, 3).setName("bootsCloth");
    public static Item HELMET_CHAIN = new ArmorItem(46, ArmorMaterial.CHAIN, 1, 0).method_3364(1, 0).setName("helmetChain");
    public static Item CHESTPLATE_CHAIN = new ArmorItem(47, ArmorMaterial.CHAIN, 1, 1).method_3364(1, 1).setName("chestplateChain");
    public static Item LEGGINGS_CHAIN = new ArmorItem(48, ArmorMaterial.CHAIN, 1, 2).method_3364(1, 2).setName("leggingsChain");
    public static Item BOOTS_CHAIN = new ArmorItem(49, ArmorMaterial.CHAIN, 1, 3).method_3364(1, 3).setName("bootsChain");
    public static Item HELMET_IRON = new ArmorItem(50, ArmorMaterial.IRON, 2, 0).method_3364(2, 0).setName("helmetIron");
    public static Item CHESTPLATE_IRON = new ArmorItem(51, ArmorMaterial.IRON, 2, 1).method_3364(2, 1).setName("chestplateIron");
    public static Item LEGGINGS_IRON = new ArmorItem(52, ArmorMaterial.IRON, 2, 2).method_3364(2, 2).setName("leggingsIron");
    public static Item BOOTS_IRON = new ArmorItem(53, ArmorMaterial.IRON, 2, 3).method_3364(2, 3).setName("bootsIron");
    public static Item HELMET_DIAMOND = new ArmorItem(54, ArmorMaterial.DIAMOND, 3, 0).method_3364(3, 0).setName("helmetDiamond");
    public static Item CHESTPLATE_DIAMOND = new ArmorItem(55, ArmorMaterial.DIAMOND, 3, 1).method_3364(3, 1).setName("chestplateDiamond");
    public static Item LEGGINGS_DIAMOND = new ArmorItem(56, ArmorMaterial.DIAMOND, 3, 2).method_3364(3, 2).setName("leggingsDiamond");
    public static Item BOOTS_DIAMOND = new ArmorItem(57, ArmorMaterial.DIAMOND, 3, 3).method_3364(3, 3).setName("bootsDiamond");
    public static Item HELMET_GOLD = new ArmorItem(58, ArmorMaterial.GOLD, 4, 0).method_3364(4, 0).setName("helmetGold");
    public static Item CHESTPLATE_GOLD = new ArmorItem(59, ArmorMaterial.GOLD, 4, 1).method_3364(4, 1).setName("chestplateGold");
    public static Item LEGGINGS_GOLD = new ArmorItem(60, ArmorMaterial.GOLD, 4, 2).method_3364(4, 2).setName("leggingsGold");
    public static Item BOOTS_GOLD = new ArmorItem(61, ArmorMaterial.GOLD, 4, 3).method_3364(4, 3).setName("bootsGold");
    public static Item FLINT = new Item(62).method_3364(6, 0).setName("flint").setItemGroup(ItemGroup.MATERIALS);
    public static Item PORKCHOP = new FoodItem(63, 3, 0.3F, true).method_3364(7, 5).setName("porkchopRaw");
    public static Item COOKED_PORKCHOP = new FoodItem(64, 8, 0.8F, true).method_3364(8, 5).setName("porkchopCooked");
    public static Item PAINTING = new WallHangableItem(65, PaintingEntity.class).method_3364(10, 1).setName("painting");
    public static Item GOLDEN_APPLE;
    public static Item SIGN = new SignItem(67).method_3364(10, 2).setName("sign");
    public static Item WOODEN_DOOR = new WoodenDoorItem(68, Material.WOOD).method_3364(11, 2).setName("doorWood");
    public static Item BUCKET = new BucketItem(69, 0).method_3364(10, 4).setName("bucket").setMaxCount(16);
    public static Item WATER_BUCKET;
    public static Item LAVA_BUCKET;
    public static Item MINECART = new MinecartItem(72, 0).method_3364(7, 8).setName("minecart");
    public static Item SADDLE = new SaddleItem(73).method_3364(8, 6).setName("saddle");
    public static Item IRON_DOOR = new WoodenDoorItem(74, Material.IRON).method_3364(12, 2).setName("doorIron");
    public static Item REDSTONE = new RedstoneItem(75).method_3364(8, 3).setName("redstone").setStatusEffectString(StatusEffectStrings.REDSTONE);
    public static Item SNOWBALL = new SnowballItem(76).method_3364(14, 0).setName("snowball");
    public static Item BOAT = new BoatItem(77).method_3364(8, 8).setName("boat");
    public static Item LEATHER = new Item(78).method_3364(7, 6).setName("leather").setItemGroup(ItemGroup.MATERIALS);
    public static Item MILK_BUCKET = new MilkBucketItem(79).method_3364(13, 4).setName("milk").setRecipeRemainder(BUCKET);
    public static Item BRICK = new Item(80).method_3364(6, 1).setName("brick").setItemGroup(ItemGroup.MATERIALS);
    public static Item CLAY = new Item(81).method_3364(9, 3).setName("clay").setItemGroup(ItemGroup.MATERIALS);
    public static Item SUGARCANE = new PlaceableItem(82, Block.SUGARCANE).method_3364(11, 1).setName("reeds").setItemGroup(ItemGroup.MATERIALS);
    public static Item PAPER = new Item(83).method_3364(10, 3).setName("paper").setItemGroup(ItemGroup.MISC);
    public static Item BOOK = new BookItem(84).method_3364(11, 3).setName("book").setItemGroup(ItemGroup.MISC);
    public static Item SLIMEBALL = new Item(85).method_3364(14, 1).setName("slimeball").setItemGroup(ItemGroup.MISC);
    public static Item MINECART_CHEST = new MinecartItem(86, 1).method_3364(7, 9).setName("minecartChest");
    public static Item MINECART_FURNACE = new MinecartItem(87, 2).method_3364(7, 10).setName("minecartFurnace");
    public static Item EGG = new EggItem(88).method_3364(12, 0).setName("egg");
    public static Item COMPASS = new Item(89).method_3364(6, 3).setName("compass").setItemGroup(ItemGroup.TOOLS);
    public static Item field_4253 = new FishingRodItem(90).method_3364(5, 4).setName("fishingRod");
    public static Item CLOCK = new Item(91).method_3364(6, 4).setName("clock").setItemGroup(ItemGroup.TOOLS);
    public static Item GLOWSTONE = new Item(92)
        .method_3364(9, 4)
        .setName("yellowDust")
        .setStatusEffectString(StatusEffectStrings.GLOWSTONE)
        .setItemGroup(ItemGroup.MATERIALS);
    public static Item FISH = new FoodItem(93, 2, 0.3F, false).method_3364(9, 5).setName("fishRaw");
    public static Item FISH_COOKED = new FoodItem(94, 5, 0.6F, false).method_3364(10, 5).setName("fishCooked");
    public static Item DYES = new DyeItem(95).method_3364(14, 4).setName("dyePowder");
    public static Item BONE = new Item(96).method_3364(12, 1).setName("bone").setHandheld().setItemGroup(ItemGroup.MISC);
    public static Item SUGAR = new Item(97)
        .method_3364(13, 0)
        .setName("sugar")
        .setStatusEffectString(StatusEffectStrings.SUGAR)
        .setItemGroup(ItemGroup.MATERIALS);
    public static Item CAKE = new PlaceableItem(98, Block.CAKE).setMaxCount(1).method_3364(13, 1).setName("cake").setItemGroup(ItemGroup.FOOD);
    public static Item BED = new BedItem(99).setMaxCount(1).method_3364(13, 2).setName("bed");
    public static Item REDSTONE_LAMP = new PlaceableItem(100, Block.field_447).method_3364(6, 5).setName("diode").setItemGroup(ItemGroup.REDSTONE);
    public static Item COOKIE = new FoodItem(101, 2, 0.1F, false).method_3364(12, 5).setName("cookie");
    public static FilledMapItem MAP = (FilledMapItem)new FilledMapItem(102).method_3364(12, 3).setName("map");
    public static ShearsItem SHEARS = (ShearsItem)new ShearsItem(103).method_3364(13, 5).setName("shears");
    public static Item MELON = new FoodItem(104, 2, 0.3F, false).method_3364(13, 6).setName("melon");
    public static Item PUMPKIN_SEEDS;
    public static Item MELON_SEEDS;
    public static Item MEAT = new FoodItem(107, 3, 0.3F, true).method_3364(9, 6).setName("beefRaw");
    public static Item STEAK = new FoodItem(108, 8, 0.8F, true).method_3364(10, 6).setName("beefCooked");
    public static Item CHICKEN;
    public static Item CHICKEN_COOKED = new FoodItem(110, 6, 0.6F, true).method_3364(10, 7).setName("chickenCooked");
    public static Item ROTTEN_FLESH;
    public static Item ENDER_PEARL = new EnderPearlItem(112).method_3364(11, 6).setName("enderPearl");
    public static Item BLAZE_ROD = new Item(113).method_3364(12, 6).setName("blazeRod").setItemGroup(ItemGroup.MATERIALS);
    public static Item GHAST_TEAR = new Item(114)
        .method_3364(11, 7)
        .setName("ghastTear")
        .setStatusEffectString(StatusEffectStrings.GHAST_TEAR)
        .setItemGroup(ItemGroup.BREWING);
    public static Item GOLD_NUGGET = new Item(115).method_3364(12, 7).setName("goldNugget").setItemGroup(ItemGroup.MATERIALS);
    public static Item NETHER_WART;
    public static PotionItem POTION = (PotionItem)new PotionItem(117).method_3364(13, 8).setName("potion");
    public static Item GLASS_BOTTLE = new GlassBottleItem(118).method_3364(12, 8).setName("glassBottle");
    public static Item SPIDER_EYE;
    public static Item FERMENTED_SPIDER_EYE = new Item(120)
        .method_3364(10, 8)
        .setName("fermentedSpiderEye")
        .setStatusEffectString(StatusEffectStrings.FERMENTED_SPIDER_EYE)
        .setItemGroup(ItemGroup.BREWING);
    public static Item BLAZE_POWDER = new Item(121)
        .method_3364(13, 9)
        .setName("blazePowder")
        .setStatusEffectString(StatusEffectStrings.BLAZE_POWDER)
        .setItemGroup(ItemGroup.BREWING);
    public static Item MAGMA_CREAM = new Item(122)
        .method_3364(13, 10)
        .setName("magmaCream")
        .setStatusEffectString(StatusEffectStrings.MAGMA_CREAM)
        .setItemGroup(ItemGroup.BREWING);
    public static Item BREWING_STAND = new PlaceableItem(123, Block.BREWING_STAND).method_3364(12, 10).setName("brewingStand").setItemGroup(ItemGroup.BREWING);
    public static Item CAULDRON = new PlaceableItem(124, Block.field_419).method_3364(12, 9).setName("cauldron").setItemGroup(ItemGroup.BREWING);
    public static Item EYE_OF_ENDER = new EnderEyeItem(125).method_3364(11, 9).setName("eyeOfEnder");
    public static Item GLISTERING_MELON = new Item(126)
        .method_3364(9, 8)
        .setName("speckledMelon")
        .setStatusEffectString(StatusEffectStrings.GLISTERING_MELON)
        .setItemGroup(ItemGroup.BREWING);
    public static Item SPAWN_EGG = new SpawnEggItem(127).method_3364(9, 9).setName("monsterPlacer");
    public static Item XP_BOTTLE = new ExperienceBottleItem(128).method_3364(11, 10).setName("expBottle");
    public static Item FIREBALL = new FireChargeItem(129).method_3364(14, 2).setName("fireball");
    public static Item WRITABLE_BOOK = new WritableBookItem(130).method_3364(11, 11).setName("writingBook").setItemGroup(ItemGroup.MISC);
    public static Item WRITTEN_BOOK = new WrittenBookItem(131).method_3364(12, 11).setName("writtenBook");
    public static Item EMERALD = new Item(132).method_3364(10, 11).setName("emerald").setItemGroup(ItemGroup.MATERIALS);
    public static Item ITEM_FRAME = new WallHangableItem(133, ItemFrameEntity.class).method_3364(14, 12).setName("frame");
    public static Item FLOWER_POT = new PlaceableItem(134, Block.FLOWER_POT).method_3364(13, 11).setName("flowerPot").setItemGroup(ItemGroup.DECORATIONS);
    public static Item CARROTS;
    public static Item POTATO;
    public static Item BAKED_POTATO = new FoodItem(137, 6, 0.6F, false).method_3364(6, 7).setName("potatoBaked");
    public static Item POISONOUS_POTATO;
    public static EmptyMapItem EMPTY_MAP = (EmptyMapItem)new EmptyMapItem(139).method_3364(13, 12).setName("emptyMap");
    public static Item GOLDEN_CARROT = new FoodItem(140, 6, 1.2F, false)
        .method_3364(6, 9)
        .setName("carrotGolden")
        .setStatusEffectString(StatusEffectStrings.GOLDEN_CARROT);
    public static Item SKULL = new SkullItem(141).setName("skull");
    public static Item CARROT_ON_A_STICK = new CarrotOnAStickItem(142).method_3364(6, 6).setName("carrotOnAStick");
    public static Item NETHER_STAR = new NetherStarItem(143).method_3364(9, 11).setName("netherStar").setItemGroup(ItemGroup.MATERIALS);
    public static Item PUMPKIN_PIE = new FoodItem(144, 8, 0.3F, false).method_3364(8, 9).setName("pumpkinPie").setItemGroup(ItemGroup.FOOD);
    public static Item FIREWORKS = new FireworkItem(145).method_3364(9, 12).setName("fireworks");
    public static Item FIREWORKS_CHARGE = new FireworkChargeItem(146).method_3364(10, 12).setName("fireworksCharge").setItemGroup(ItemGroup.MISC);
    public static EnchantedBookItem ENCHANTED_BOOK = (EnchantedBookItem)new EnchantedBookItem(147).method_3364(15, 12).setMaxCount(1).setName("enchantedBook");
    public static Item RECORD_13 = new MusicDiscItem(2000, "13").method_3364(0, 15).setName("record");
    public static Item RECORD_CAT = new MusicDiscItem(2001, "cat").method_3364(1, 15).setName("record");
    public static Item RECORD_BLOCKS = new MusicDiscItem(2002, "blocks").method_3364(2, 15).setName("record");
    public static Item RECORD_CHIRP = new MusicDiscItem(2003, "chirp").method_3364(3, 15).setName("record");
    public static Item RECORD_FAR = new MusicDiscItem(2004, "far").method_3364(4, 15).setName("record");
    public static Item RECORD_MALL = new MusicDiscItem(2005, "mall").method_3364(5, 15).setName("record");
    public static Item RECORD_MELLOHI = new MusicDiscItem(2006, "mellohi").method_3364(6, 15).setName("record");
    public static Item RECORD_STAL = new MusicDiscItem(2007, "stal").method_3364(7, 15).setName("record");
    public static Item RECORD_STRAD = new MusicDiscItem(2008, "strad").method_3364(8, 15).setName("record");
    public static Item RECORD_WARD = new MusicDiscItem(2009, "ward").method_3364(9, 15).setName("record");
    public static Item RECORD_11 = new MusicDiscItem(2010, "11").method_3364(10, 15).setName("record");
    public static Item RECORD_WAIT = new MusicDiscItem(2011, "wait").method_3364(11, 15).setName("record");
    public final int id;
    /**
     * The maximum stack size of an item
     */
    protected int maxCount = 64;
    /**
     * The maximum durability of an Item
     */
    private int maxDamage = 0;
    protected int field_4310;
    /**
     * Sets whether the item is handheld
     */
    protected boolean handheld = false;
    /**
     * Sets whether the item has durability
     */
    protected boolean damageable = false;
    /**
     * The item's recipe remainder. Used by Buckets and potions.
     * @see net.minecraft.item.PotionItem
     * @see net.minecraft.item.BucketItem
     */
    private Item recipeRemainder = null;
    /**
     * A description of the brewing recipe for their ingredients
     */
    private String statusEffectString = null;
    /**
     * The Item's translation key.
     */
    private String translationKey;

    protected Item(int var1) {
        this.id = 256 + var1;
        if (ITEMS[256 + var1] != null) {
            System.out.println("CONFLICT @ " + var1);
        }

        ITEMS[256 + var1] = this;
    }

    public Item method_3368(int var1) {
        this.field_4310 = var1;
        return this;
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

    public Item method_3364(int var1, int var2) {
        this.field_4310 = var1 + var2 * 16;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public int method_3343(int var1) {
        return this.field_4310;
    }

    @Environment(EnvType.CLIENT)
    public final int method_3378(ItemStack var1) {
        return this.method_3343(var1.getData());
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

    public boolean method_3354(ItemStack var1, MobEntity var2, MobEntity var3) {
        return false;
    }

    public boolean method_3356(ItemStack var1, World var2, int var3, int var4, int var5, int var6, MobEntity var7) {
        return false;
    }

    public int method_3347(Entity var1) {
        return 1;
    }

    public boolean isEffectiveOn(Block var1) {
        return false;
    }

    public boolean method_3353(ItemStack var1, MobEntity var2) {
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

    public Item setName(String var1) {
        this.translationKey = "item." + var1;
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
        return this.translationKey;
    }

    public String getTranslationKey(ItemStack var1) {
        return this.translationKey;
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

    public String getName() {
        return CommonI18n.translate(this.getTranslationKey() + ".name");
    }

    public String getName(ItemStack var1) {
        return CommonI18n.translate(this.getTranslationKey(var1) + ".name");
    }

    @Environment(EnvType.CLIENT)
    public int getDisplayColor(ItemStack var1, int var2) {
        return 16777215;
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

    public String getStatusEffect() {
        return this.statusEffectString;
    }

    public boolean hasStatusEffect() {
        return this.statusEffectString != null;
    }

    public String getDisplayName(ItemStack var1) {
        return ("" + Language.getInstance().getTranslatedName(this.getItemStackTranslatedName(var1))).trim();
    }

    @Environment(EnvType.CLIENT)
    public void appendTooltip(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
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
     * Returns the rarity of the current Item.
     * Used by golden apples, enchanted items and potions.
     * @see net.minecraft.item.AppleItem
     * @see net.minecraft.item.PotionItem
     * @return The rarity of the ItemStack
     * 
     * @param stack the item in an ItemStack form
     */
    @Environment(EnvType.CLIENT)
    public Rarity getRarity(ItemStack var1) {
        return var1.hasEnchantments() ? Rarity.RARE : Rarity.COMMON;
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
        Vec3d var13 = var1.getVectorPool().getOrCreate(var7, var9, var11);
        float var14 = MathHelper.cos(-var6 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var15 = MathHelper.sin(-var6 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var16 = -MathHelper.cos(-var5 * (float) (Math.PI / 180.0));
        float var17 = MathHelper.sin(-var5 * (float) (Math.PI / 180.0));
        float var18 = var15 * var16;
        float var19 = var17;
        float var20 = var14 * var16;
        double var21 = 5.0;
        Vec3d var23 = var13.offset(var18 * var21, var19 * var21, var20 * var21);
        return var1.rayTrace(var13, var23, var3, !var3);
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
    public int method_3369(int var1, int var2) {
        return this.method_3343(var1);
    }

    @Environment(EnvType.CLIENT)
    public void method_3345(int var1, ItemGroup var2, List var3) {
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

    static {
        WHEAT_SEEDS = new SeedItem(39, Block.WHEAT.id, Block.FARMLAND.id).method_3364(9, 0).setName("seeds");
        GOLDEN_APPLE = new AppleItem(66, 4, 1.2F, false)
            .alwaysEdible()
            .setStatusEffect(StatusEffect.REGENERATION.id, 5, 0, 1.0F)
            .method_3364(11, 0)
            .setName("appleGold");
        WATER_BUCKET = new BucketItem(70, Block.field_334.id).method_3364(11, 4).setName("bucketWater").setRecipeRemainder(BUCKET);
        LAVA_BUCKET = new BucketItem(71, Block.field_336.id).method_3364(12, 4).setName("bucketLava").setRecipeRemainder(BUCKET);
        PUMPKIN_SEEDS = new SeedItem(105, Block.PUMPKIN_STEM.id, Block.FARMLAND.id).method_3364(13, 3).setName("seeds_pumpkin");
        MELON_SEEDS = new SeedItem(106, Block.MELON_STEM.id, Block.FARMLAND.id).method_3364(14, 3).setName("seeds_melon");
        CHICKEN = new FoodItem(109, 2, 0.3F, true).setStatusEffect(StatusEffect.HUNGER.id, 30, 0, 0.3F).method_3364(9, 7).setName("chickenRaw");
        ROTTEN_FLESH = new FoodItem(111, 4, 0.1F, true).setStatusEffect(StatusEffect.HUNGER.id, 30, 0, 0.8F).method_3364(11, 5).setName("rottenFlesh");
        NETHER_WART = new SeedItem(116, Block.NETHER_WART.id, Block.SOULSAND.id).method_3364(13, 7).setName("netherStalkSeeds").setStatusEffectString("+4");
        SPIDER_EYE = new FoodItem(119, 2, 0.8F, false)
            .setStatusEffect(StatusEffect.POISON.id, 5, 0, 1.0F)
            .method_3364(11, 8)
            .setName("spiderEye")
            .setStatusEffectString(StatusEffectStrings.POISON);
        CARROTS = new CropItem(135, 4, 0.6F, Block.CARROTS.id, Block.FARMLAND.id).method_3364(8, 7).setName("carrots");
        POTATO = new CropItem(136, 1, 0.3F, Block.POTATOES.id, Block.FARMLAND.id).method_3364(7, 7).setName("potato");
        POISONOUS_POTATO = new FoodItem(138, 2, 0.3F, false).setStatusEffect(StatusEffect.POISON.id, 5, 0, 0.6F).method_3364(6, 8).setName("potatoPoisonous");
        Stats.loadUseStats();
    }
}

