package net.minecraft.stat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeDispatcher;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.SmeltingRecipeRegistry;
import net.minecraft.util.CommonI18n;

public class Stats {
    protected static Map ID_TO_STAT = new HashMap();
    public static List ALL = new ArrayList();
    public static List GENERAL = new ArrayList();
    public static List ITEM = new ArrayList();
    public static List MINE = new ArrayList();
    public static Stat GAME_STARTED = new SimpleStat(1000, "stat.startGame").localOnly().addStat();
    public static Stat WORLDS_CREATED = new SimpleStat(1001, "stat.createWorld").localOnly().addStat();
    public static Stat WORLDS_LOADED = new SimpleStat(1002, "stat.loadWorld").localOnly().addStat();
    public static Stat SERVERS_JOINED = new SimpleStat(1003, "stat.joinMultiplayer").localOnly().addStat();
    public static Stat GAMES_LEFT = new SimpleStat(1004, "stat.leaveGame").localOnly().addStat();
    public static Stat MINUTES_PLAYED = new SimpleStat(1100, "stat.playOneMinute", Stat.TIME_PROVIDER).localOnly().addStat();
    public static Stat CM_WALKED = new SimpleStat(2000, "stat.walkOneCm", Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_SWUM = new SimpleStat(2001, "stat.swimOneCm", Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_FALLEN = new SimpleStat(2002, "stat.fallOneCm", Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_CLIMB = new SimpleStat(2003, "stat.climbOneCm", Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_FLOWN = new SimpleStat(2004, "stat.flyOneCm", Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_DIVED = new SimpleStat(2005, "stat.diveOneCm", Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_MINECART = new SimpleStat(2006, "stat.minecartOneCm", Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_SAILED = new SimpleStat(2007, "stat.boatOneCm", Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_PIG = new SimpleStat(2008, "stat.pigOneCm", Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat JUMPS = new SimpleStat(2010, "stat.jump").localOnly().addStat();
    public static Stat DROPS = new SimpleStat(2011, "stat.drop").localOnly().addStat();
    public static Stat DAMAGE_DEALT = new SimpleStat(2020, "stat.damageDealt", Stat.DAMAGE_PROVIDER).addStat();
    public static Stat DAMAGE_TAKEN = new SimpleStat(2021, "stat.damageTaken", Stat.DAMAGE_PROVIDER).addStat();
    public static Stat DEATHS = new SimpleStat(2022, "stat.deaths").addStat();
    public static Stat MOB_KILLS = new SimpleStat(2023, "stat.mobKills").addStat();
    public static Stat PLAYERS_KILLED = new SimpleStat(2024, "stat.playerKills").addStat();
    public static Stat FISH_CAUGHT = new SimpleStat(2025, "stat.fishCaught").addStat();
    public static Stat[] BLOCK_STATS = method_2271("stat.mineBlock", 16777216);
    public static Stat[] CRAFTING_STATS;
    public static Stat[] USED;
    public static Stat[] BROKEN;
    private static boolean field_3023;
    private static boolean field_3024;

    public static void method_2269() {
    }

    public static void method_2275() {
        USED = method_2274(USED, "stat.useItem", 16908288, 0, 256);
        BROKEN = method_2276(BROKEN, "stat.breakItem", 16973824, 0, 256);
        field_3023 = true;
        loadCraftingStats();
    }

    public static void loadUseStats() {
        USED = method_2274(USED, "stat.useItem", 16908288, 256, 32000);
        BROKEN = method_2276(BROKEN, "stat.breakItem", 16973824, 256, 32000);
        field_3024 = true;
        loadCraftingStats();
    }

    public static void loadCraftingStats() {
        if (field_3023 && field_3024) {
            HashSet var0 = new HashSet();

            for (RecipeType var2 : RecipeDispatcher.getInstance().getAllRecipes()) {
                if (var2.getOutput() != null) {
                    var0.add(var2.getOutput().id);
                }
            }

            for (ItemStack var6 : SmeltingRecipeRegistry.getInstance().getRecipeMap().values()) {
                var0.add(var6.id);
            }

            CRAFTING_STATS = new Stat[32000];

            for (Integer var7 : var0) {
                if (Item.ITEMS[var7] != null) {
                    String var3 = CommonI18n.translate("stat.craftItem", Item.ITEMS[var7].getName());
                    CRAFTING_STATS[var7] = new CraftingStat(16842752 + var7, var3, var7).addStat();
                }
            }

            method_2272(CRAFTING_STATS);
        }
    }

    private static Stat[] method_2271(String var0, int var1) {
        Stat[] var2 = new Stat[256];

        for (int var3 = 0; var3 < 256; var3++) {
            if (Block.BLOCKS[var3] != null && Block.BLOCKS[var3].hasStats()) {
                String var4 = CommonI18n.translate(var0, Block.BLOCKS[var3].getTranslatedName());
                var2[var3] = new CraftingStat(var1 + var3, var4, var3).addStat();
                MINE.add((CraftingStat)var2[var3]);
            }
        }

        method_2272(var2);
        return var2;
    }

    private static Stat[] method_2274(Stat[] var0, String var1, int var2, int var3, int var4) {
        if (var0 == null) {
            var0 = new Stat[32000];
        }

        for (int var5 = var3; var5 < var4; var5++) {
            if (Item.ITEMS[var5] != null) {
                String var6 = CommonI18n.translate(var1, Item.ITEMS[var5].getName());
                var0[var5] = new CraftingStat(var2 + var5, var6, var5).addStat();
                if (var5 >= 256) {
                    ITEM.add((CraftingStat)var0[var5]);
                }
            }
        }

        method_2272(var0);
        return var0;
    }

    private static Stat[] method_2276(Stat[] var0, String var1, int var2, int var3, int var4) {
        if (var0 == null) {
            var0 = new Stat[32000];
        }

        for (int var5 = var3; var5 < var4; var5++) {
            if (Item.ITEMS[var5] != null && Item.ITEMS[var5].isDamageable()) {
                String var6 = CommonI18n.translate(var1, Item.ITEMS[var5].getName());
                var0[var5] = new CraftingStat(var2 + var5, var6, var5).addStat();
            }
        }

        method_2272(var0);
        return var0;
    }

    private static void method_2272(Stat[] var0) {
        method_2273(var0, Block.WATER.id, Block.FLOWING_WATER.id);
        method_2273(var0, Block.LAVA.id, Block.LAVA.id);
        method_2273(var0, Block.JACK_O_LANTERN.id, Block.PUMPKIN.id);
        method_2273(var0, Block.LIT_FURNACE.id, Block.FURNACE.id);
        method_2273(var0, Block.LIT_REDSTONE_ORE.id, Block.REDSTONE_ORE.id);
        method_2273(var0, Block.POWERED_REPEATER.id, Block.UNPOWERED_REPEATER.id);
        method_2273(var0, Block.LIT_REDSTONE_TORCH.id, Block.REDSTONE_TORCH.id);
        method_2273(var0, Block.RED_MUSHROOM.id, Block.BROWN_MUSHROOM.id);
        method_2273(var0, Block.DOUBLE_STONE_SLAB.id, Block.STONE_SLAB.id);
        method_2273(var0, Block.DOUBLE_WOODEN_SLAB.id, Block.WOODEN_SLAB.id);
        method_2273(var0, Block.GRASS_BLOCK.id, Block.DIRT.id);
        method_2273(var0, Block.FARMLAND.id, Block.DIRT.id);
    }

    private static void method_2273(Stat[] var0, int var1, int var2) {
        if (var0[var1] != null && var0[var2] == null) {
            var0[var2] = var0[var1];
        } else {
            ALL.remove(var0[var1]);
            MINE.remove(var0[var1]);
            GENERAL.remove(var0[var1]);
            var0[var1] = var0[var2];
        }
    }

    @Environment(EnvType.CLIENT)
    public static Stat getStat(int var0) {
        return (Stat)ID_TO_STAT.get(var0);
    }

    static {
        AchievementsAndCriterions.load();
    }
}

