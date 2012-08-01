package net.minecraft.advancement;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.item.Item;

public class AchievementsAndCriterions {
    public static int minColumn;
    public static int minRow;
    public static int maxColumn;
    public static int maxRow;
    public static List ACHIEVEMENTS = new ArrayList();
    /**
     * Achieved when opening the inventory
     */
    public static Achievement TAKING_INVENTORY = new Achievement(0, "openInventory", 0, 0, Item.BOOK, null).localOnly().addStat();
    /**
     * Achieved when logs are broken and picked up
     */
    public static Achievement GETTING_WOOD = new Achievement(1, "mineWood", 2, 1, Block.LOG, TAKING_INVENTORY).addStat();
    /**
     * Achieved when a crafting table is crafted
     */
    public static Achievement BUILD_WORK_BENCH = new Achievement(2, "buildWorkBench", 4, -1, Block.CRAFTING_TABLE, GETTING_WOOD).addStat();
    /**
     * Achieved when a wooden pickaxe is crafted
     */
    public static Achievement BUILD_PICKAXE = new Achievement(3, "buildPickaxe", 4, 2, Item.WOOD_PICKAXE, BUILD_WORK_BENCH).addStat();
    /**
     * Achieved when a furnace is crafted
     */
    public static Achievement BUILD_FURNACE = new Achievement(4, "buildFurnace", 3, 4, Block.LIT_FURNACE, BUILD_PICKAXE).addStat();
    /**
     * Achieved when an iron ingot is acquired
     */
    public static Achievement ACQUIRE_IRON = new Achievement(5, "acquireIron", 1, 4, Item.IRON_INGOT, BUILD_FURNACE).addStat();
    /**
     * Achieved when a wooden hoe is crafted
     */
    public static Achievement BUILD_HOE = new Achievement(6, "buildHoe", 2, -3, Item.WOOD_HOE, BUILD_WORK_BENCH).addStat();
    /**
     * Achieved when bread is crafted
     */
    public static Achievement MAKE_BREAD = new Achievement(7, "makeBread", -1, -3, Item.BREAD, BUILD_HOE).addStat();
    /**
     * Achieved when cake is baked
     */
    public static Achievement BAKE_CAKE = new Achievement(8, "bakeCake", 0, -5, Item.CAKE, BUILD_HOE).addStat();
    /**
     * Achieved when a stone pickaxe is crafted
     */
    public static Achievement BUILD_BETTER_PICKAXE = new Achievement(9, "buildBetterPickaxe", 6, 2, Item.STONE_PICKAXE, BUILD_PICKAXE).addStat();
    /**
     * Achieved when raw fish or raw salmon is cooked
     */
    public static Achievement COOK_FISH = new Achievement(10, "cookFish", 2, 6, Item.FISH_COOKED, BUILD_FURNACE).addStat();
    /**
     * Achieved when the player travels in a minecart
     */
    public static Achievement ON_A_RAIL = new Achievement(11, "onARail", 2, 3, Block.RAIL_BLOCK, ACQUIRE_IRON).challenge().addStat();
    /**
     * Achieved when a sword is crafted
     */
    public static Achievement BUILD_SWORD = new Achievement(12, "buildSword", 6, -1, Item.WOOD_SWORD, BUILD_WORK_BENCH).addStat();
    /**
     * Achieved when an entity is killed
     */
    public static Achievement KILL_ENEMY = new Achievement(13, "killEnemy", 8, -1, Item.BONE, BUILD_SWORD).addStat();
    /**
     * Achieved when a cow is killed for leather
     */
    public static Achievement KILL_COW = new Achievement(14, "killCow", 7, -3, Item.LEATHER, BUILD_SWORD).addStat();
    /**
     * Achieved when a player rides a pig off a cliff
     */
    public static Achievement FLY_PIG = new Achievement(15, "flyPig", 8, -4, Item.SADDLE, KILL_COW).challenge().addStat();
    /**
     * Achieved when a skeleton is shot from more than 50 metres away
     */
    public static Achievement SNIPE_SKELETON = new Achievement(16, "snipeSkeleton", 7, 0, Item.field_4349, KILL_ENEMY).challenge().addStat();
    /**
     * Achieved when a diamond is acquired
     */
    public static Achievement DIAMONDS = new Achievement(17, "diamonds", -1, 5, Item.DIAMOND, ACQUIRE_IRON).addStat();
    /**
     * Achieved when a nether portal is made
     */
    public static Achievement PORTAL = new Achievement(18, "portal", -1, 7, Block.OBSIDIAN, DIAMONDS).addStat();
    /**
     * Achieved when a ghast is killed by its own fireball
     */
    public static Achievement GHAST = new Achievement(19, "ghast", -4, 8, Item.GHAST_TEAR, PORTAL).challenge().addStat();
    /**
     * Achieved when a blaze rod is acquired
     */
    public static Achievement BLAZE_ROD = new Achievement(20, "blazeRod", 0, 9, Item.BLAZE_ROD, PORTAL).addStat();
    /**
     * Achieved when a potion is brewed
     */
    public static Achievement POTION = new Achievement(21, "potion", 2, 8, Item.POTION, BLAZE_ROD).addStat();
    /**
     * Achieved when the player enters the end
     */
    public static Achievement THE_END = new Achievement(22, "theEnd", 3, 10, Item.EYE_OF_ENDER, BLAZE_ROD).challenge().addStat();
    /**
     * Achieved when the player kills the enderdragon
     */
    public static Achievement THE_END_2 = new Achievement(23, "theEnd2", 4, 13, Block.DRAGON_EGG, THE_END).challenge().addStat();
    /**
     * Achieved when an item is enchanted
     */
    public static Achievement ENCHANTMENTS = new Achievement(24, "enchantments", -4, 4, Block.ENCHANTING_TABLE, DIAMONDS).addStat();
    /**
     * Achieved when 18 points (nine hearts) of damage is dealt by a single strike
     */
    public static Achievement OVERKILL = new Achievement(25, "overkill", -4, 1, Item.DIAMOND_SWORD, ENCHANTMENTS).challenge().addStat();
    /**
     * Achieved when bookshelves are placed around an enchanting table
     */
    public static Achievement BOOKCASE = new Achievement(26, "bookcase", -3, 6, Block.BOOKSHELF, ENCHANTMENTS).addStat();

    public static void load() {
    }

    static {
        System.out.println(ACHIEVEMENTS.size() + " achievements");
    }
}

