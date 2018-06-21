package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.unmapped.C_1585647;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4294117;
import net.minecraft.unmapped.C_4932706;
import net.minecraft.unmapped.C_8215692;
import net.minecraft.unmapped.C_8785082;
import net.minecraft.unmapped.C_9475358;
import net.minecraft.util.Utils;

public class ItemBlockEntityTagFix extends C_2367458 {
    protected static final Map<String, String> OLD_IDS = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("minecraft:furnace", "minecraft:furnace");
        hashMap.put("minecraft:lit_furnace", "minecraft:furnace");
        hashMap.put("minecraft:chest", "minecraft:chest");
        hashMap.put("minecraft:trapped_chest", "minecraft:chest");
        hashMap.put("minecraft:ender_chest", "minecraft:ender_chest");
        hashMap.put("minecraft:jukebox", "minecraft:jukebox");
        hashMap.put("minecraft:dispenser", "minecraft:dispenser");
        hashMap.put("minecraft:dropper", "minecraft:dropper");
        hashMap.put("minecraft:sign", "minecraft:sign");
        hashMap.put("minecraft:mob_spawner", "minecraft:mob_spawner");
        hashMap.put("minecraft:noteblock", "minecraft:noteblock");
        hashMap.put("minecraft:brewing_stand", "minecraft:brewing_stand");
        hashMap.put("minecraft:enhanting_table", "minecraft:enchanting_table");
        hashMap.put("minecraft:command_block", "minecraft:command_block");
        hashMap.put("minecraft:beacon", "minecraft:beacon");
        hashMap.put("minecraft:skull", "minecraft:skull");
        hashMap.put("minecraft:daylight_detector", "minecraft:daylight_detector");
        hashMap.put("minecraft:hopper", "minecraft:hopper");
        hashMap.put("minecraft:banner", "minecraft:banner");
        hashMap.put("minecraft:flower_pot", "minecraft:flower_pot");
        hashMap.put("minecraft:repeating_command_block", "minecraft:command_block");
        hashMap.put("minecraft:chain_command_block", "minecraft:command_block");
        hashMap.put("minecraft:shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:white_shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:orange_shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:magenta_shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:light_blue_shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:yellow_shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:lime_shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:pink_shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:gray_shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:silver_shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:cyan_shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:purple_shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:blue_shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:brown_shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:green_shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:red_shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:black_shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:bed", "minecraft:bed");
        hashMap.put("minecraft:light_gray_shulker_box", "minecraft:shulker_box");
        hashMap.put("minecraft:banner", "minecraft:banner");
        hashMap.put("minecraft:white_banner", "minecraft:banner");
        hashMap.put("minecraft:orange_banner", "minecraft:banner");
        hashMap.put("minecraft:magenta_banner", "minecraft:banner");
        hashMap.put("minecraft:light_blue_banner", "minecraft:banner");
        hashMap.put("minecraft:yellow_banner", "minecraft:banner");
        hashMap.put("minecraft:lime_banner", "minecraft:banner");
        hashMap.put("minecraft:pink_banner", "minecraft:banner");
        hashMap.put("minecraft:gray_banner", "minecraft:banner");
        hashMap.put("minecraft:silver_banner", "minecraft:banner");
        hashMap.put("minecraft:cyan_banner", "minecraft:banner");
        hashMap.put("minecraft:purple_banner", "minecraft:banner");
        hashMap.put("minecraft:blue_banner", "minecraft:banner");
        hashMap.put("minecraft:brown_banner", "minecraft:banner");
        hashMap.put("minecraft:green_banner", "minecraft:banner");
        hashMap.put("minecraft:red_banner", "minecraft:banner");
        hashMap.put("minecraft:black_banner", "minecraft:banner");
        hashMap.put("minecraft:standing_sign", "minecraft:sign");
        hashMap.put("minecraft:wall_sign", "minecraft:sign");
        hashMap.put("minecraft:piston_head", "minecraft:piston");
        hashMap.put("minecraft:daylight_detector_inverted", "minecraft:daylight_detector");
        hashMap.put("minecraft:unpowered_comparator", "minecraft:comparator");
        hashMap.put("minecraft:powered_comparator", "minecraft:comparator");
        hashMap.put("minecraft:wall_banner", "minecraft:banner");
        hashMap.put("minecraft:standing_banner", "minecraft:banner");
        hashMap.put("minecraft:structure_block", "minecraft:structure_block");
        hashMap.put("minecraft:end_portal", "minecraft:end_portal");
        hashMap.put("minecraft:end_gateway", "minecraft:end_gateway");
        hashMap.put("minecraft:sign", "minecraft:sign");
        hashMap.put("minecraft:shield", "minecraft:banner");
    });
    protected static final C_4294117.C_6992832 NEW_IDS = new C_4294117.C_6992832() {
        @Override
        public <T> T m_7934524(C_8785082<T> c_8785082, T object) {
            return C_1585647.m_3020681(new C_8215692<>(c_8785082, object), ItemBlockEntityTagFix.OLD_IDS, "ArmorStand");
        }
    };

    public ItemBlockEntityTagFix(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    protected static void m_0325533(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, String string) {
        c_2367458.m_4735297(map, string, () -> C_3580359.m_6105835("Items", C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458))));
    }

    @Override
    public C_9475358<?> m_6278252(C_3580359.C_4939535 c_4939535, String string) {
        return Objects.equals(c_4939535.typeName(), C_3580359.f_2715054.typeName())
            ? super.m_6278252(c_4939535, m_3583339(string))
            : super.m_6278252(c_4939535, string);
    }

    @Override
    protected Map<String, Supplier<C_4932706>> m_2292066(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = Maps.newHashMap();
        m_0325533(c_2367458, map, "minecraft:furnace");
        m_0325533(c_2367458, map, "minecraft:chest");
        c_2367458.m_6828827(map, "minecraft:ender_chest");
        c_2367458.m_1827204(map, "minecraft:jukebox", string -> C_3580359.m_6105835("RecordItem", C_3580359.f_3739301.m_5264018(c_2367458)));
        m_0325533(c_2367458, map, "minecraft:dispenser");
        m_0325533(c_2367458, map, "minecraft:dropper");
        c_2367458.m_6828827(map, "minecraft:sign");
        c_2367458.m_1827204(map, "minecraft:mob_spawner", string -> C_3580359.f_4822976.m_5264018(c_2367458));
        c_2367458.m_6828827(map, "minecraft:noteblock");
        c_2367458.m_6828827(map, "minecraft:piston");
        m_0325533(c_2367458, map, "minecraft:brewing_stand");
        c_2367458.m_6828827(map, "minecraft:enchanting_table");
        c_2367458.m_6828827(map, "minecraft:end_portal");
        c_2367458.m_6828827(map, "minecraft:beacon");
        c_2367458.m_6828827(map, "minecraft:skull");
        c_2367458.m_6828827(map, "minecraft:daylight_detector");
        m_0325533(c_2367458, map, "minecraft:hopper");
        c_2367458.m_6828827(map, "minecraft:comparator");
        c_2367458.m_1827204(
            map,
            "minecraft:flower_pot",
            string -> C_3580359.m_6105835("Item", C_3580359.m_8327565(C_3580359.m_7181426(C_3580359.m_2631574()), C_3580359.f_6399317.m_5264018(c_2367458)))
        );
        c_2367458.m_6828827(map, "minecraft:banner");
        c_2367458.m_6828827(map, "minecraft:structure_block");
        c_2367458.m_6828827(map, "minecraft:end_gateway");
        c_2367458.m_6828827(map, "minecraft:command_block");
        return map;
    }

    @Override
    public void m_7004238(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        super.m_7004238(c_2367458, map, map2);
        c_2367458.m_7997887(false, C_3580359.f_2715054, () -> C_3580359.m_3071852("id", C_3580359.m_0433448(), map2));
        c_2367458.m_7997887(
            true,
            C_3580359.f_3739301,
            () -> C_3580359.m_3073695(
                C_3580359.m_5084778(
                    "id",
                    C_3580359.f_6399317.m_5264018(c_2367458),
                    "tag",
                    C_3580359.m_1135012(
                        "EntityTag",
                        C_3580359.f_5351318.m_5264018(c_2367458),
                        "BlockEntityTag",
                        C_3580359.f_2715054.m_5264018(c_2367458),
                        "CanDestroy",
                        C_3580359.m_7051433(C_3580359.f_8006064.m_5264018(c_2367458)),
                        "CanPlaceOn",
                        C_3580359.m_7051433(C_3580359.f_8006064.m_5264018(c_2367458))
                    )
                ),
                NEW_IDS,
                C_4294117.C_6992832.f_9483541
            )
        );
    }
}

