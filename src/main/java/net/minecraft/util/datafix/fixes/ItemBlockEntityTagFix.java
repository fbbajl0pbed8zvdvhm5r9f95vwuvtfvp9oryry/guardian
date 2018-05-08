package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.nbt.NbtElement;
import net.minecraft.unmapped.C_1585647;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4932706;
import net.minecraft.unmapped.C_7684347;
import net.minecraft.unmapped.C_9475358;
import net.minecraft.unmapped.C_9587901;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ItemBlockEntityTagFix extends C_2367458 {
    private static final Logger LOGGER = LogManager.getLogger();
    protected static final Map<String, String> OLD_IDS = Maps.newHashMap();
    protected static final Function<NbtElement, NbtElement> NEW_IDS = nbtElement -> C_1585647.m_3020681(nbtElement, OLD_IDS, "ArmorStand");

    public ItemBlockEntityTagFix() {
        super("V704");
    }

    @Override
    protected void m_9493160() {
        m_3751555(this, C_9587901.m_6968685(this), m_3905499(this));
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

    protected static Map<String, Supplier<C_4932706>> m_3905499(C_2367458 c_2367458) {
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

    public static void m_3751555(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        C_7684347.m_7887164(c_2367458, map, map2);
        c_2367458.m_7997887(false, "block_entity", () -> C_3580359.m_3071852("id", C_3580359.m_0433448(), map2));
        c_2367458.m_7997887(
            true,
            "item_stack",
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
                Function.identity()
            )
        );
    }

    static {
        Map<String, String> map = OLD_IDS;
        map.put("minecraft:furnace", "minecraft:furnace");
        map.put("minecraft:lit_furnace", "minecraft:furnace");
        map.put("minecraft:chest", "minecraft:chest");
        map.put("minecraft:trapped_chest", "minecraft:chest");
        map.put("minecraft:ender_chest", "minecraft:ender_chest");
        map.put("minecraft:jukebox", "minecraft:jukebox");
        map.put("minecraft:dispenser", "minecraft:dispenser");
        map.put("minecraft:dropper", "minecraft:dropper");
        map.put("minecraft:sign", "minecraft:sign");
        map.put("minecraft:mob_spawner", "minecraft:mob_spawner");
        map.put("minecraft:noteblock", "minecraft:noteblock");
        map.put("minecraft:brewing_stand", "minecraft:brewing_stand");
        map.put("minecraft:enhanting_table", "minecraft:enchanting_table");
        map.put("minecraft:command_block", "minecraft:command_block");
        map.put("minecraft:beacon", "minecraft:beacon");
        map.put("minecraft:skull", "minecraft:skull");
        map.put("minecraft:daylight_detector", "minecraft:daylight_detector");
        map.put("minecraft:hopper", "minecraft:hopper");
        map.put("minecraft:banner", "minecraft:banner");
        map.put("minecraft:flower_pot", "minecraft:flower_pot");
        map.put("minecraft:repeating_command_block", "minecraft:command_block");
        map.put("minecraft:chain_command_block", "minecraft:command_block");
        map.put("minecraft:shulker_box", "minecraft:shulker_box");
        map.put("minecraft:white_shulker_box", "minecraft:shulker_box");
        map.put("minecraft:orange_shulker_box", "minecraft:shulker_box");
        map.put("minecraft:magenta_shulker_box", "minecraft:shulker_box");
        map.put("minecraft:light_blue_shulker_box", "minecraft:shulker_box");
        map.put("minecraft:yellow_shulker_box", "minecraft:shulker_box");
        map.put("minecraft:lime_shulker_box", "minecraft:shulker_box");
        map.put("minecraft:pink_shulker_box", "minecraft:shulker_box");
        map.put("minecraft:gray_shulker_box", "minecraft:shulker_box");
        map.put("minecraft:silver_shulker_box", "minecraft:shulker_box");
        map.put("minecraft:cyan_shulker_box", "minecraft:shulker_box");
        map.put("minecraft:purple_shulker_box", "minecraft:shulker_box");
        map.put("minecraft:blue_shulker_box", "minecraft:shulker_box");
        map.put("minecraft:brown_shulker_box", "minecraft:shulker_box");
        map.put("minecraft:green_shulker_box", "minecraft:shulker_box");
        map.put("minecraft:red_shulker_box", "minecraft:shulker_box");
        map.put("minecraft:black_shulker_box", "minecraft:shulker_box");
        map.put("minecraft:bed", "minecraft:bed");
        map.put("minecraft:light_gray_shulker_box", "minecraft:shulker_box");
        map.put("minecraft:banner", "minecraft:banner");
        map.put("minecraft:white_banner", "minecraft:banner");
        map.put("minecraft:orange_banner", "minecraft:banner");
        map.put("minecraft:magenta_banner", "minecraft:banner");
        map.put("minecraft:light_blue_banner", "minecraft:banner");
        map.put("minecraft:yellow_banner", "minecraft:banner");
        map.put("minecraft:lime_banner", "minecraft:banner");
        map.put("minecraft:pink_banner", "minecraft:banner");
        map.put("minecraft:gray_banner", "minecraft:banner");
        map.put("minecraft:silver_banner", "minecraft:banner");
        map.put("minecraft:cyan_banner", "minecraft:banner");
        map.put("minecraft:purple_banner", "minecraft:banner");
        map.put("minecraft:blue_banner", "minecraft:banner");
        map.put("minecraft:brown_banner", "minecraft:banner");
        map.put("minecraft:green_banner", "minecraft:banner");
        map.put("minecraft:red_banner", "minecraft:banner");
        map.put("minecraft:black_banner", "minecraft:banner");
        map.put("minecraft:standing_sign", "minecraft:sign");
        map.put("minecraft:wall_sign", "minecraft:sign");
        map.put("minecraft:piston_head", "minecraft:piston");
        map.put("minecraft:daylight_detector_inverted", "minecraft:daylight_detector");
        map.put("minecraft:unpowered_comparator", "minecraft:comparator");
        map.put("minecraft:powered_comparator", "minecraft:comparator");
        map.put("minecraft:wall_banner", "minecraft:banner");
        map.put("minecraft:standing_banner", "minecraft:banner");
        map.put("minecraft:structure_block", "minecraft:structure_block");
        map.put("minecraft:end_portal", "minecraft:end_portal");
        map.put("minecraft:end_gateway", "minecraft:end_gateway");
        map.put("minecraft:sign", "minecraft:sign");
        map.put("minecraft:shield", "minecraft:banner");
    }
}

