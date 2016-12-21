package net.minecraft.advancement;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.PotionUtil;
import net.minecraft.potion.Potions;
import net.minecraft.util.JsonSet;

public class AchievementsAndCriterions {
    public static int minColumn;
    public static int minRow;
    public static int maxColumn;
    public static int maxRow;
    public static final List<Achievement> ACHIEVEMENTS = Lists.newArrayList();
    /**
     * Achieved when opening the inventory
     */
    public static final Achievement TAKING_INVENTORY = new Achievement("achievement.openInventory", "openInventory", 0, 0, Items.BOOK, null)
        .localOnly()
        .addStat();
    /**
     * Achieved when logs are broken and picked up
     */
    public static final Achievement GETTING_WOOD = new Achievement("achievement.mineWood", "mineWood", 2, 1, Blocks.LOG, TAKING_INVENTORY).addStat();
    /**
     * Achieved when a crafting table is crafted
     */
    public static final Achievement BUILD_WORK_BENCH = new Achievement(
            "achievement.buildWorkBench", "buildWorkBench", 4, -1, Blocks.CRAFTING_TABLE, GETTING_WOOD
        )
        .addStat();
    /**
     * Achieved when a wooden pickaxe is crafted
     */
    public static final Achievement BUILD_PICKAXE = new Achievement("achievement.buildPickaxe", "buildPickaxe", 4, 2, Items.WOODEN_PICKAXE, BUILD_WORK_BENCH)
        .addStat();
    /**
     * Achieved when a furnace is crafted
     */
    public static final Achievement BUILD_FURNACE = new Achievement("achievement.buildFurnace", "buildFurnace", 3, 4, Blocks.FURNACE, BUILD_PICKAXE).addStat();
    /**
     * Achieved when an iron ingot is acquired
     */
    public static final Achievement ACQUIRE_IRON = new Achievement("achievement.acquireIron", "acquireIron", 1, 4, Items.IRON_INGOT, BUILD_FURNACE).addStat();
    /**
     * Achieved when a wooden hoe is crafted
     */
    public static final Achievement BUILD_HOE = new Achievement("achievement.buildHoe", "buildHoe", 2, -3, Items.WOODEN_HOE, BUILD_WORK_BENCH).addStat();
    /**
     * Achieved when bread is crafted
     */
    public static final Achievement MAKE_BREAD = new Achievement("achievement.makeBread", "makeBread", -1, -3, Items.BREAD, BUILD_HOE).addStat();
    /**
     * Achieved when cake is baked
     */
    public static final Achievement BAKE_CAKE = new Achievement("achievement.bakeCake", "bakeCake", 0, -5, Items.CAKE, BUILD_HOE).addStat();
    /**
     * Achieved when a stone pickaxe is crafted
     */
    public static final Achievement BUILD_BETTER_PICKAXE = new Achievement(
            "achievement.buildBetterPickaxe", "buildBetterPickaxe", 6, 2, Items.STONE_PICKAXE, BUILD_PICKAXE
        )
        .addStat();
    /**
     * Achieved when raw fish or raw salmon is cooked
     */
    public static final Achievement COOK_FISH = new Achievement("achievement.cookFish", "cookFish", 2, 6, Items.COOKED_FISH, BUILD_FURNACE).addStat();
    /**
     * Achieved when the player travels in a minecart
     */
    public static final Achievement ON_A_RAIL = new Achievement("achievement.onARail", "onARail", 2, 3, Blocks.RAIL, ACQUIRE_IRON).challenge().addStat();
    /**
     * Achieved when a sword is crafted
     */
    public static final Achievement BUILD_SWORD = new Achievement("achievement.buildSword", "buildSword", 6, -1, Items.WOODEN_SWORD, BUILD_WORK_BENCH)
        .addStat();
    /**
     * Achieved when an entity is killed
     */
    public static final Achievement KILL_ENEMY = new Achievement("achievement.killEnemy", "killEnemy", 8, -1, Items.BONE, BUILD_SWORD).addStat();
    /**
     * Achieved when a cow is killed for leather
     */
    public static final Achievement KILL_COW = new Achievement("achievement.killCow", "killCow", 7, -3, Items.LEATHER, BUILD_SWORD).addStat();
    /**
     * Achieved when a player rides a pig off a cliff
     */
    public static final Achievement FLY_PIG = new Achievement("achievement.flyPig", "flyPig", 9, -3, Items.SADDLE, KILL_COW).challenge().addStat();
    /**
     * Achieved when a skeleton is shot from more than 50 metres away
     */
    public static final Achievement SNIPE_SKELETON = new Achievement("achievement.snipeSkeleton", "snipeSkeleton", 7, 0, Items.BOW, KILL_ENEMY)
        .challenge()
        .addStat();
    /**
     * Achieved when a diamond is acquired
     */
    public static final Achievement DIAMONDS = new Achievement("achievement.diamonds", "diamonds", -1, 5, Blocks.DIAMOND_ORE, ACQUIRE_IRON).addStat();
    /**
     * Achieved when diamonds thrown by the player are picked up by another entity
     */
    public static final Achievement DIAMONDS_TO_YOU = new Achievement("achievement.diamondsToYou", "diamondsToYou", -1, 2, Items.DIAMOND, DIAMONDS).addStat();
    /**
     * Achieved when a nether portal is made
     */
    public static final Achievement PORTAL = new Achievement("achievement.portal", "portal", -1, 7, Blocks.OBSIDIAN, DIAMONDS).addStat();
    /**
     * Achieved when a ghast is killed by its own fireball
     */
    public static final Achievement GHAST = new Achievement("achievement.ghast", "ghast", -4, 8, Items.GHAST_TEAR, PORTAL).challenge().addStat();
    /**
     * Achieved when a blaze rod is acquired
     */
    public static final Achievement BLAZE_ROD = new Achievement("achievement.blazeRod", "blazeRod", 0, 9, Items.BLAZE_ROD, PORTAL).addStat();
    /**
     * Achieved when a potion is brewed
     */
    public static final Achievement POTION = new Achievement(
            "achievement.potion", "potion", 2, 8, PotionUtil.setPotion(new ItemStack(Items.POTION), Potions.REGENERATION), BLAZE_ROD
        )
        .addStat();
    /**
     * Achieved when the player enters the end
     */
    public static final Achievement THE_END = new Achievement("achievement.theEnd", "theEnd", 3, 10, Items.EYE_OF_ENDER, BLAZE_ROD).challenge().addStat();
    /**
     * Achieved when the player kills the enderdragon
     */
    public static final Achievement THE_END_2 = new Achievement("achievement.theEnd2", "theEnd2", 4, 13, Blocks.DRAGON_EGG, THE_END).challenge().addStat();
    /**
     * Achieved when an item is enchanted
     */
    public static final Achievement ENCHANTMENTS = new Achievement("achievement.enchantments", "enchantments", -4, 4, Blocks.ENCHANTING_TABLE, DIAMONDS)
        .addStat();
    /**
     * Achieved when 18 points (nine hearts) of damage is dealt by a single strike
     */
    public static final Achievement OVERKILL = new Achievement("achievement.overkill", "overkill", -4, 1, Items.DIAMOND_SWORD, ENCHANTMENTS)
        .challenge()
        .addStat();
    /**
     * Achieved when bookshelves are placed around an enchanting table
     */
    public static final Achievement BOOKCASE = new Achievement("achievement.bookcase", "bookcase", -3, 6, Blocks.BOOKSHELF, ENCHANTMENTS).addStat();
    /**
     * Achieved when cows are bred
     */
    public static final Achievement BREED_COW = new Achievement("achievement.breedCow", "breedCow", 7, -5, Items.WHEAT, KILL_COW).addStat();
    /**
     * Achieved when a wither is spawned
     */
    public static final Achievement SPAWN_WITHER = new Achievement("achievement.spawnWither", "spawnWither", 7, 12, new ItemStack(Items.SKULL, 1, 1), THE_END_2)
        .addStat();
    /**
     * Achieved when a wither is killed
     */
    public static final Achievement KILL_WITHER = new Achievement("achievement.killWither", "killWither", 7, 10, Items.NETHER_STAR, SPAWN_WITHER).addStat();
    /**
     * Achieved when a 9x9 beacon is created
     */
    public static final Achievement FULL_BEACON = new Achievement("achievement.fullBeacon", "fullBeacon", 7, 8, Blocks.BEACON, KILL_WITHER)
        .challenge()
        .addStat();
    /**
     * Achieved when all biomes have been explored
     */
    public static final Achievement EXPLORE_ALL_BIOMES = new Achievement("achievement.exploreAllBiomes", "exploreAllBiomes", 4, 8, Items.DIAMOND_BOOTS, THE_END)
        .setJsonElementProvider(JsonSet.class)
        .challenge()
        .addStat();
    public static final Achievement field_14356 = new Achievement(
            "achievement.overpowered", "overpowered", 6, 4, new ItemStack(Items.GOLDEN_APPLE, 1, 1), BUILD_BETTER_PICKAXE
        )
        .challenge()
        .addStat();

    public static void load() {
    }
}

