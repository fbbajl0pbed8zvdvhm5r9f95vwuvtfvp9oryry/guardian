package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

public class C_6797747 extends C_2182729 {
    private static final Map<String, Pair<String, String>> f_4783461 = Maps.newHashMap();
    private static final Map<String, String> f_4376483 = Maps.newHashMap();

    public C_6797747(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        return this.m_2540837("StatsCounterFix", this.m_6724949().m_2073957(C_3580359.f_1489295), c_2062529 -> {
            NbtCompound nbtCompound = c_2062529.m_9099615(c_4742812);
            return c_2062529.m_1112527(c_4742812, this.m_7191498(nbtCompound));
        });
    }

    protected NbtCompound m_7191498(NbtCompound nbtCompound) {
        NbtCompound nbtCompound2 = new NbtCompound();

        for (String string : nbtCompound.getKeys()) {
            if (nbtCompound.contains(string, 3)) {
                String string2;
                String string3;
                if (f_4783461.containsKey(string)) {
                    Pair<String, String> pair = f_4783461.get(string);
                    string2 = pair.getLeft();
                    string3 = pair.getRight();
                } else {
                    int i = StringUtils.ordinalIndexOf(string, ".", 2);
                    if (i < 0) {
                        continue;
                    }

                    String string4 = string.substring(0, i);
                    if ("stat.mineBlock".equals(string4)) {
                        string2 = "minecraft:mined";
                        string3 = this.m_9394110(string.substring(i + 1).replace('.', ':'));
                    } else {
                        if (!f_4376483.containsKey(string4)) {
                            continue;
                        }

                        string2 = f_4376483.get(string4);
                        String string8 = string.substring(i + 1).replace('.', ':');
                        String string9 = this.m_9297696(string8, 0);
                        string3 = string9 == null ? string8 : string9;
                    }
                }

                if (!nbtCompound2.contains(string2)) {
                    nbtCompound2.put(string2, new NbtCompound());
                }

                nbtCompound2.getCompound(string2).putInt(string3, nbtCompound.getInt(string));
            }
        }

        NbtCompound nbtCompound3 = new NbtCompound();
        nbtCompound3.put("stats", nbtCompound2);
        return nbtCompound3;
    }

    @Nullable
    protected String m_9297696(String string, int i) {
        return C_4434994.m_9043352(string, i);
    }

    protected String m_9394110(String string) {
        return C_2770879.m_2852143(string);
    }

