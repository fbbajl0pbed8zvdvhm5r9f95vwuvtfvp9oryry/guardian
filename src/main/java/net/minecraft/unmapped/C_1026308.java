package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import net.minecraft.nbt.NbtCompound;

public class C_1026308 extends C_2182729 {
    private static final ImmutableMap<String, C_3327223<String, ImmutableMap<String, String>>> f_0011283 = ImmutableMap.<String, C_3327223<String, ImmutableMap<String, String>>>builder()
        .put(
            "EndCity",
            C_3327223.m_4516495(
                "ECP",
                ImmutableMap.<String, String>builder()
                    .put("second_floor", "second_floor_1")
                    .put("third_floor", "third_floor_1")
                    .put("third_floor_c", "third_floor_2")
                    .build()
            )
        )
        .put(
            "Mansion",
            C_3327223.m_4516495(
                "WMP",
                ImmutableMap.<String, String>builder()
                    .put("carpet_south", "carpet_south_1")
                    .put("carpet_west", "carpet_west_1")
                    .put("indoors_door", "indoors_door_1")
                    .put("indoors_wall", "indoors_wall_1")
                    .build()
            )
        )
        .put(
            "Igloo",
            C_3327223.m_4516495(
                "Iglu",
                ImmutableMap.<String, String>builder()
                    .put("minecraft:igloo/igloo_bottom", "minecraft:igloo/bottom")
                    .put("minecraft:igloo/igloo_middle", "minecraft:igloo/middle")
                    .put("minecraft:igloo/igloo_top", "minecraft:igloo/top")
                    .build()
            )
        )
        .put(
            "Ocean_Ruin",
            C_3327223.m_4516495(
                "ORP",
                ImmutableMap.<String, String>builder()
                    .put("minecraft:ruin/big_ruin1_brick", "minecraft:underwater_ruin/big_brick_1")
                    .put("minecraft:ruin/big_ruin2_brick", "minecraft:underwater_ruin/big_brick_2")
                    .put("minecraft:ruin/big_ruin3_brick", "minecraft:underwater_ruin/big_brick_3")
                    .put("minecraft:ruin/big_ruin8_brick", "minecraft:underwater_ruin/big_brick_8")
                    .put("minecraft:ruin/big_ruin1_cracked", "minecraft:underwater_ruin/big_cracked_1")
                    .put("minecraft:ruin/big_ruin2_cracked", "minecraft:underwater_ruin/big_cracked_2")
                    .put("minecraft:ruin/big_ruin3_cracked", "minecraft:underwater_ruin/big_cracked_3")
                    .put("minecraft:ruin/big_ruin8_cracked", "minecraft:underwater_ruin/big_cracked_8")
                    .put("minecraft:ruin/big_ruin1_mossy", "minecraft:underwater_ruin/big_mossy_1")
                    .put("minecraft:ruin/big_ruin2_mossy", "minecraft:underwater_ruin/big_mossy_2")
                    .put("minecraft:ruin/big_ruin3_mossy", "minecraft:underwater_ruin/big_mossy_3")
                    .put("minecraft:ruin/big_ruin8_mossy", "minecraft:underwater_ruin/big_mossy_8")
                    .put("minecraft:ruin/big_ruin_warm4", "minecraft:underwater_ruin/big_warm_4")
                    .put("minecraft:ruin/big_ruin_warm5", "minecraft:underwater_ruin/big_warm_5")
                    .put("minecraft:ruin/big_ruin_warm6", "minecraft:underwater_ruin/big_warm_6")
                    .put("minecraft:ruin/big_ruin_warm7", "minecraft:underwater_ruin/big_warm_7")
                    .put("minecraft:ruin/ruin1_brick", "minecraft:underwater_ruin/brick_1")
                    .put("minecraft:ruin/ruin2_brick", "minecraft:underwater_ruin/brick_2")
                    .put("minecraft:ruin/ruin3_brick", "minecraft:underwater_ruin/brick_3")
                    .put("minecraft:ruin/ruin4_brick", "minecraft:underwater_ruin/brick_4")
                    .put("minecraft:ruin/ruin5_brick", "minecraft:underwater_ruin/brick_5")
                    .put("minecraft:ruin/ruin6_brick", "minecraft:underwater_ruin/brick_6")
                    .put("minecraft:ruin/ruin7_brick", "minecraft:underwater_ruin/brick_7")
                    .put("minecraft:ruin/ruin8_brick", "minecraft:underwater_ruin/brick_8")
                    .put("minecraft:ruin/ruin1_cracked", "minecraft:underwater_ruin/cracked_1")
                    .put("minecraft:ruin/ruin2_cracked", "minecraft:underwater_ruin/cracked_2")
                    .put("minecraft:ruin/ruin3_cracked", "minecraft:underwater_ruin/cracked_3")
                    .put("minecraft:ruin/ruin4_cracked", "minecraft:underwater_ruin/cracked_4")
                    .put("minecraft:ruin/ruin5_cracked", "minecraft:underwater_ruin/cracked_5")
                    .put("minecraft:ruin/ruin6_cracked", "minecraft:underwater_ruin/cracked_6")
                    .put("minecraft:ruin/ruin7_cracked", "minecraft:underwater_ruin/cracked_7")
                    .put("minecraft:ruin/ruin8_cracked", "minecraft:underwater_ruin/cracked_8")
                    .put("minecraft:ruin/ruin1_mossy", "minecraft:underwater_ruin/mossy_1")
                    .put("minecraft:ruin/ruin2_mossy", "minecraft:underwater_ruin/mossy_2")
                    .put("minecraft:ruin/ruin3_mossy", "minecraft:underwater_ruin/mossy_3")
                    .put("minecraft:ruin/ruin4_mossy", "minecraft:underwater_ruin/mossy_4")
                    .put("minecraft:ruin/ruin5_mossy", "minecraft:underwater_ruin/mossy_5")
                    .put("minecraft:ruin/ruin6_mossy", "minecraft:underwater_ruin/mossy_6")
                    .put("minecraft:ruin/ruin7_mossy", "minecraft:underwater_ruin/mossy_7")
                    .put("minecraft:ruin/ruin8_mossy", "minecraft:underwater_ruin/mossy_8")
                    .put("minecraft:ruin/ruin_warm1", "minecraft:underwater_ruin/warm_1")
                    .put("minecraft:ruin/ruin_warm2", "minecraft:underwater_ruin/warm_2")
                    .put("minecraft:ruin/ruin_warm3", "minecraft:underwater_ruin/warm_3")
                    .put("minecraft:ruin/ruin_warm4", "minecraft:underwater_ruin/warm_4")
                    .put("minecraft:ruin/ruin_warm5", "minecraft:underwater_ruin/warm_5")
                    .put("minecraft:ruin/ruin_warm6", "minecraft:underwater_ruin/warm_6")
                    .put("minecraft:ruin/ruin_warm7", "minecraft:underwater_ruin/warm_7")
                    .put("minecraft:ruin/ruin_warm8", "minecraft:underwater_ruin/warm_8")
                    .put("minecraft:ruin/big_brick_1", "minecraft:underwater_ruin/big_brick_1")
                    .put("minecraft:ruin/big_brick_2", "minecraft:underwater_ruin/big_brick_2")
                    .put("minecraft:ruin/big_brick_3", "minecraft:underwater_ruin/big_brick_3")
                    .put("minecraft:ruin/big_brick_8", "minecraft:underwater_ruin/big_brick_8")
                    .put("minecraft:ruin/big_mossy_1", "minecraft:underwater_ruin/big_mossy_1")
                    .put("minecraft:ruin/big_mossy_2", "minecraft:underwater_ruin/big_mossy_2")
                    .put("minecraft:ruin/big_mossy_3", "minecraft:underwater_ruin/big_mossy_3")
                    .put("minecraft:ruin/big_mossy_8", "minecraft:underwater_ruin/big_mossy_8")
                    .put("minecraft:ruin/big_cracked_1", "minecraft:underwater_ruin/big_cracked_1")
                    .put("minecraft:ruin/big_cracked_2", "minecraft:underwater_ruin/big_cracked_2")
                    .put("minecraft:ruin/big_cracked_3", "minecraft:underwater_ruin/big_cracked_3")
                    .put("minecraft:ruin/big_cracked_8", "minecraft:underwater_ruin/big_cracked_8")
                    .put("minecraft:ruin/big_warm_4", "minecraft:underwater_ruin/big_warm_4")
                    .put("minecraft:ruin/big_warm_5", "minecraft:underwater_ruin/big_warm_5")
                    .put("minecraft:ruin/big_warm_6", "minecraft:underwater_ruin/big_warm_6")
                    .put("minecraft:ruin/big_warm_7", "minecraft:underwater_ruin/big_warm_7")
                    .build()
            )
        )
        .build();

    public C_1026308(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_0114598);
        C_4742812<?> c_4742812 = c_9475358.m_7558365("Children");
        return this.m_2540837(
            "ChunkStructuresTemplateRenameFix",
            c_9475358,
            c_2062529 -> c_2062529.m_4467880(
                c_4742812,
                c_20625292 -> c_20625292.m_9613191(
                    C_3580359.m_4619061(), nbtCompound -> this.m_7038924(c_2062529.m_9099615(C_3580359.m_4619061()), nbtCompound)
                )
            )
        );
    }

    private NbtCompound m_7038924(NbtCompound nbtCompound, NbtCompound nbtCompound2) {
        String string = nbtCompound.getString("id");
        if (f_0011283.containsKey(string)) {
            C_3327223<String, ImmutableMap<String, String>> c_3327223 = f_0011283.get(string);
            if (c_3327223.m_1278000().equals(nbtCompound2.getString("id"))) {
                String string2 = nbtCompound2.getString("Template");
                nbtCompound2.putString("Template", c_3327223.m_2074969().getOrDefault(string2, string2));
            }
        }

        return nbtCompound2;
    }
}

