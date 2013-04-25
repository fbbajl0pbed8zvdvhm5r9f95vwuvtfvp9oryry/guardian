package net.minecraft.stat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.SmeltingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.stat.achievement.Achievements;

public class Stats {
    protected static Map BY_ID = new HashMap();
    public static List ALL = new ArrayList();
    public static List GENERAL = new ArrayList();
    public static List USED = new ArrayList();
    public static List MINED = new ArrayList();
    public static Stat GAMES_STARTED = new DistanceStat(1000, "stat.startGame").setLocal().register();
    public static Stat WORLDS_CREATED = new DistanceStat(1001, "stat.createWorld").setLocal().register();
    public static Stat WORLDS_LOADED = new DistanceStat(1002, "stat.loadWorld").setLocal().register();
    public static Stat MULTIPLAYER_GAMES_JOINED = new DistanceStat(1003, "stat.joinMultiplayer").setLocal().register();
    public static Stat GAMES_LEFT = new DistanceStat(1004, "stat.leaveGame").setLocal().register();
    public static Stat MINUTES_PLAYED = new DistanceStat(1100, "stat.playOneMinute", Stat.TIME_FORMATTER).setLocal().register();
    public static Stat CM_WALKED = new DistanceStat(2000, "stat.walkOneCm", Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat CM_SWUM = new DistanceStat(2001, "stat.swimOneCm", Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat CM_FALLEN = new DistanceStat(2002, "stat.fallOneCm", Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat CM_CLIMB = new DistanceStat(2003, "stat.climbOneCm", Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat CM_FLOWN = new DistanceStat(2004, "stat.flyOneCm", Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat CM_DIVEN = new DistanceStat(2005, "stat.diveOneCm", Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat CM_MINECART = new DistanceStat(2006, "stat.minecartOneCm", Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat CM_SAILED = new DistanceStat(2007, "stat.boatOneCm", Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat CM_PIG = new DistanceStat(2008, "stat.pigOneCm", Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat JUMPS = new DistanceStat(2010, "stat.jump").setLocal().register();
    public static Stat DROPS = new DistanceStat(2011, "stat.drop").setLocal().register();
    public static Stat DAMAGE_DEALT = new DistanceStat(2020, "stat.damageDealt", Stat.DIVIDE_BY_TEN_FORMATTER).register();
    public static Stat DAMAGE_TAKEN = new DistanceStat(2021, "stat.damageTaken", Stat.DIVIDE_BY_TEN_FORMATTER).register();
    public static Stat DEATHS = new DistanceStat(2022, "stat.deaths").register();
    public static Stat MOBS_KILLED = new DistanceStat(2023, "stat.mobKills").register();
    public static Stat PLAYERS_KILLED = new DistanceStat(2024, "stat.playerKills").register();
    public static Stat FISH_CAUGHT = new DistanceStat(2025, "stat.fishCaught").register();
    public static Stat[] BLOCKS_MINED = initBlocksMinedStats("stat.mineBlock", 16777216);
    public static Stat[] ITEMS_CRAFTED;
    public static Stat[] ITEMS_USED;
    public static Stat[] ITEMS_BROKEN;
    private static boolean hasBlockStats = false;
    private static boolean hasItemStats = false;

    public static void init() {
    }

    public static void initBlockStats() {
        ITEMS_USED = initItemsUsedStats(ITEMS_USED, "stat.useItem", 16908288, 0, 256);
        ITEMS_BROKEN = initItemsBrokenStats(ITEMS_BROKEN, "stat.breakItem", 16973824, 0, 256);
        hasBlockStats = true;
        initItemsCraftedStats();
    }

    public static void initItemStats() {
        ITEMS_USED = initItemsUsedStats(ITEMS_USED, "stat.useItem", 16908288, 256, 32000);
        ITEMS_BROKEN = initItemsBrokenStats(ITEMS_BROKEN, "stat.breakItem", 16973824, 256, 32000);
        hasItemStats = true;
        initItemsCraftedStats();
    }

    public static void initItemsCraftedStats() {
        if (hasBlockStats && hasItemStats) {
            HashSet var0 = new HashSet();

            for (Recipe var2 : CraftingManager.getInstance().getRecipes()) {
                if (var2.getResult() != null) {
                    var0.add(var2.getResult().id);
                }
            }

            for (ItemStack var6 : SmeltingManager.getInstance().getRecipes().values()) {
                var0.add(var6.id);
            }

            ITEMS_CRAFTED = new Stat[32000];

            for (Integer var7 : var0) {
                if (Item.BY_ID[var7] != null) {
                    String var3 = I18n.translate("stat.craftItem", Item.BY_ID[var7].getDisplayName());
                    ITEMS_CRAFTED[var7] = new ItemStat(16842752 + var7, var3, var7).register();
                }
            }

            mergeBlockStats(ITEMS_CRAFTED);
        }
    }

    private static Stat[] initBlocksMinedStats(String var0, int var1) {
        Stat[] var2 = new Stat[256];

        for (int var3 = 0; var3 < 256; var3++) {
            if (Block.BY_ID[var3] != null && Block.BY_ID[var3].hasStats()) {
                String var4 = I18n.translate(var0, Block.BY_ID[var3].getName());
                var2[var3] = new ItemStat(var1 + var3, var4, var3).register();
                MINED.add((ItemStat)var2[var3]);
            }
        }

        mergeBlockStats(var2);
        return var2;
    }

    private static Stat[] initItemsUsedStats(Stat[] var0, String var1, int var2, int var3, int var4) {
        if (var0 == null) {
            var0 = new Stat[32000];
        }

        for (int var5 = var3; var5 < var4; var5++) {
            if (Item.BY_ID[var5] != null) {
                String var6 = I18n.translate(var1, Item.BY_ID[var5].getDisplayName());
                var0[var5] = new ItemStat(var2 + var5, var6, var5).register();
                if (var5 >= 256) {
                    USED.add((ItemStat)var0[var5]);
                }
            }
        }

        mergeBlockStats(var0);
        return var0;
    }

    private static Stat[] initItemsBrokenStats(Stat[] var0, String var1, int var2, int var3, int var4) {
        if (var0 == null) {
            var0 = new Stat[32000];
        }

        for (int var5 = var3; var5 < var4; var5++) {
            if (Item.BY_ID[var5] != null && Item.BY_ID[var5].isDamageable()) {
                String var6 = I18n.translate(var1, Item.BY_ID[var5].getDisplayName());
                var0[var5] = new ItemStat(var2 + var5, var6, var5).register();
            }
        }

        mergeBlockStats(var0);
        return var0;
    }

    private static void mergeBlockStats(Stat[] var0) {
        mergeBlockStats(var0, Block.WATER.id, Block.FLOWING_WATER.id);
        mergeBlockStats(var0, Block.LAVA.id, Block.LAVA.id);
        mergeBlockStats(var0, Block.LIT_PUMPKIN.id, Block.PUMPKIN.id);
        mergeBlockStats(var0, Block.LIT_FURNACE.id, Block.FURNACE.id);
        mergeBlockStats(var0, Block.LIT_REDSTONE_ORE.id, Block.REDSTONE_ORE.id);
        mergeBlockStats(var0, Block.POWERED_REPEATER.id, Block.REPEATER.id);
        mergeBlockStats(var0, Block.REDSTONE_TORCH.id, Block.UNLIT_REDSTONE_TORCH.id);
        mergeBlockStats(var0, Block.RED_MUSHROOM.id, Block.BROWN_MUSHROOM.id);
        mergeBlockStats(var0, Block.DOUBLE_STONE_SLAB.id, Block.STONE_SLAB.id);
        mergeBlockStats(var0, Block.DOUBLE_WOODEN_SLAB.id, Block.WOODEN_SLAB.id);
        mergeBlockStats(var0, Block.GRASS.id, Block.DIRT.id);
        mergeBlockStats(var0, Block.FARMLAND.id, Block.DIRT.id);
    }

    private static void mergeBlockStats(Stat[] var0, int var1, int var2) {
        if (var0[var1] != null && var0[var2] == null) {
            var0[var2] = var0[var1];
        } else {
            ALL.remove(var0[var1]);
            MINED.remove(var0[var1]);
            GENERAL.remove(var0[var1]);
            var0[var1] = var0[var2];
        }
    }

    @Environment(EnvType.CLIENT)
    public static Stat byKey(int var0) {
        return (Stat)BY_ID.get(var0);
    }

    static {
        Achievements.init();
    }
}

