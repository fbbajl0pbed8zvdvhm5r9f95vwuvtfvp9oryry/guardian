package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.util.Utils;

public class C_97327515 extends C_78351241 {
    private static final Map<String, String> f_03586997 = ImmutableMap.<String, String>builder()
        .put("minecraft:recipes/brewing/speckled_melon", "minecraft:recipes/brewing/glistering_melon_slice")
        .put("minecraft:recipes/building_blocks/black_stained_hardened_clay", "minecraft:recipes/building_blocks/black_terracotta")
        .put("minecraft:recipes/building_blocks/blue_stained_hardened_clay", "minecraft:recipes/building_blocks/blue_terracotta")
        .put("minecraft:recipes/building_blocks/brown_stained_hardened_clay", "minecraft:recipes/building_blocks/brown_terracotta")
        .put("minecraft:recipes/building_blocks/cyan_stained_hardened_clay", "minecraft:recipes/building_blocks/cyan_terracotta")
        .put("minecraft:recipes/building_blocks/gray_stained_hardened_clay", "minecraft:recipes/building_blocks/gray_terracotta")
        .put("minecraft:recipes/building_blocks/green_stained_hardened_clay", "minecraft:recipes/building_blocks/green_terracotta")
        .put("minecraft:recipes/building_blocks/light_blue_stained_hardened_clay", "minecraft:recipes/building_blocks/light_blue_terracotta")
        .put("minecraft:recipes/building_blocks/light_gray_stained_hardened_clay", "minecraft:recipes/building_blocks/light_gray_terracotta")
        .put("minecraft:recipes/building_blocks/lime_stained_hardened_clay", "minecraft:recipes/building_blocks/lime_terracotta")
        .put("minecraft:recipes/building_blocks/magenta_stained_hardened_clay", "minecraft:recipes/building_blocks/magenta_terracotta")
        .put("minecraft:recipes/building_blocks/orange_stained_hardened_clay", "minecraft:recipes/building_blocks/orange_terracotta")
        .put("minecraft:recipes/building_blocks/pink_stained_hardened_clay", "minecraft:recipes/building_blocks/pink_terracotta")
        .put("minecraft:recipes/building_blocks/purple_stained_hardened_clay", "minecraft:recipes/building_blocks/purple_terracotta")
        .put("minecraft:recipes/building_blocks/red_stained_hardened_clay", "minecraft:recipes/building_blocks/red_terracotta")
        .put("minecraft:recipes/building_blocks/white_stained_hardened_clay", "minecraft:recipes/building_blocks/white_terracotta")
        .put("minecraft:recipes/building_blocks/yellow_stained_hardened_clay", "minecraft:recipes/building_blocks/yellow_terracotta")
        .put("minecraft:recipes/building_blocks/acacia_wooden_slab", "minecraft:recipes/building_blocks/acacia_slab")
        .put("minecraft:recipes/building_blocks/birch_wooden_slab", "minecraft:recipes/building_blocks/birch_slab")
        .put("minecraft:recipes/building_blocks/dark_oak_wooden_slab", "minecraft:recipes/building_blocks/dark_oak_slab")
        .put("minecraft:recipes/building_blocks/jungle_wooden_slab", "minecraft:recipes/building_blocks/jungle_slab")
        .put("minecraft:recipes/building_blocks/oak_wooden_slab", "minecraft:recipes/building_blocks/oak_slab")
        .put("minecraft:recipes/building_blocks/spruce_wooden_slab", "minecraft:recipes/building_blocks/spruce_slab")
        .put("minecraft:recipes/building_blocks/brick_block", "minecraft:recipes/building_blocks/bricks")
        .put("minecraft:recipes/building_blocks/chiseled_stonebrick", "minecraft:recipes/building_blocks/chiseled_stone_bricks")
        .put("minecraft:recipes/building_blocks/end_bricks", "minecraft:recipes/building_blocks/end_stone_bricks")
        .put("minecraft:recipes/building_blocks/lit_pumpkin", "minecraft:recipes/building_blocks/jack_o_lantern")
        .put("minecraft:recipes/building_blocks/magma", "minecraft:recipes/building_blocks/magma_block")
        .put("minecraft:recipes/building_blocks/melon_block", "minecraft:recipes/building_blocks/melon")
        .put("minecraft:recipes/building_blocks/mossy_stonebrick", "minecraft:recipes/building_blocks/mossy_stone_bricks")
        .put("minecraft:recipes/building_blocks/nether_brick", "minecraft:recipes/building_blocks/nether_bricks")
        .put("minecraft:recipes/building_blocks/pillar_quartz_block", "minecraft:recipes/building_blocks/quartz_pillar")
        .put("minecraft:recipes/building_blocks/red_nether_brick", "minecraft:recipes/building_blocks/red_nether_bricks")
        .put("minecraft:recipes/building_blocks/snow", "minecraft:recipes/building_blocks/snow_block")
        .put("minecraft:recipes/building_blocks/smooth_red_sandstone", "minecraft:recipes/building_blocks/cut_red_sandstone")
        .put("minecraft:recipes/building_blocks/smooth_sandstone", "minecraft:recipes/building_blocks/cut_sandstone")
        .put("minecraft:recipes/building_blocks/stonebrick", "minecraft:recipes/building_blocks/stone_bricks")
        .put("minecraft:recipes/building_blocks/stone_stairs", "minecraft:recipes/building_blocks/cobblestone_stairs")
        .put("minecraft:recipes/building_blocks/string_to_wool", "minecraft:recipes/building_blocks/white_wool_from_string")
        .put("minecraft:recipes/decorations/fence", "minecraft:recipes/decorations/oak_fence")
        .put("minecraft:recipes/decorations/purple_shulker_box", "minecraft:recipes/decorations/shulker_box")
        .put("minecraft:recipes/decorations/slime", "minecraft:recipes/decorations/slime_block")
        .put("minecraft:recipes/decorations/snow_layer", "minecraft:recipes/decorations/snow")
        .put("minecraft:recipes/misc/bone_meal_from_block", "minecraft:recipes/misc/bone_meal_from_bone_block")
        .put("minecraft:recipes/misc/bone_meal_from_bone", "minecraft:recipes/misc/bone_meal")
        .put("minecraft:recipes/misc/gold_ingot_from_block", "minecraft:recipes/misc/gold_ingot_from_gold_block")
        .put("minecraft:recipes/misc/iron_ingot_from_block", "minecraft:recipes/misc/iron_ingot_from_iron_block")
        .put("minecraft:recipes/redstone/fence_gate", "minecraft:recipes/redstone/oak_fence_gate")
        .put("minecraft:recipes/redstone/noteblock", "minecraft:recipes/redstone/note_block")
        .put("minecraft:recipes/redstone/trapdoor", "minecraft:recipes/redstone/oak_trapdoor")
        .put("minecraft:recipes/redstone/wooden_button", "minecraft:recipes/redstone/oak_button")
        .put("minecraft:recipes/redstone/wooden_door", "minecraft:recipes/redstone/oak_door")
        .put("minecraft:recipes/redstone/wooden_pressure_plate", "minecraft:recipes/redstone/oak_pressure_plate")
        .put("minecraft:recipes/transportation/boat", "minecraft:recipes/transportation/oak_boat")
        .put("minecraft:recipes/transportation/golden_rail", "minecraft:recipes/transportation/powered_rail")
        .build();

    public C_97327515(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected C_43273078 m_01806794() {
        return this.m_72574737(
            "AdvancementsFix",
            this.m_72622138().m_12844247(C_17592268.f_50974670),
            c_32811432 -> c_32811432.m_21880976(
                C_17592268.m_72489512(),
                c_22499196 -> Utils.m_35906685(
                    c_22499196.m_18835418()
                        .map(
                            map -> map.entrySet()
                                .stream()
                                .map(
                                    entry -> {
                                        C_22499196<?> c_224991962 = Utils.m_35906685(
                                            entry.getKey().m_14072185().map(string -> c_22499196.m_87124683(f_03586997.getOrDefault(string, string))),
                                            entry.getKey()
                                        );
                                        return C_16692459.m_80240729(c_224991962, entry.getValue());
                                    }
                                )
                                .collect(Collectors.toMap(C_16692459::m_91473050, C_16692459::m_43755248))
                        )
                        .map(c_22499196::m_13847146),
                    c_22499196
                )
            )
        );
    }
}

