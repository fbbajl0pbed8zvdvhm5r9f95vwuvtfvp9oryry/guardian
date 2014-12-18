package net.minecraft.stat;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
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
import net.minecraft.util.Identifier;

public class Stats {
    protected static Map ID_TO_STAT = Maps.newHashMap();
    public static List ALL = Lists.newArrayList();
    public static List GENERAL = Lists.newArrayList();
    public static List ITEM = Lists.newArrayList();
    public static List MINE = Lists.newArrayList();
    public static Stat GAMES_LEFT = new SimpleStat("stat.leaveGame", new TranslatableText("stat.leaveGame")).localOnly().addStat();
    public static Stat MINUTES_PLAYED = new SimpleStat("stat.playOneMinute", new TranslatableText("stat.playOneMinute"), Stat.TIME_PROVIDER)
        .localOnly()
        .addStat();
    public static Stat TIME_SINCE_DEATH = new SimpleStat("stat.timeSinceDeath", new TranslatableText("stat.timeSinceDeath"), Stat.TIME_PROVIDER)
        .localOnly()
        .addStat();
    public static Stat CM_WALKED = new SimpleStat("stat.walkOneCm", new TranslatableText("stat.walkOneCm"), Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_SNEAKED = new SimpleStat("stat.crouchOneCm", new TranslatableText("stat.crouchOneCm"), Stat.DISTANCE_PROVIDER).localOnly().addStat();
    public static Stat CM_SPRINTED = new SimpleStat("stat.sprintOneCm", new TranslatableText("stat.sprintOneCm"), Stat.DISTANCE_PROVIDER).localOnly().addStat();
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
    public static Stat TIMES_TALKED_TO_VILLAGER = new SimpleStat("stat.talkedToVillager", new TranslatableText("stat.talkedToVillager")).addStat();
    public static Stat TRADED_WITH_VILLAGER = new SimpleStat("stat.tradedWithVillager", new TranslatableText("stat.tradedWithVillager")).addStat();
    public static Stat CAKE_SLICES_EATEN = new SimpleStat("stat.cakeSlicesEaten", new TranslatableText("stat.cakeSlicesEaten")).addStat();
    public static Stat CAULDRONS_FILLED = new SimpleStat("stat.cauldronFilled", new TranslatableText("stat.cauldronFilled")).addStat();
    public static Stat CAULDRONS_USED = new SimpleStat("stat.cauldronUsed", new TranslatableText("stat.cauldronUsed")).addStat();
    public static Stat ARMOR_CLEANED = new SimpleStat("stat.armorCleaned", new TranslatableText("stat.armorCleaned")).addStat();
    public static Stat BANNER_CLEANED = new SimpleStat("stat.bannerCleaned", new TranslatableText("stat.bannerCleaned")).addStat();
    public static Stat INTERACTIONS_WITH_BREWING_STAND = new SimpleStat("stat.brewingstandInteraction", new TranslatableText("stat.brewingstandInteraction"))
        .addStat();
    public static Stat INTERACTIONS_WITH_BEACON = new SimpleStat("stat.beaconInteraction", new TranslatableText("stat.beaconInteraction")).addStat();
    public static Stat INTERACTIONS_WITH_DROPPER = new SimpleStat("stat.dropperInspected", new TranslatableText("stat.dropperInspected")).addStat();
    public static Stat INTERACTIONS_WITH_HOPPER = new SimpleStat("stat.hopperInspected", new TranslatableText("stat.hopperInspected")).addStat();
    public static Stat INTERACTIONS_WITH_DISPENSER = new SimpleStat("stat.dispenserInspected", new TranslatableText("stat.dispenserInspected")).addStat();
    public static Stat NOTEBLOCK_PLAYED = new SimpleStat("stat.noteblockPlayed", new TranslatableText("stat.noteblockPlayed")).addStat();
    public static Stat NOTEBLOCK_TUNED = new SimpleStat("stat.noteblockTuned", new TranslatableText("stat.noteblockTuned")).addStat();
    public static Stat FLOWER_POTTED = new SimpleStat("stat.flowerPotted", new TranslatableText("stat.flowerPotted")).addStat();
    public static Stat TRAPPED_CHEST_TRIGGERED = new SimpleStat("stat.trappedChestTriggered", new TranslatableText("stat.trappedChestTriggered")).addStat();
    public static Stat ENDERCHEST_OPENED = new SimpleStat("stat.enderchestOpened", new TranslatableText("stat.enderchestOpened")).addStat();
    public static Stat ITEM_ENCHANTED = new SimpleStat("stat.itemEnchanted", new TranslatableText("stat.itemEnchanted")).addStat();
    public static Stat RECORD_PLAYED = new SimpleStat("stat.recordPlayed", new TranslatableText("stat.recordPlayed")).addStat();
    public static Stat FURNACE_INTERACTION = new SimpleStat("stat.furnaceInteraction", new TranslatableText("stat.furnaceInteraction")).addStat();
    public static Stat INTERACT_WITH_CRAFTING_TABLE = new SimpleStat("stat.craftingTableInteraction", new TranslatableText("stat.workbenchInteraction"))
        .addStat();
    public static Stat CHEST_OPENED = new SimpleStat("stat.chestOpened", new TranslatableText("stat.chestOpened")).addStat();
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
        HashSet var0 = Sets.newHashSet();

        for (RecipeType var2 : RecipeDispatcher.getInstance().getAllRecipes()) {
            if (var2.getOutput() != null) {
                var0.add(var2.getOutput().getItem());
            }
        }

        for (ItemStack var7 : SmeltingRecipeRegistry.getInstance().getRecipeMap().values()) {
            var0.add(var7.getItem());
        }

        for (Item var8 : var0) {
            if (var8 != null) {
                int var3 = Item.getRawId(var8);
                String var4 = method_10801(var8);
                if (var4 != null) {
                    CRAFTING_STATS[var3] = new CraftingStat(
                            "stat.craftItem.", var4, new TranslatableText("stat.craftItem", new ItemStack(var8).toHoverableText()), var8
                        )
                        .addStat();
                }
            }
        }

        method_8293(CRAFTING_STATS);
    }