    static {
        f_4783461.put("stat.leaveGame", Pair.of("minecraft:custom", "minecraft:leave_game"));
        f_4783461.put("stat.playOneMinute", Pair.of("minecraft:custom", "minecraft:play_one_minute"));
        f_4783461.put("stat.timeSinceDeath", Pair.of("minecraft:custom", "minecraft:time_since_death"));
        f_4783461.put("stat.sneakTime", Pair.of("minecraft:custom", "minecraft:sneak_time"));
        f_4783461.put("stat.walkOneCm", Pair.of("minecraft:custom", "minecraft:walk_one_cm"));
        f_4783461.put("stat.crouchOneCm", Pair.of("minecraft:custom", "minecraft:crouch_one_cm"));
        f_4783461.put("stat.sprintOneCm", Pair.of("minecraft:custom", "minecraft:sprint_one_cm"));
        f_4783461.put("stat.swimOneCm", Pair.of("minecraft:custom", "minecraft:swim_one_cm"));
        f_4783461.put("stat.fallOneCm", Pair.of("minecraft:custom", "minecraft:fall_one_cm"));
        f_4783461.put("stat.climbOneCm", Pair.of("minecraft:custom", "minecraft:climb_one_cm"));
        f_4783461.put("stat.flyOneCm", Pair.of("minecraft:custom", "minecraft:fly_one_cm"));
        f_4783461.put("stat.diveOneCm", Pair.of("minecraft:custom", "minecraft:dive_one_cm"));
        f_4783461.put("stat.minecartOneCm", Pair.of("minecraft:custom", "minecraft:minecart_one_cm"));
        f_4783461.put("stat.boatOneCm", Pair.of("minecraft:custom", "minecraft:boat_one_cm"));
        f_4783461.put("stat.pigOneCm", Pair.of("minecraft:custom", "minecraft:pig_one_cm"));
        f_4783461.put("stat.horseOneCm", Pair.of("minecraft:custom", "minecraft:horse_one_cm"));
        f_4783461.put("stat.aviateOneCm", Pair.of("minecraft:custom", "minecraft:aviate_one_cm"));
        f_4783461.put("stat.jump", Pair.of("minecraft:custom", "minecraft:jump"));
        f_4783461.put("stat.drop", Pair.of("minecraft:custom", "minecraft:drop"));
        f_4783461.put("stat.damageDealt", Pair.of("minecraft:custom", "minecraft:damage_dealt"));
        f_4783461.put("stat.damageTaken", Pair.of("minecraft:custom", "minecraft:damage_taken"));
        f_4783461.put("stat.deaths", Pair.of("minecraft:custom", "minecraft:deaths"));
        f_4783461.put("stat.mobKills", Pair.of("minecraft:custom", "minecraft:mob_kills"));
        f_4783461.put("stat.animalsBred", Pair.of("minecraft:custom", "minecraft:animals_bred"));
        f_4783461.put("stat.playerKills", Pair.of("minecraft:custom", "minecraft:player_kills"));
        f_4783461.put("stat.fishCaught", Pair.of("minecraft:custom", "minecraft:fish_caught"));
        f_4783461.put("stat.talkedToVillager", Pair.of("minecraft:custom", "minecraft:talked_to_villager"));
        f_4783461.put("stat.tradedWithVillager", Pair.of("minecraft:custom", "minecraft:traded_with_villager"));
        f_4783461.put("stat.cakeSlicesEaten", Pair.of("minecraft:custom", "minecraft:eat_cake_slice"));
        f_4783461.put("stat.cauldronFilled", Pair.of("minecraft:custom", "minecraft:fill_cauldron"));
        f_4783461.put("stat.cauldronUsed", Pair.of("minecraft:custom", "minecraft:use_cauldron"));
        f_4783461.put("stat.armorCleaned", Pair.of("minecraft:custom", "minecraft:clean_armor"));
        f_4783461.put("stat.bannerCleaned", Pair.of("minecraft:custom", "minecraft:clean_banner"));
        f_4783461.put("stat.brewingstandInteraction", Pair.of("minecraft:custom", "minecraft:interact_with_brewingstand"));
        f_4783461.put("stat.beaconInteraction", Pair.of("minecraft:custom", "minecraft:interact_with_beacon"));
        f_4783461.put("stat.dropperInspected", Pair.of("minecraft:custom", "minecraft:inspect_dropper"));
        f_4783461.put("stat.hopperInspected", Pair.of("minecraft:custom", "minecraft:inspect_hopper"));
        f_4783461.put("stat.dispenserInspected", Pair.of("minecraft:custom", "minecraft:inspect_dispenser"));
        f_4783461.put("stat.noteblockPlayed", Pair.of("minecraft:custom", "minecraft:play_noteblock"));
        f_4783461.put("stat.noteblockTuned", Pair.of("minecraft:custom", "minecraft:tune_noteblock"));
        f_4783461.put("stat.flowerPotted", Pair.of("minecraft:custom", "minecraft:pot_flower"));
        f_4783461.put("stat.trappedChestTriggered", Pair.of("minecraft:custom", "minecraft:trigger_trapped_chest"));
        f_4783461.put("stat.enderchestOpened", Pair.of("minecraft:custom", "minecraft:open_enderchest"));
        f_4783461.put("stat.itemEnchanted", Pair.of("minecraft:custom", "minecraft:enchant_item"));
        f_4783461.put("stat.recordPlayed", Pair.of("minecraft:custom", "minecraft:play_record"));
        f_4783461.put("stat.furnaceInteraction", Pair.of("minecraft:custom", "minecraft:interact_with_furnace"));
        f_4783461.put("stat.craftingTableInteraction", Pair.of("minecraft:custom", "minecraft:interact_with_crafting_table"));
        f_4783461.put("stat.chestOpened", Pair.of("minecraft:custom", "minecraft:open_chest"));
        f_4783461.put("stat.sleepInBed", Pair.of("minecraft:custom", "minecraft:sleep_in_bed"));
        f_4783461.put("stat.shulkerBoxOpened", Pair.of("minecraft:custom", "minecraft:open_shulker_box"));
        f_4376483.put("stat.craftItem", "minecraft:crafted");
        f_4376483.put("stat.useItem", "minecraft:used");
        f_4376483.put("stat.breakItem", "minecraft:broken");
        f_4376483.put("stat.pickup", "minecraft:picked_up");
        f_4376483.put("stat.drop", "minecraft:dropped");
    }
}

