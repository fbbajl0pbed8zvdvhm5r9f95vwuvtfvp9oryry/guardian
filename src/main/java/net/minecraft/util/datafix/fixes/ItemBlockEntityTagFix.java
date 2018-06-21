package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.unmapped.C_00455740;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_30519644;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_55799772;
import net.minecraft.unmapped.C_69176614;
import net.minecraft.util.Utils;

public class ItemBlockEntityTagFix extends C_16776919 {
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
    protected static final C_55799772.C_22111894 NEW_IDS = new C_55799772.C_22111894() {
        @Override
        public <T> T m_38705633(C_30519644<T> c_30519644, T object) {
            return C_69176614.m_47229947(new C_22499196<>(c_30519644, object), ItemBlockEntityTagFix.OLD_IDS, "ArmorStand");
        }
    };

    public ItemBlockEntityTagFix(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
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

    @Override
    protected Map<String, Supplier<C_00455740>> m_41376092(C_16776919 c_16776919) {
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

    @Override
    public void m_08817192(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        super.m_08817192(c_16776919, map, map2);
        c_16776919.m_36778807(false, C_17592268.f_52617100, () -> C_17592268.m_07507935("id", C_17592268.m_73240577(), map2));
        c_16776919.m_36778807(
            true,
            C_17592268.f_31537164,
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
                C_55799772.C_22111894.f_88010124
            )
        );
    }
}

