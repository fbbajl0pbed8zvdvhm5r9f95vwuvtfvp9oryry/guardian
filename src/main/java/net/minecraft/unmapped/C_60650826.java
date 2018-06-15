package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Utils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

public class C_60650826 extends C_78351241 {
    private static final Map<String, Pair<String, String>> f_97260200 = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("stat.leaveGame", Pair.of("minecraft:custom", "minecraft:leave_game"));
        hashMap.put("stat.playOneMinute", Pair.of("minecraft:custom", "minecraft:play_one_minute"));
        hashMap.put("stat.timeSinceDeath", Pair.of("minecraft:custom", "minecraft:time_since_death"));
        hashMap.put("stat.sneakTime", Pair.of("minecraft:custom", "minecraft:sneak_time"));
        hashMap.put("stat.walkOneCm", Pair.of("minecraft:custom", "minecraft:walk_one_cm"));
        hashMap.put("stat.crouchOneCm", Pair.of("minecraft:custom", "minecraft:crouch_one_cm"));
        hashMap.put("stat.sprintOneCm", Pair.of("minecraft:custom", "minecraft:sprint_one_cm"));
        hashMap.put("stat.swimOneCm", Pair.of("minecraft:custom", "minecraft:swim_one_cm"));
        hashMap.put("stat.fallOneCm", Pair.of("minecraft:custom", "minecraft:fall_one_cm"));
        hashMap.put("stat.climbOneCm", Pair.of("minecraft:custom", "minecraft:climb_one_cm"));
        hashMap.put("stat.flyOneCm", Pair.of("minecraft:custom", "minecraft:fly_one_cm"));
        hashMap.put("stat.diveOneCm", Pair.of("minecraft:custom", "minecraft:dive_one_cm"));
        hashMap.put("stat.minecartOneCm", Pair.of("minecraft:custom", "minecraft:minecart_one_cm"));
        hashMap.put("stat.boatOneCm", Pair.of("minecraft:custom", "minecraft:boat_one_cm"));
        hashMap.put("stat.pigOneCm", Pair.of("minecraft:custom", "minecraft:pig_one_cm"));
        hashMap.put("stat.horseOneCm", Pair.of("minecraft:custom", "minecraft:horse_one_cm"));
        hashMap.put("stat.aviateOneCm", Pair.of("minecraft:custom", "minecraft:aviate_one_cm"));
        hashMap.put("stat.jump", Pair.of("minecraft:custom", "minecraft:jump"));
        hashMap.put("stat.drop", Pair.of("minecraft:custom", "minecraft:drop"));
        hashMap.put("stat.damageDealt", Pair.of("minecraft:custom", "minecraft:damage_dealt"));
        hashMap.put("stat.damageTaken", Pair.of("minecraft:custom", "minecraft:damage_taken"));
        hashMap.put("stat.deaths", Pair.of("minecraft:custom", "minecraft:deaths"));
        hashMap.put("stat.mobKills", Pair.of("minecraft:custom", "minecraft:mob_kills"));
        hashMap.put("stat.animalsBred", Pair.of("minecraft:custom", "minecraft:animals_bred"));
        hashMap.put("stat.playerKills", Pair.of("minecraft:custom", "minecraft:player_kills"));
        hashMap.put("stat.fishCaught", Pair.of("minecraft:custom", "minecraft:fish_caught"));
        hashMap.put("stat.talkedToVillager", Pair.of("minecraft:custom", "minecraft:talked_to_villager"));
        hashMap.put("stat.tradedWithVillager", Pair.of("minecraft:custom", "minecraft:traded_with_villager"));
        hashMap.put("stat.cakeSlicesEaten", Pair.of("minecraft:custom", "minecraft:eat_cake_slice"));
        hashMap.put("stat.cauldronFilled", Pair.of("minecraft:custom", "minecraft:fill_cauldron"));
        hashMap.put("stat.cauldronUsed", Pair.of("minecraft:custom", "minecraft:use_cauldron"));
        hashMap.put("stat.armorCleaned", Pair.of("minecraft:custom", "minecraft:clean_armor"));
        hashMap.put("stat.bannerCleaned", Pair.of("minecraft:custom", "minecraft:clean_banner"));
        hashMap.put("stat.brewingstandInteraction", Pair.of("minecraft:custom", "minecraft:interact_with_brewingstand"));
        hashMap.put("stat.beaconInteraction", Pair.of("minecraft:custom", "minecraft:interact_with_beacon"));
        hashMap.put("stat.dropperInspected", Pair.of("minecraft:custom", "minecraft:inspect_dropper"));
        hashMap.put("stat.hopperInspected", Pair.of("minecraft:custom", "minecraft:inspect_hopper"));
        hashMap.put("stat.dispenserInspected", Pair.of("minecraft:custom", "minecraft:inspect_dispenser"));
        hashMap.put("stat.noteblockPlayed", Pair.of("minecraft:custom", "minecraft:play_noteblock"));
        hashMap.put("stat.noteblockTuned", Pair.of("minecraft:custom", "minecraft:tune_noteblock"));
        hashMap.put("stat.flowerPotted", Pair.of("minecraft:custom", "minecraft:pot_flower"));
        hashMap.put("stat.trappedChestTriggered", Pair.of("minecraft:custom", "minecraft:trigger_trapped_chest"));
        hashMap.put("stat.enderchestOpened", Pair.of("minecraft:custom", "minecraft:open_enderchest"));
        hashMap.put("stat.itemEnchanted", Pair.of("minecraft:custom", "minecraft:enchant_item"));
        hashMap.put("stat.recordPlayed", Pair.of("minecraft:custom", "minecraft:play_record"));
        hashMap.put("stat.furnaceInteraction", Pair.of("minecraft:custom", "minecraft:interact_with_furnace"));
        hashMap.put("stat.craftingTableInteraction", Pair.of("minecraft:custom", "minecraft:interact_with_crafting_table"));
        hashMap.put("stat.chestOpened", Pair.of("minecraft:custom", "minecraft:open_chest"));
        hashMap.put("stat.sleepInBed", Pair.of("minecraft:custom", "minecraft:sleep_in_bed"));
        hashMap.put("stat.shulkerBoxOpened", Pair.of("minecraft:custom", "minecraft:open_shulker_box"));
    });
    private static final Map<String, String> f_37926738 = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("stat.craftItem", "minecraft:crafted");
        hashMap.put("stat.useItem", "minecraft:used");
        hashMap.put("stat.breakItem", "minecraft:broken");
        hashMap.put("stat.pickup", "minecraft:picked_up");
        hashMap.put("stat.drop", "minecraft:dropped");
    });

    public C_60650826(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        return this.m_72574737(
            "StatsCounterFix",
            this.m_72622138().m_12844247(C_17592268.f_35772802),
            c_32811432 -> c_32811432.m_21880976(C_17592268.m_72489512(), this::m_36850868)
        );
    }

    protected NbtCompound m_36850868(NbtCompound nbtCompound) {
        NbtCompound nbtCompound2 = new NbtCompound();

        for (String string : nbtCompound.getKeys()) {
            if (nbtCompound.contains(string, 3)) {
                String string2;
                String string3;
                if (f_97260200.containsKey(string)) {
                    Pair<String, String> pair = f_97260200.get(string);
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
                        string3 = this.m_33835869(string.substring(i + 1).replace('.', ':'));
                    } else {
                        if (!f_37926738.containsKey(string4)) {
                            continue;
                        }

                        string2 = f_37926738.get(string4);
                        String string8 = string.substring(i + 1).replace('.', ':');
                        String string9 = this.m_85801257(string8, 0);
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
    protected String m_85801257(String string, int i) {
        return C_37931705.m_24001424(string, i);
    }

    protected String m_33835869(String string) {
        return C_80754635.m_50565347(string);
    }
}

