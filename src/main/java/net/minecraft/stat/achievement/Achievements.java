package net.minecraft.stat.achievement;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.item.Item;

public class Achievements {
    public static int minColumn;
    public static int minRow;
    public static int maxColumn;
    public static int maxRow;
    public static List<AchievementStat> ALL = new ArrayList<>();
    public static AchievementStat OPEN_INVENTORY = new AchievementStat(0, "openInventory", 0, 0, Item.BOOK, null).setLocal().register();
    public static AchievementStat GET_LOG = new AchievementStat(1, "mineWood", 2, 1, Block.LOG, OPEN_INVENTORY).register();
    public static AchievementStat CRAFT_CRAFTING_TABLE = new AchievementStat(2, "buildWorkBench", 4, -1, Block.CRAFTING_TABLE, GET_LOG).register();
    public static AchievementStat CRAFT_PICKAXE = new AchievementStat(3, "buildPickaxe", 4, 2, Item.WOODEN_PICKAXE, CRAFT_CRAFTING_TABLE).register();
    public static AchievementStat CRAFT_FURNACE = new AchievementStat(4, "buildFurnace", 3, 4, Block.LIT_FURNACE, CRAFT_PICKAXE).register();
    public static AchievementStat GET_IRON_INGOT = new AchievementStat(5, "acquireIron", 1, 4, Item.IRON_INGOT, CRAFT_FURNACE).register();
    public static AchievementStat CRAFT_WOODEN_HOE = new AchievementStat(6, "buildHoe", 2, -3, Item.WOODEN_HOE, CRAFT_CRAFTING_TABLE).register();
    public static AchievementStat CRAFT_BREAD = new AchievementStat(7, "makeBread", -1, -3, Item.BREAD, CRAFT_WOODEN_HOE).register();
    public static AchievementStat CRAFT_CAKE = new AchievementStat(8, "bakeCake", 0, -5, Item.CAKE, CRAFT_WOODEN_HOE).register();
    public static AchievementStat CRAFT_BETTER_PICKAXE = new AchievementStat(9, "buildBetterPickaxe", 6, 2, Item.STONE_PICKAXE, CRAFT_PICKAXE).register();
    public static AchievementStat COOK_FISH = new AchievementStat(10, "cookFish", 2, 6, Item.COOKED_FISH, CRAFT_FURNACE).register();
    public static AchievementStat TRAVEL_KILOMETER_BY_MINECART = new AchievementStat(11, "onARail", 2, 3, Block.RAIL, GET_IRON_INGOT).setChallenge().register();
    public static AchievementStat CRAFT_SWORD = new AchievementStat(12, "buildSword", 6, -1, Item.WOODEN_SWORD, CRAFT_CRAFTING_TABLE).register();
    public static AchievementStat KILL_ENEMY = new AchievementStat(13, "killEnemy", 8, -1, Item.BONE, CRAFT_SWORD).register();
    public static AchievementStat KILL_COW = new AchievementStat(14, "killCow", 7, -3, Item.LEATHER, CRAFT_SWORD).register();
    public static AchievementStat RIDE_PIG_OFF_CLIFF = new AchievementStat(15, "flyPig", 8, -4, Item.SADDLE, KILL_COW).setChallenge().register();
    public static AchievementStat KILL_SKELETON_FROM_DISTANCE = new AchievementStat(16, "snipeSkeleton", 7, 0, Item.BOW, KILL_ENEMY).setChallenge().register();
    public static AchievementStat GET_DIAMOND = new AchievementStat(17, "diamonds", -1, 5, Item.DIAMOND, GET_IRON_INGOT).register();
    public static AchievementStat ENTER_THE_NETHER = new AchievementStat(18, "portal", -1, 7, Block.OBSIDIAN, GET_DIAMOND).register();
    public static AchievementStat KILL_GHAST_WITH_FIREBALL = new AchievementStat(19, "ghast", -4, 8, Item.GHAST_TEAR, ENTER_THE_NETHER)
        .setChallenge()
        .register();
    public static AchievementStat GET_BLAZE_ROD = new AchievementStat(20, "blazeRod", 0, 9, Item.BLAZE_ROD, ENTER_THE_NETHER).register();
    public static AchievementStat BREW_POTION = new AchievementStat(21, "potion", 2, 8, Item.POTION, GET_BLAZE_ROD).register();
    public static AchievementStat ENTER_THE_END = new AchievementStat(22, "theEnd", 3, 10, Item.EYE_OF_ENDER, GET_BLAZE_ROD).setChallenge().register();
    public static AchievementStat LEAVE_THE_END = new AchievementStat(23, "theEnd2", 4, 13, Block.DRAGON_EGG, ENTER_THE_END).setChallenge().register();
    public static AchievementStat CRAFT_ENCHANTING_TABLE = new AchievementStat(24, "enchantments", -4, 4, Block.ENCHANTING_TABLE, GET_DIAMOND).register();
    public static AchievementStat DEAL_OVERKILL_DAMAGE = new AchievementStat(25, "overkill", -4, 1, Item.DIAMOND_SWORD, CRAFT_ENCHANTING_TABLE)
        .setChallenge()
        .register();
    public static AchievementStat CRAFT_BOOKSHELF = new AchievementStat(26, "bookcase", -3, 6, Block.BOOKSHELF, CRAFT_ENCHANTING_TABLE).register();

    public static void init() {
    }

    static {
        System.out.println(ALL.size() + " achievements");
    }
}

