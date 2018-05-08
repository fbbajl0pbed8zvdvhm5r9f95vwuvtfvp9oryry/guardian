package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.nbt.NbtElement;
import net.minecraft.unmapped.C_00455740;
import net.minecraft.unmapped.C_04470497;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_69176614;
import net.minecraft.unmapped.C_90432826;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ItemBlockEntityTagFix extends C_16776919 {
    private static final Logger LOGGER = LogManager.getLogger();
    protected static final Map<String, String> OLD_IDS = Maps.newHashMap();
    protected static final Function<NbtElement, NbtElement> NEW_IDS = nbtElement -> C_69176614.m_47229947(nbtElement, OLD_IDS, "ArmorStand");

    public ItemBlockEntityTagFix() {
        super("V704");
    }

    @Override
    protected void m_38279574() {
        m_67382275(this, C_90432826.m_38821119(this), m_07415094(this));
    }

    protected static void m_99232085(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> C_17592268.m_52596825("Items", C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919))));
    }

    @Override
    public C_50967849<?> m_93744930(C_17592268.C_73437414 c_73437414, String string) {
        return Objects.equals(c_73437414.m_39296074(), C_17592268.f_52617100.m_39296074())
            ? super.m_93744930(c_73437414, m_37335615(string))
            : super.m_93744930(c_73437414, string);
    }

    protected static Map<String, Supplier<C_00455740>> m_07415094(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = Maps.newHashMap();
        m_99232085(c_16776919, map, "minecraft:furnace");
        m_99232085(c_16776919, map, "minecraft:chest");
        c_16776919.m_79700567(map, "minecraft:ender_chest");
        c_16776919.m_22822763(map, "minecraft:jukebox", string -> C_17592268.m_52596825("RecordItem", C_17592268.f_31537164.m_97104800(c_16776919)));
        m_99232085(c_16776919, map, "minecraft:dispenser");
        m_99232085(c_16776919, map, "minecraft:dropper");
        c_16776919.m_79700567(map, "minecraft:sign");
        c_16776919.m_22822763(map, "minecraft:mob_spawner", string -> C_17592268.f_72103131.m_97104800(c_16776919));
        c_16776919.m_79700567(map, "minecraft:noteblock");
        c_16776919.m_79700567(map, "minecraft:piston");
        m_99232085(c_16776919, map, "minecraft:brewing_stand");
        c_16776919.m_79700567(map, "minecraft:enchanting_table");
        c_16776919.m_79700567(map, "minecraft:end_portal");
        c_16776919.m_79700567(map, "minecraft:beacon");
        c_16776919.m_79700567(map, "minecraft:skull");
        c_16776919.m_79700567(map, "minecraft:daylight_detector");
        m_99232085(c_16776919, map, "minecraft:hopper");
        c_16776919.m_79700567(map, "minecraft:comparator");
        c_16776919.m_22822763(
            map,
            "minecraft:flower_pot",
            string -> C_17592268.m_52596825(
                "Item", C_17592268.m_88431945(C_17592268.m_55339833(C_17592268.m_79412863()), C_17592268.f_88183208.m_97104800(c_16776919))
            )
        );
        c_16776919.m_79700567(map, "minecraft:banner");
        c_16776919.m_79700567(map, "minecraft:structure_block");
        c_16776919.m_79700567(map, "minecraft:end_gateway");
        c_16776919.m_79700567(map, "minecraft:command_block");
        return map;
    }

    public static void m_67382275(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        C_04470497.m_28321566(c_16776919, map, map2);
        c_16776919.m_36778807(false, "block_entity", () -> C_17592268.m_07507935("id", C_17592268.m_73240577(), map2));
        c_16776919.m_36778807(
            true,
            "item_stack",
            () -> C_17592268.m_85802030(
                C_17592268.m_60011126(
                    "id",
                    C_17592268.f_88183208.m_97104800(c_16776919),
                    "tag",
                    C_17592268.m_01880754(
                        "EntityTag",
                        C_17592268.f_56349174.m_97104800(c_16776919),
                        "BlockEntityTag",
                        C_17592268.f_52617100.m_97104800(c_16776919),
                        "CanDestroy",
                        C_17592268.m_99867739(C_17592268.f_92231324.m_97104800(c_16776919)),
                        "CanPlaceOn",
                        C_17592268.m_99867739(C_17592268.f_92231324.m_97104800(c_16776919))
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

