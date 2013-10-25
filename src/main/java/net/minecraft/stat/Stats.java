package net.minecraft.stat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.class_868;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeDispatcher;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.SmeltingRecipeRegistry;
import net.minecraft.text.TranslatableText;

public class Stats {
    protected static Map ID_TO_STAT = new HashMap();
    public static List ALL = new ArrayList();
    public static List GENERAL = new ArrayList();
    public static List ITEM = new ArrayList();
    public static List MINE = new ArrayList();
    public static Stat GAMES_LEFT = new SimpleStat("stat.leaveGame", new TranslatableText("stat.leaveGame")).localOnly().addStat();
    public static Stat MINUTES_PLAYED = new SimpleStat("stat.playOneMinute", new TranslatableText("stat.playOneMinute"), Stat.TIME_PROVIDER)
        .localOnly()
        .addStat();
    public static Stat CM_WALKED = new SimpleStat("stat.walkOneCm", new TranslatableText("stat.walkOneCm"), Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_SWUM = new SimpleStat("stat.swimOneCm", new TranslatableText("stat.swimOneCm"), Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_FALLEN = new SimpleStat("stat.fallOneCm", new TranslatableText("stat.fallOneCm"), Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_CLIMB = new SimpleStat("stat.climbOneCm", new TranslatableText("stat.climbOneCm"), Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_FLOWN = new SimpleStat("stat.flyOneCm", new TranslatableText("stat.flyOneCm"), Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_DIVED = new SimpleStat("stat.diveOneCm", new TranslatableText("stat.diveOneCm"), Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_MINECART = new SimpleStat("stat.minecartOneCm", new TranslatableText("stat.minecartOneCm"), Stat.DISTANCE_PROVIDER)
        .localOnly()
        .addStat();
    public static Stat CM_SAILED = new SimpleStat("stat.boatOneCm", new TranslatableText("stat.boatOneCm"), Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_PIG = new SimpleStat("stat.pigOneCm", new TranslatableText("stat.pigOneCm"), Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_HORSE = new SimpleStat("stat.horseOneCm", new TranslatableText("stat.horseOneCm"), Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat JUMPS = new SimpleStat("stat.jump", new TranslatableText("stat.jump")).localOnly().addStat();
    public static Stat DROPS = new SimpleStat("stat.drop", new TranslatableText("stat.drop")).localOnly().addStat();
    public static Stat DAMAGE_DEALT = new SimpleStat("stat.damageDealt", new TranslatableText("stat.damageDealt"), Stat.DAMAGE_PROVIDER).addStat();
    public static Stat DAMAGE_TAKEN = new SimpleStat("stat.damageTaken", new TranslatableText("stat.damageTaken"), Stat.DAMAGE_PROVIDER).addStat();
    public static Stat DEATHS = new SimpleStat("stat.deaths", new TranslatableText("stat.deaths")).addStat();
    public static Stat MOB_KILLS = new SimpleStat("stat.mobKills", new TranslatableText("stat.mobKills")).addStat();
    public static Stat ANIMALS_BRED = new SimpleStat("stat.animalsBred", new TranslatableText("stat.animalsBred")).addStat();
    public static Stat PLAYERS_KILLED = new SimpleStat("stat.playerKills", new TranslatableText("stat.playerKills")).addStat();
    public static Stat FISH_CAUGHT = new SimpleStat("stat.fishCaught", new TranslatableText("stat.fishCaught")).addStat();
    public static Stat JUNK_FISHED = new SimpleStat("stat.junkFished", new TranslatableText("stat.junkFished")).addStat();
    public static Stat TREASURE_FISHED = new SimpleStat("stat.treasureFished", new TranslatableText("stat.treasureFished")).addStat();
    public static final Stat[] BLOCK_STATS = new Stat[4096];
    public static final Stat[] CRAFTING_STATS = new Stat[32000];
    public static final Stat[] USED = new Stat[32000];
    public static final Stat[] BROKEN = new Stat[32000];

    public static void setup() {
        loadBlockStats();
        loadUseStats();
        loadBreakStats();
        loadCraftingStats();
        AchievementsAndCriterions.load();
        EntityType.load();
    }

    private static void loadCraftingStats() {
        HashSet var0 = new HashSet();

        for (RecipeType var2 : RecipeDispatcher.getInstance().getAllRecipes()) {
            if (var2.getOutput() != null) {
                var0.add(var2.getOutput().getItem());
            }
        }

        for (ItemStack var6 : SmeltingRecipeRegistry.getInstance().getRecipeMap().values()) {
            var0.add(var6.getItem());
        }

        for (Item var7 : var0) {
            if (var7 != null) {
                int var3 = Item.getRawId(var7);
                CRAFTING_STATS[var3] = new CraftingStat(
                        "stat.craftItem." + var3, new TranslatableText("stat.craftItem", new ItemStack(var7).toHoverableText()), var7
                    )
                    .addStat();
            }
        }

        method_8293(CRAFTING_STATS);
    }

    private static void loadBlockStats() {
        for (Block var1 : Block.REGISTRY) {
            if (Item.fromBlock(var1) != null) {
                int var2 = Block.getIdByBlock(var1);
                if (var1.hasStats()) {
                    BLOCK_STATS[var2] = new CraftingStat(
                            "stat.mineBlock." + var2, new TranslatableText("stat.mineBlock", new ItemStack(var1).toHoverableText()), Item.fromBlock(var1)
                        )
                        .addStat();
                    MINE.add((CraftingStat)BLOCK_STATS[var2]);
                }
            }
        }

        method_8293(BLOCK_STATS);
    }

    private static void loadUseStats() {
        for (Item var1 : Item.REGISTRY) {
            if (var1 != null) {
                int var2 = Item.getRawId(var1);
                USED[var2] = new CraftingStat("stat.useItem." + var2, new TranslatableText("stat.useItem", new ItemStack(var1).toHoverableText()), var1)
                    .addStat();
                if (!(var1 instanceof BlockItem)) {
                    ITEM.add((CraftingStat)USED[var2]);
                }
            }
        }

        method_8293(USED);
    }

    private static void loadBreakStats() {
        for (Item var1 : Item.REGISTRY) {
            if (var1 != null) {
                int var2 = Item.getRawId(var1);
                if (var1.isDamageable()) {
                    BROKEN[var2] = new CraftingStat(
                            "stat.breakItem." + var2, new TranslatableText("stat.breakItem", new ItemStack(var1).toHoverableText()), var1
                        )
                        .addStat();
                }
            }
        }

        method_8293(BROKEN);
    }

    private static void method_8293(Stat[] var0) {
        method_8294(var0, Blocks.WATER, Blocks.FLOWING_WATER);
        method_8294(var0, Blocks.LAVA, Blocks.FLOWING_LAVA);
        method_8294(var0, Blocks.JACK_O_LANTERN, Blocks.PUMPKIN);
        method_8294(var0, Blocks.LIT_FURNACE, Blocks.FURNACE);
        method_8294(var0, Blocks.LIT_REDSTONE_ORE, Blocks.REDSTONE_ORE);
        method_8294(var0, Blocks.POWERED_REPEATER, Blocks.UNPOWERED_REPEATER);
        method_8294(var0, Blocks.POWERED_COMPARATOR, Blocks.UNPOWERED_COMPARATOR);
        method_8294(var0, Blocks.REDSTONE_TORCH, Blocks.UNLIT_REDSTONE_TORCH);
        method_8294(var0, Blocks.LIT_REDSTONE_LAMP, Blocks.REDSTONE_LAMP);
        method_8294(var0, Blocks.RED_MUSHROOM, Blocks.BROWN_MUSHROOM);
        method_8294(var0, Blocks.DOUBLE_STONE_SLAB, Blocks.STONE_SLAB);
        method_8294(var0, Blocks.DOUBLE_WOODEN_SLAB, Blocks.WOODEN_SLAB);
        method_8294(var0, Blocks.GRASS, Blocks.DIRT);
        method_8294(var0, Blocks.FARMLAND, Blocks.DIRT);
    }

    private static void method_8294(Stat[] var0, Block var1, Block var2) {
        int var3 = Block.getIdByBlock(var1);
        int var4 = Block.getIdByBlock(var2);
        if (var0[var3] != null && var0[var4] == null) {
            var0[var4] = var0[var3];
        } else {
            ALL.remove(var0[var3]);
            MINE.remove(var0[var3]);
            GENERAL.remove(var0[var3]);
            var0[var3] = var0[var4];
        }
    }

    public static Stat method_8292(class_868 var0) {
        String var1 = EntityType.getEntityName(var0.field_3273);
        return var1 == null
            ? null
            : new Stat("stat.killEntity." + var1, new TranslatableText("stat.entityKill", new TranslatableText("entity." + var1 + ".name"))).addStat();
    }

    public static Stat method_8295(class_868 var0) {
        String var1 = EntityType.getEntityName(var0.field_3273);
        return var1 == null
            ? null
            : new Stat("stat.entityKilledBy." + var1, new TranslatableText("stat.entityKilledBy", new TranslatableText("entity." + var1 + ".name"))).addStat();
    }

    public static Stat getAStat(String var0) {
        return (Stat)ID_TO_STAT.get(var0);
    }
}

