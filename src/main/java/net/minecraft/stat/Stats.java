package net.minecraft.stat;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.SmeltingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entities__SpawnEggData;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.text.TranslatableText;

public class Stats {
    protected static Map BY_KEY = Maps.newHashMap();
    public static List ALL = Lists.newArrayList();
    public static List GENERAL = Lists.newArrayList();
    public static List USED = Lists.newArrayList();
    public static List MINED = Lists.newArrayList();
    public static Stat GAMES_LEFT = new DistanceStat("stat.leaveGame", new TranslatableText("stat.leaveGame")).setLocal().register();
    public static Stat MINUTES_PLAYED = new DistanceStat("stat.playOneMinute", new TranslatableText("stat.playOneMinute"), Stat.TIME_FORMATTER)
        .setLocal()
        .register();
    public static Stat TIME_SINCE_DEATH = new DistanceStat("stat.timeSinceDeath", new TranslatableText("stat.timeSinceDeath"), Stat.TIME_FORMATTER)
        .setLocal()
        .register();
    public static Stat CM_WALKED = new DistanceStat("stat.walkOneCm", new TranslatableText("stat.walkOneCm"), Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat CROUCH_ONE_CM = new DistanceStat("stat.crouchOneCm", new TranslatableText("stat.crouchOneCm"), Stat.DISTANCE_FORMATTER)
        .setLocal()
        .register();
    public static Stat SPRINT_ONE_CM = new DistanceStat("stat.sprintOneCm", new TranslatableText("stat.sprintOneCm"), Stat.DISTANCE_FORMATTER)
        .setLocal()
        .register();
    public static Stat CM_SWUM = new DistanceStat("stat.swimOneCm", new TranslatableText("stat.swimOneCm"), Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat CM_FALLEN = new DistanceStat("stat.fallOneCm", new TranslatableText("stat.fallOneCm"), Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat CM_CLIMB = new DistanceStat("stat.climbOneCm", new TranslatableText("stat.climbOneCm"), Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat CM_FLOWN = new DistanceStat("stat.flyOneCm", new TranslatableText("stat.flyOneCm"), Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat CM_DIVEN = new DistanceStat("stat.diveOneCm", new TranslatableText("stat.diveOneCm"), Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat CM_MINECART = new DistanceStat("stat.minecartOneCm", new TranslatableText("stat.minecartOneCm"), Stat.DISTANCE_FORMATTER)
        .setLocal()
        .register();
    public static Stat CM_SAILED = new DistanceStat("stat.boatOneCm", new TranslatableText("stat.boatOneCm"), Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat CM_PIG = new DistanceStat("stat.pigOneCm", new TranslatableText("stat.pigOneCm"), Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat CM_HORSE = new DistanceStat("stat.horseOneCm", new TranslatableText("stat.horseOneCm"), Stat.DISTANCE_FORMATTER).setLocal().register();
    public static Stat JUMPS = new DistanceStat("stat.jump", new TranslatableText("stat.jump")).setLocal().register();
    public static Stat DROPS = new DistanceStat("stat.drop", new TranslatableText("stat.drop")).setLocal().register();
    public static Stat DAMAGE_DEALT = new DistanceStat("stat.damageDealt", new TranslatableText("stat.damageDealt"), Stat.DIVIDE_BY_TEN_FORMATTER).register();
    public static Stat DAMAGE_TAKEN = new DistanceStat("stat.damageTaken", new TranslatableText("stat.damageTaken"), Stat.DIVIDE_BY_TEN_FORMATTER).register();
    public static Stat DEATHS = new DistanceStat("stat.deaths", new TranslatableText("stat.deaths")).register();
    public static Stat MOBS_KILLED = new DistanceStat("stat.mobKills", new TranslatableText("stat.mobKills")).register();
    public static Stat ANIMALS_BRED = new DistanceStat("stat.animalsBred", new TranslatableText("stat.animalsBred")).register();
    public static Stat PLAYERS_KILLED = new DistanceStat("stat.playerKills", new TranslatableText("stat.playerKills")).register();
    public static Stat FISH_CAUGHT = new DistanceStat("stat.fishCaught", new TranslatableText("stat.fishCaught")).register();
    public static Stat JUNK_FISHED = new DistanceStat("stat.junkFished", new TranslatableText("stat.junkFished")).register();
    public static Stat TREASURE_FISHED = new DistanceStat("stat.treasureFished", new TranslatableText("stat.treasureFished")).register();
    public static Stat TALKED_TO_VILLAGER = new DistanceStat("stat.talkedToVillager", new TranslatableText("stat.talkedToVillager")).register();
    public static Stat TRADED_WITH_VILLAGER = new DistanceStat("stat.tradedWithVillager", new TranslatableText("stat.tradedWithVillager")).register();
    public static Stat CAKE_SLICES_EATEN = new DistanceStat("stat.cakeSlicesEaten", new TranslatableText("stat.cakeSlicesEaten")).register();
    public static Stat CAULDRONS_FILLED = new DistanceStat("stat.cauldronFilled", new TranslatableText("stat.cauldronFilled")).register();
    public static Stat CAULDRONS_USED = new DistanceStat("stat.cauldronUsed", new TranslatableText("stat.cauldronUsed")).register();
    public static Stat ARMOR_CLEANED = new DistanceStat("stat.armorCleaned", new TranslatableText("stat.armorCleaned")).register();
    public static Stat BANNER_CLEANED = new DistanceStat("stat.bannerCleaned", new TranslatableText("stat.bannerCleaned")).register();
    public static Stat BREWING_STAND_INTERACTIONS = new DistanceStat("stat.brewingstandInteraction", new TranslatableText("stat.brewingstandInteraction"))
        .register();
    public static Stat BEACON_INTERACTIONS = new DistanceStat("stat.beaconInteraction", new TranslatableText("stat.beaconInteraction")).register();
    public static Stat DROPPERS_INSPECTED = new DistanceStat("stat.dropperInspected", new TranslatableText("stat.dropperInspected")).register();
    public static Stat HOPPERS_INSPECTED = new DistanceStat("stat.hopperInspected", new TranslatableText("stat.hopperInspected")).register();
    public static Stat DISPENSERS_INSPECTED = new DistanceStat("stat.dispenserInspected", new TranslatableText("stat.dispenserInspected")).register();
    public static Stat NOTE_BLOCKS_PLAYED = new DistanceStat("stat.noteblockPlayed", new TranslatableText("stat.noteblockPlayed")).register();
    public static Stat NOTE_BLOCKS_TUNED = new DistanceStat("stat.noteblockTuned", new TranslatableText("stat.noteblockTuned")).register();
    public static Stat FLOWERS_POTTED = new DistanceStat("stat.flowerPotted", new TranslatableText("stat.flowerPotted")).register();
    public static Stat TRAPPED_CHESTS_TRIGGERED = new DistanceStat("stat.trappedChestTriggered", new TranslatableText("stat.trappedChestTriggered")).register();
    public static Stat ENDER_CHESTS_OPENED = new DistanceStat("stat.enderchestOpened", new TranslatableText("stat.enderchestOpened")).register();
    public static Stat ITEMS_ENCHANTED = new DistanceStat("stat.itemEnchanted", new TranslatableText("stat.itemEnchanted")).register();
    public static Stat RECORDS_PLAYED = new DistanceStat("stat.recordPlayed", new TranslatableText("stat.recordPlayed")).register();
    public static Stat FURNACE_INTERACTIONS = new DistanceStat("stat.furnaceInteraction", new TranslatableText("stat.furnaceInteraction")).register();
    public static Stat CRAFTING_TABLE_INTERACTIONS = new DistanceStat("stat.craftingTableInteraction", new TranslatableText("stat.workbenchInteraction"))
        .register();
    public static Stat CHESTS_OPENED = new DistanceStat("stat.chestOpened", new TranslatableText("stat.chestOpened")).register();
    public static final Stat[] BLOCKS_MINED = new Stat[4096];
    public static final Stat[] ITEMS_CRAFTED = new Stat[32000];
    public static final Stat[] ITEMS_USED = new Stat[32000];
    public static final Stat[] ITEMS_BROKEN = new Stat[32000];

    public static void init() {
        initBlocksMinedStats();
        initItemsUsedStats();
        initItemsBrokenStats();
        initItemsCraftedStats();
        Achievements.init();
        Entities.init();
    }

    private static void initItemsCraftedStats() {
        HashSet var0 = Sets.newHashSet();

        for (Recipe var2 : CraftingManager.getInstance().getRecipes()) {
            if (var2.getResult() != null) {
                var0.add(var2.getResult().getItem());
            }
        }

        for (ItemStack var7 : SmeltingManager.getInstance().getRecipes().values()) {
            var0.add(var7.getItem());
        }

        for (Item var8 : var0) {
            if (var8 != null) {
                int var3 = Item.getId(var8);
                String var4 = translationKey(var8);
                if (var4 != null) {
                    ITEMS_CRAFTED[var3] = new ItemStat(
                            "stat.craftItem.", var4, new TranslatableText("stat.craftItem", new ItemStack(var8).getDisplayName()), var8
                        )
                        .register();
                }
            }
        }

        mergeBlockStats(ITEMS_CRAFTED);
    }

    private static void initBlocksMinedStats() {
        for (Block var1 : Block.REGISTRY) {
            Item var2 = Item.byBlock(var1);
            if (var2 != null) {
                int var3 = Block.getId(var1);
                String var4 = translationKey(var2);
                if (var4 != null && var1.hasStats()) {
                    BLOCKS_MINED[var3] = new ItemStat(
                            "stat.mineBlock.", var4, new TranslatableText("stat.mineBlock", new ItemStack(var1).getDisplayName()), var2
                        )
                        .register();
                    MINED.add((ItemStat)BLOCKS_MINED[var3]);
                }
            }
        }

        mergeBlockStats(BLOCKS_MINED);
    }

    private static void initItemsUsedStats() {
        for (Item var1 : Item.REGISTRY) {
            if (var1 != null) {
                int var2 = Item.getId(var1);
                String var3 = translationKey(var1);
                if (var3 != null) {
                    ITEMS_USED[var2] = new ItemStat("stat.useItem.", var3, new TranslatableText("stat.useItem", new ItemStack(var1).getDisplayName()), var1)
                        .register();
                    if (!(var1 instanceof BlockItem)) {
                        USED.add((ItemStat)ITEMS_USED[var2]);
                    }
                }
            }
        }

        mergeBlockStats(ITEMS_USED);
    }

    private static void initItemsBrokenStats() {
        for (Item var1 : Item.REGISTRY) {
            if (var1 != null) {
                int var2 = Item.getId(var1);
                String var3 = translationKey(var1);
                if (var3 != null && var1.isDamageable()) {
                    ITEMS_BROKEN[var2] = new ItemStat(
                            "stat.breakItem.", var3, new TranslatableText("stat.breakItem", new ItemStack(var1).getDisplayName()), var1
                        )
                        .register();
                }
            }
        }

        mergeBlockStats(ITEMS_BROKEN);
    }

    private static String translationKey(Item var0) {
        Identifier var1 = (Identifier)Item.REGISTRY.getKey(var0);
        return var1 != null ? var1.toString().replace(':', '.') : null;
    }

    private static void mergeBlockStats(Stat[] var0) {
        mergeBlockStats(var0, Blocks.WATER, Blocks.FLOWING_WATER);
        mergeBlockStats(var0, Blocks.LAVA, Blocks.FLOWING_LAVA);
        mergeBlockStats(var0, Blocks.LIT_PUMPKIN, Blocks.PUMPKIN);
        mergeBlockStats(var0, Blocks.LIT_FURNACE, Blocks.FURNACE);
        mergeBlockStats(var0, Blocks.LIT_REDSTONE_ORE, Blocks.REDSTONE_ORE);
        mergeBlockStats(var0, Blocks.POWERED_REPEATER, Blocks.REPEATER);
        mergeBlockStats(var0, Blocks.POWERED_COMPARATOR, Blocks.COMPARATOR);
        mergeBlockStats(var0, Blocks.REDSTONE_TORCH, Blocks.UNLIT_REDSTONE_TORCH);
        mergeBlockStats(var0, Blocks.LIT_REDSTONE_LAMP, Blocks.REDSTONE_LAMP);
        mergeBlockStats(var0, Blocks.DOUBLE_STONE_SLAB, Blocks.STONE_SLAB);
        mergeBlockStats(var0, Blocks.DOUBLE_WOODEN_SLAB, Blocks.WOODEN_SLAB);
        mergeBlockStats(var0, Blocks.DOUBLE_RED_SANDSTONE_SLAB, Blocks.RED_SANDSTONE_SLAB);
        mergeBlockStats(var0, Blocks.GRASS, Blocks.DIRT);
        mergeBlockStats(var0, Blocks.FARMLAND, Blocks.DIRT);
    }

    private static void mergeBlockStats(Stat[] var0, Block var1, Block var2) {
        int var3 = Block.getId(var1);
        int var4 = Block.getId(var2);
        if (var0[var3] != null && var0[var4] == null) {
            var0[var4] = var0[var3];
        } else {
            ALL.remove(var0[var3]);
            MINED.remove(var0[var3]);
            GENERAL.remove(var0[var3]);
            var0[var3] = var0[var4];
        }
    }

    public static Stat createEntityKillStat(Entities__SpawnEggData var0) {
        String var1 = Entities.getKey(var0.id);
        return var1 == null
            ? null
            : new Stat("stat.killEntity." + var1, new TranslatableText("stat.entityKill", new TranslatableText("entity." + var1 + ".name"))).register();
    }

    public static Stat createKilledByEntityStat(Entities__SpawnEggData var0) {
        String var1 = Entities.getKey(var0.id);
        return var1 == null
            ? null
            : new Stat("stat.entityKilledBy." + var1, new TranslatableText("stat.entityKilledBy", new TranslatableText("entity." + var1 + ".name"))).register();
    }

    public static Stat byKey(String var0) {
        return (Stat)BY_KEY.get(var0);
    }
}