    private static void loadBlockStats() {
        for (Block var1 : Block.REGISTRY) {
            Item var2 = Item.fromBlock(var1);
            if (var2 != null) {
                int var3 = Block.getIdByBlock(var1);
                String var4 = method_10801(var2);
                if (var4 != null && var1.hasStats()) {
                    BLOCK_STATS[var3] = new CraftingStat(
                            "stat.mineBlock.", var4, new TranslatableText("stat.mineBlock", new ItemStack(var1).toHoverableText()), var2
                        )
                        .addStat();
                    MINE.add((CraftingStat)BLOCK_STATS[var3]);
                }
            }
        }

        method_8293(BLOCK_STATS);
    }

    private static void loadUseStats() {
        for (Item var1 : Item.REGISTRY) {
            if (var1 != null) {
                int var2 = Item.getRawId(var1);
                String var3 = method_10801(var1);
                if (var3 != null) {
                    USED[var2] = new CraftingStat("stat.useItem.", var3, new TranslatableText("stat.useItem", new ItemStack(var1).toHoverableText()), var1)
                        .addStat();
                    if (!(var1 instanceof BlockItem)) {
                        ITEM.add((CraftingStat)USED[var2]);
                    }
                }
            }
        }

        method_8293(USED);
    }

    private static void loadBreakStats() {
        for (Item var1 : Item.REGISTRY) {
            if (var1 != null) {
                int var2 = Item.getRawId(var1);
                String var3 = method_10801(var1);
                if (var3 != null && var1.isDamageable()) {
                    BROKEN[var2] = new CraftingStat(
                            "stat.breakItem.", var3, new TranslatableText("stat.breakItem", new ItemStack(var1).toHoverableText()), var1
                        )
                        .addStat();
                }
            }
        }

        method_8293(BROKEN);
    }

    private static String method_10801(Item var0) {
        Identifier var1 = (Identifier)Item.REGISTRY.getIdentifier(var0);
        return var1 != null ? var1.toString().replace(':', '.') : null;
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
        method_8294(var0, Blocks.DOUBLE_STONE_SLAB, Blocks.STONE_SLAB);
        method_8294(var0, Blocks.DOUBLE_WOODEN_SLAB, Blocks.WOODEN_SLAB);
        method_8294(var0, Blocks.DOUBLE_STONE_SLAB2, Blocks.STONE_SLAB2);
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

