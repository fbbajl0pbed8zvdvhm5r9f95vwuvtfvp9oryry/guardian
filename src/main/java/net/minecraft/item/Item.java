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
    public static Item IRON_SHOVEL = new ShovelItem(0, Item__Tier.IRON).setKey("shovelIron");
    public static Item IRON_PICKAXE = new PickaxeItem(1, Item__Tier.IRON).setKey("pickaxeIron");
    public static Item IRON_AXE = new AxeItem(2, Item__Tier.IRON).setKey("hatchetIron");
    public static Item FLINT_AND_STEEL = new FlintAndSteelItem(3).setKey("flintAndSteel");
    public static Item APPLE = new FoodItem(4, 4, 0.3F, false).setKey("apple");
    public static BowItem BOW = (BowItem)new BowItem(5).setKey("bow");
    public static Item ARROW = new Item(6).setKey("arrow").setCreativeModeTab(CreativeModeTab.COMBAT);
    public static Item COAL = new CoalItem(7).setKey("coal");
    public static Item DIAMOND = new Item(8).setKey("diamond").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item IRON_INGOT = new Item(9).setKey("ingotIron").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item GOLD_INGOT = new Item(10).setKey("ingotGold").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item IRON_SWORD = new SwordItem(11, Item__Tier.IRON).setKey("swordIron");
    public static Item WOODEN_SWORD = new SwordItem(12, Item__Tier.WOOD).setKey("swordWood");
    public static Item WOODEN_SHOVEL = new ShovelItem(13, Item__Tier.WOOD).setKey("shovelWood");
    public static Item WOODEN_PICKAXE = new PickaxeItem(14, Item__Tier.WOOD).setKey("pickaxeWood");
    public static Item WOODEN_AXE = new AxeItem(15, Item__Tier.WOOD).setKey("hatchetWood");
    public static Item STONE_SWORD = new SwordItem(16, Item__Tier.STONE).setKey("swordStone");
    public static Item STONE_SHOVEL = new ShovelItem(17, Item__Tier.STONE).setKey("shovelStone");
    public static Item STONE_PICKAXE = new PickaxeItem(18, Item__Tier.STONE).setKey("pickaxeStone");
    public static Item STONE_AXE = new AxeItem(19, Item__Tier.STONE).setKey("hatchetStone");
    public static Item DIAMOND_SWORD = new SwordItem(20, Item__Tier.DIAMOND).setKey("swordDiamond");
    public static Item DIAMOND_SHOVEL = new ShovelItem(21, Item__Tier.DIAMOND).setKey("shovelDiamond");
    public static Item DIAMOND_PICKAXE = new PickaxeItem(22, Item__Tier.DIAMOND).setKey("pickaxeDiamond");
    public static Item DIAMOND_AXE = new AxeItem(23, Item__Tier.DIAMOND).setKey("hatchetDiamond");
    public static Item STICK = new Item(24).setHandheld().setKey("stick").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item BOWL = new Item(25).setKey("bowl").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item MUSHROOM_STEW = new StewItem(26, 6).setKey("mushroomStew");
    public static Item GOLDEN_SWORD = new SwordItem(27, Item__Tier.GOLD).setKey("swordGold");
    public static Item GOLDEN_SHOVEL = new ShovelItem(28, Item__Tier.GOLD).setKey("shovelGold");
    public static Item GOLDEN_PICKAXE = new PickaxeItem(29, Item__Tier.GOLD).setKey("pickaxeGold");
    public static Item GOLDEN_AXE = new AxeItem(30, Item__Tier.GOLD).setKey("hatchetGold");
    public static Item STRING = new PlaceableItem(31, Block.TRIPWIRE).setKey("string").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item FEATHER = new Item(32).setKey("feather").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item GUNPOWDER = new Item(33).setKey("sulphur").setPotionIngredient(PotionHelper.GUNPOWDER).setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item WOODEN_HOE = new HoeItem(34, Item__Tier.WOOD).setKey("hoeWood");
    public static Item STONE_HOE = new HoeItem(35, Item__Tier.STONE).setKey("hoeStone");
    public static Item IRON_HOE = new HoeItem(36, Item__Tier.IRON).setKey("hoeIron");
    public static Item DIAMOND_HOE = new HoeItem(37, Item__Tier.DIAMOND).setKey("hoeDiamond");
    public static Item GOLDEN_HOE = new HoeItem(38, Item__Tier.GOLD).setKey("hoeGold");
    public static Item WHEAT_SEEDS;
    public static Item WHEAT = new Item(40).setKey("wheat").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item BREAD = new FoodItem(41, 5, 0.6F, false).setKey("bread");
    public static ArmorItem LEATHER_HELMET = (ArmorItem)new ArmorItem(42, ArmorItem__Tier.CLOTH, 0, 0).setKey("helmetCloth");
    public static ArmorItem LEATHER_CHESTPLATE = (ArmorItem)new ArmorItem(43, ArmorItem__Tier.CLOTH, 0, 1).setKey("chestplateCloth");
    public static ArmorItem LEATHER_LEGGINGS = (ArmorItem)new ArmorItem(44, ArmorItem__Tier.CLOTH, 0, 2).setKey("leggingsCloth");
    public static ArmorItem LEATHER_BOOTS = (ArmorItem)new ArmorItem(45, ArmorItem__Tier.CLOTH, 0, 3).setKey("bootsCloth");
    public static ArmorItem CHAINMAIL_HELMET = (ArmorItem)new ArmorItem(46, ArmorItem__Tier.CHAIN, 1, 0).setKey("helmetChain");
    public static ArmorItem CHAINMAIL_CHESTPLATE = (ArmorItem)new ArmorItem(47, ArmorItem__Tier.CHAIN, 1, 1).setKey("chestplateChain");
    public static ArmorItem CHAINMAIL_LEGGINGS = (ArmorItem)new ArmorItem(48, ArmorItem__Tier.CHAIN, 1, 2).setKey("leggingsChain");
    public static ArmorItem CHAINMAIL_BOOTS = (ArmorItem)new ArmorItem(49, ArmorItem__Tier.CHAIN, 1, 3).setKey("bootsChain");
    public static ArmorItem IRON_HELMET = (ArmorItem)new ArmorItem(50, ArmorItem__Tier.IRON, 2, 0).setKey("helmetIron");
    public static ArmorItem IRON_CHESTPLATE = (ArmorItem)new ArmorItem(51, ArmorItem__Tier.IRON, 2, 1).setKey("chestplateIron");
    public static ArmorItem IRON_LEGGINGS = (ArmorItem)new ArmorItem(52, ArmorItem__Tier.IRON, 2, 2).setKey("leggingsIron");
    public static ArmorItem IRON_BOOTS = (ArmorItem)new ArmorItem(53, ArmorItem__Tier.IRON, 2, 3).setKey("bootsIron");
    public static ArmorItem DIAMOND_HELMET = (ArmorItem)new ArmorItem(54, ArmorItem__Tier.DIAMOND, 3, 0).setKey("helmetDiamond");
    public static ArmorItem DIAMOND_CHESTPLATE = (ArmorItem)new ArmorItem(55, ArmorItem__Tier.DIAMOND, 3, 1).setKey("chestplateDiamond");
    public static ArmorItem DIAMOND_LEGGINGS = (ArmorItem)new ArmorItem(56, ArmorItem__Tier.DIAMOND, 3, 2).setKey("leggingsDiamond");
    public static ArmorItem DIAMOND_BOOTS = (ArmorItem)new ArmorItem(57, ArmorItem__Tier.DIAMOND, 3, 3).setKey("bootsDiamond");
    public static ArmorItem GOLDEN_HELMET = (ArmorItem)new ArmorItem(58, ArmorItem__Tier.GOLD, 4, 0).setKey("helmetGold");
    public static ArmorItem GOLDEN_CHESTPLATE = (ArmorItem)new ArmorItem(59, ArmorItem__Tier.GOLD, 4, 1).setKey("chestplateGold");
    public static ArmorItem GOLDEN_LEGGINGS = (ArmorItem)new ArmorItem(60, ArmorItem__Tier.GOLD, 4, 2).setKey("leggingsGold");
    public static ArmorItem GOLDEN_BOOTS = (ArmorItem)new ArmorItem(61, ArmorItem__Tier.GOLD, 4, 3).setKey("bootsGold");
    public static Item FLINT = new Item(62).setKey("flint").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item PORKCHOP = new FoodItem(63, 3, 0.3F, true).setKey("porkchopRaw");
    public static Item COOKED_PORKCHOP = new FoodItem(64, 8, 0.8F, true).setKey("porkchopCooked");
    public static Item PAINTING = new DecorationItem(65, PaintingEntity.class).setKey("painting");
    public static Item GOLDEN_APPLE;
    public static Item SIGN = new SignItem(67).setKey("sign");
    public static Item WOODEN_DOOR = new DoorItem(68, Material.WOOD).setKey("doorWood");
    public static Item BUCKET = new BucketItem(69, 0).setKey("bucket").setMaxStackSize(16);
    public static Item WATER_BUCKET;
    public static Item LAVA_BUCKET;
    public static Item MINECART = new MinecartItem(72, 0).setKey("minecart");
    public static Item SADDLE = new SaddleItem(73).setKey("saddle");
    public static Item IRON_DOOR = new DoorItem(74, Material.IRON).setKey("doorIron");
    public static Item REDSTONE = new RedstoneItem(75).setKey("redstone").setPotionIngredient(PotionHelper.REDSTONE);
    public static Item SNOWBALL = new SnowballItem(76).setKey("snowball");
    public static Item BOAT = new BoatItem(77).setKey("boat");
    public static Item LEATHER = new Item(78).setKey("leather").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item MILK_BUCKET = new MilkBucketItem(79).setKey("milk").setRecipeRemainder(BUCKET);
    public static Item BRICK = new Item(80).setKey("brick").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item CLAY = new Item(81).setKey("clay").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item REEDS = new PlaceableItem(82, Block.REEDS).setKey("reeds").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item PAPER = new Item(83).setKey("paper").setCreativeModeTab(CreativeModeTab.MISC);
    public static Item BOOK = new BookItem(84).setKey("book").setCreativeModeTab(CreativeModeTab.MISC);
    public static Item SLIMEBALL = new Item(85).setKey("slimeball").setCreativeModeTab(CreativeModeTab.MISC);
    public static Item CHEST_MINECART = new MinecartItem(86, 1).setKey("minecartChest");
    public static Item FURNACE_MINECART = new MinecartItem(87, 2).setKey("minecartFurnace");
    public static Item EGG = new EggItem(88).setKey("egg");
    public static Item COMPASS = new Item(89).setKey("compass").setCreativeModeTab(CreativeModeTab.TOOLS);
    public static FishingRodItem FISHING_ROD = (FishingRodItem)new FishingRodItem(90).setKey("fishingRod");
    public static Item CLOCK = new Item(91).setKey("clock").setCreativeModeTab(CreativeModeTab.TOOLS);
    public static Item GLOWSTONE_DUST = new Item(92)
        .setKey("yellowDust")
        .setPotionIngredient(PotionHelper.GLOWSTONE)
        .setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item FISH = new FoodItem(93, 2, 0.3F, false).setKey("fishRaw");
    public static Item COOKED_FISH = new FoodItem(94, 5, 0.6F, false).setKey("fishCooked");
    public static Item DYE = new DyeItem(95).setKey("dyePowder");
    public static Item BONE = new Item(96).setKey("bone").setHandheld().setCreativeModeTab(CreativeModeTab.MISC);
    public static Item SUGAR = new Item(97).setKey("sugar").setPotionIngredient(PotionHelper.SUGAR).setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item CAKE = new PlaceableItem(98, Block.CAKE).setMaxStackSize(1).setKey("cake").setCreativeModeTab(CreativeModeTab.FOOD);
    public static Item BED = new BedItem(99).setMaxStackSize(1).setKey("bed");
    public static Item REPEATER = new PlaceableItem(100, Block.REPEATER).setKey("diode").setCreativeModeTab(CreativeModeTab.REDSTONE);
    public static Item COOKIE = new FoodItem(101, 2, 0.1F, false).setKey("cookie");
    public static FilledMapItem FILLED_MAP = (FilledMapItem)new FilledMapItem(102).setKey("map");
    public static ShearsItem SHEARS = (ShearsItem)new ShearsItem(103).setKey("shears");
    public static Item MELON = new FoodItem(104, 2, 0.3F, false).setKey("melon");
    public static Item PUMPKIN_SEEDS;
    public static Item MELON_SEEDS;
    public static Item BEEF = new FoodItem(107, 3, 0.3F, true).setKey("beefRaw");
    public static Item COOKED_BEEF = new FoodItem(108, 8, 0.8F, true).setKey("beefCooked");
    public static Item CHICKEN;
    public static Item COOKED_CHICKEN = new FoodItem(110, 6, 0.6F, true).setKey("chickenCooked");
    public static Item ROTTEN_FLESH;
    public static Item ENDER_PEARL = new EnderPearlItem(112).setKey("enderPearl");
    public static Item BLAZE_ROD = new Item(113).setKey("blazeRod").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item GHAST_TEAR = new Item(114).setKey("ghastTear").setPotionIngredient(PotionHelper.GHAST_TEAR).setCreativeModeTab(CreativeModeTab.BREWING);
    public static Item GOLD_NUGGET = new Item(115).setKey("goldNugget").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item NETHER_WART;
    public static PotionItem POTION = (PotionItem)new PotionItem(117).setKey("potion");
    public static Item GLASS_BOTTLE = new GlassBottleItem(118).setKey("glassBottle");
    public static Item SPIDER_EYE;
    public static Item FERMENTED_SPIDER_EYE = new Item(120)
        .setKey("fermentedSpiderEye")
        .setPotionIngredient(PotionHelper.FERMENTED_SPIDER_EYE)
        .setCreativeModeTab(CreativeModeTab.BREWING);
    public static Item BLAZE_POWDER = new Item(121)
        .setKey("blazePowder")
        .setPotionIngredient(PotionHelper.BLAZE_POWDER)
        .setCreativeModeTab(CreativeModeTab.BREWING);
    public static Item MAGMA_CREAM = new Item(122)
        .setKey("magmaCream")
        .setPotionIngredient(PotionHelper.MAGMA_CREAM)
        .setCreativeModeTab(CreativeModeTab.BREWING);
    public static Item BREWING_STAND = new PlaceableItem(123, Block.BREWING_STAND).setKey("brewingStand").setCreativeModeTab(CreativeModeTab.BREWING);
    public static Item CAULDRON = new PlaceableItem(124, Block.CAULDRON).setKey("cauldron").setCreativeModeTab(CreativeModeTab.BREWING);
    public static Item EYE_OF_ENDER = new EnderEyeItem(125).setKey("eyeOfEnder");
    public static Item SPECKLED_MELON = new Item(126)
        .setKey("speckledMelon")
        .setPotionIngredient(PotionHelper.GLISTERING_MELON)
        .setCreativeModeTab(CreativeModeTab.BREWING);
    public static Item SPAWN_EGG = new SpawnEggItem(127).setKey("monsterPlacer");
    public static Item EXPERIENCE_BOTTLE = new ExperienceBottleItem(128).setKey("expBottle");
    public static Item FIRE_CHARGE = new FireChargeItem(129).setKey("fireball");
    public static Item BOOK_AND_QUILL = new BookAndQuillItem(130).setKey("writingBook").setCreativeModeTab(CreativeModeTab.MISC);
    public static Item WRITTEN_BOOK = new WrittenBookItem(131).setKey("writtenBook");
    public static Item EMERALD = new Item(132).setKey("emerald").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item ITEM_FRAME = new DecorationItem(133, ItemFrameEntity.class).setKey("frame");
    public static Item FLOWER_POT = new PlaceableItem(134, Block.FLOWER_POT).setKey("flowerPot").setCreativeModeTab(CreativeModeTab.DECORATIONS);
    public static Item CARROT;
    public static Item POTATO;
    public static Item BAKED_POTATO = new FoodItem(137, 6, 0.6F, false).setKey("potatoBaked");
    public static Item POISONOUS_POTATO;
    public static EmptyMapItem EMPTY_MAP = (EmptyMapItem)new EmptyMapItem(139).setKey("emptyMap");
    public static Item GOLDEN_CARROT = new FoodItem(140, 6, 1.2F, false).setKey("carrotGolden").setPotionIngredient(PotionHelper.GOLDEN_CARROT);
    public static Item SKULL = new SkullItem(141).setKey("skull");
    public static Item CARROT_ON_A_STICK = new CarrotOnAStickItem(142).setKey("carrotOnAStick");
    public static Item NETHER_STAR = new NetherStarItem(143).setKey("netherStar").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item PUMPKIN_PIE = new FoodItem(144, 8, 0.3F, false).setKey("pumpkinPie").setCreativeModeTab(CreativeModeTab.FOOD);
    public static Item FIREWORKS = new FireworksItem(145).setKey("fireworks");
    public static Item FIREWORKS_CHARGE = new FireworksChargeItem(146).setKey("fireworksCharge").setCreativeModeTab(CreativeModeTab.MISC);
    public static EnchantedBookItem ENCHANTED_BOOK = (EnchantedBookItem)new EnchantedBookItem(147).setMaxStackSize(1).setKey("enchantedBook");
    public static Item COMPARATOR = new PlaceableItem(148, Block.COMPARATOR).setKey("comparator").setCreativeModeTab(CreativeModeTab.REDSTONE);
    public static Item NETHERBRICK = new Item(149).setKey("netherbrick").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item QUARTZ = new Item(150).setKey("netherquartz").setCreativeModeTab(CreativeModeTab.MATERIALS);
    public static Item TNT_MINECART = new MinecartItem(151, 3).setKey("minecartTnt");
    public static Item HOPPER_MINECART = new MinecartItem(152, 5).setKey("minecartHopper");
    public static Item IRON_HORSE_ARMOR = new Item(161).setKey("horsearmormetal").setMaxStackSize(1).setCreativeModeTab(CreativeModeTab.MISC);
    public static Item GOLDEN_HORSE_ARMOR = new Item(162).setKey("horsearmorgold").setMaxStackSize(1).setCreativeModeTab(CreativeModeTab.MISC);
    public static Item DIAMOND_HORSE_ARMOR = new Item(163).setKey("horsearmordiamond").setMaxStackSize(1).setCreativeModeTab(CreativeModeTab.MISC);
    public static Item LEAD = new LeadItem(164).setKey("leash");
    public static Item NAME_TAG = new NameTagItem(165).setKey("nameTag");
    public static Item RECORD_13 = new MusicDiscItem(2000, "13").setKey("record");
    public static Item RECORD_CAT = new MusicDiscItem(2001, "cat").setKey("record");
    public static Item RECORD_BLOCKS = new MusicDiscItem(2002, "blocks").setKey("record");
    public static Item RECORD_CHIRP = new MusicDiscItem(2003, "chirp").setKey("record");
    public static Item RECORD_FAR = new MusicDiscItem(2004, "far").setKey("record");
    public static Item RECORD_MALL = new MusicDiscItem(2005, "mall").setKey("record");
    public static Item RECORD_MELLOHI = new MusicDiscItem(2006, "mellohi").setKey("record");
    public static Item RECORD_STAL = new MusicDiscItem(2007, "stal").setKey("record");
    public static Item RECORD_STRAD = new MusicDiscItem(2008, "strad").setKey("record");
    public static Item RECORD_WARD = new MusicDiscItem(2009, "ward").setKey("record");
    public static Item RECORD_11 = new MusicDiscItem(2010, "11").setKey("record");
    public static Item RECORD_WAIT = new MusicDiscItem(2011, "wait").setKey("record");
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
        this.sprite = var1.registerSprite(this.key);
    }

    static {
        WHEAT_SEEDS = new WheatSeedsItem(39, Block.WHEAT.id, Block.FARMLAND.id).setKey("seeds");
        GOLDEN_APPLE = new GoldenAppleItem(66, 4, 1.2F, false).setAlwaysEdible().setStatusEffect(StatusEffect.REGENERATION.id, 10, 1, 1.0F).setKey("appleGold");
        WATER_BUCKET = new BucketItem(70, Block.FLOWING_WATER.id).setKey("bucketWater").setRecipeRemainder(BUCKET);
        LAVA_BUCKET = new BucketItem(71, Block.FLOWING_LAVA.id).setKey("bucketLava").setRecipeRemainder(BUCKET);
        PUMPKIN_SEEDS = new WheatSeedsItem(105, Block.PUMPKIN_STEM.id, Block.FARMLAND.id).setKey("seeds_pumpkin");
        MELON_SEEDS = new WheatSeedsItem(106, Block.MELON_STEM.id, Block.FARMLAND.id).setKey("seeds_melon");
        CHICKEN = new FoodItem(109, 2, 0.3F, true).setStatusEffect(StatusEffect.HUNGER.id, 30, 0, 0.3F).setKey("chickenRaw");
        ROTTEN_FLESH = new FoodItem(111, 4, 0.1F, true).setStatusEffect(StatusEffect.HUNGER.id, 30, 0, 0.8F).setKey("rottenFlesh");
        NETHER_WART = new WheatSeedsItem(116, Block.NETHER_WART.id, Block.SOUL_SAND.id).setKey("netherStalkSeeds").setPotionIngredient("+4");
        SPIDER_EYE = new FoodItem(119, 2, 0.8F, false)
            .setStatusEffect(StatusEffect.POISON.id, 5, 0, 1.0F)
            .setKey("spiderEye")
            .setPotionIngredient(PotionHelper.SPIDER_EYE);
        CARROT = new CropItem(135, 4, 0.6F, Block.CARROTS.id, Block.FARMLAND.id).setKey("carrots");
        POTATO = new CropItem(136, 1, 0.3F, Block.POTATOES.id, Block.FARMLAND.id).setKey("potato");
        POISONOUS_POTATO = new FoodItem(138, 2, 0.3F, false).setStatusEffect(StatusEffect.POISON.id, 5, 0, 0.6F).setKey("potatoPoisonous");
        Stats.initItemStats();
    }
}

