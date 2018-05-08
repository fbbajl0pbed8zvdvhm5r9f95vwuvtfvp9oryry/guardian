package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_2984396 extends NamespacedSchema {
    public C_2984396() {
        super("V1451.3");
    }

    @Override
    protected void m_9493160() {
        C_3486144.m_7664441(this, m_4189576(this), C_2512127.m_5720004(this));
    }

    protected static Map<String, Supplier<C_4932706>> m_4189576(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = C_3683466.m_3514547(c_2367458);
        c_2367458.m_6828827(map, "minecraft:egg");
        c_2367458.m_6828827(map, "minecraft:ender_pearl");
        c_2367458.m_6828827(map, "minecraft:fireball");
        c_2367458.m_1827204(map, "minecraft:potion", string -> C_3580359.m_6105835("Potion", C_3580359.f_3739301.m_5264018(c_2367458)));
        c_2367458.m_6828827(map, "minecraft:small_fireball");
        c_2367458.m_6828827(map, "minecraft:snowball");
        c_2367458.m_6828827(map, "minecraft:wither_skull");
        c_2367458.m_6828827(map, "minecraft:xp_bottle");
        c_2367458.m_4735297(map, "minecraft:arrow", () -> C_3580359.m_6105835("inBlockState", C_3580359.f_5092771.m_5264018(c_2367458)));
        c_2367458.m_4735297(
            map, "minecraft:enderman", () -> C_3580359.m_6069340("carriedBlockState", C_3580359.f_5092771.m_5264018(c_2367458), C_0555610.m_2827522(c_2367458))
        );
        c_2367458.m_4735297(
            map,
            "minecraft:falling_block",
            () -> C_3580359.m_5084778("BlockState", C_3580359.f_5092771.m_5264018(c_2367458), "TileEntityData", C_3580359.f_2715054.m_5264018(c_2367458))
        );
        c_2367458.m_4735297(map, "minecraft:spectral_arrow", () -> C_3580359.m_6105835("inBlockState", C_3580359.f_5092771.m_5264018(c_2367458)));
        c_2367458.m_4735297(
            map,
            "minecraft:chest_minecart",
            () -> C_3580359.m_5084778(
                "Items", C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)), "DisplayState", C_3580359.f_5092771.m_5264018(c_2367458)
            )
        );
        c_2367458.m_4735297(map, "minecraft:commandblock_minecart", () -> C_3580359.m_6105835("DisplayState", C_3580359.f_5092771.m_5264018(c_2367458)));
        c_2367458.m_4735297(map, "minecraft:furnace_minecart", () -> C_3580359.m_6105835("DisplayState", C_3580359.f_5092771.m_5264018(c_2367458)));
        c_2367458.m_4735297(
            map,
            "minecraft:hopper_minecart",
            () -> C_3580359.m_5084778(
                "Items", C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)), "DisplayState", C_3580359.f_5092771.m_5264018(c_2367458)
            )
        );
        c_2367458.m_4735297(map, "minecraft:minecart", () -> C_3580359.m_6105835("DisplayState", C_3580359.f_5092771.m_5264018(c_2367458)));
        c_2367458.m_4735297(
            map,
            "minecraft:spawner_minecart",
            () -> C_3580359.m_6069340("DisplayState", C_3580359.f_5092771.m_5264018(c_2367458), C_3580359.f_4822976.m_5264018(c_2367458))
        );
        c_2367458.m_4735297(map, "minecraft:tnt_minecart", () -> C_3580359.m_6105835("DisplayState", C_3580359.f_5092771.m_5264018(c_2367458)));
        return map;
    }
}

