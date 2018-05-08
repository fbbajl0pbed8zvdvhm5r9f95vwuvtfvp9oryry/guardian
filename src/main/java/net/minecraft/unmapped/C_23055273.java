package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_23055273 extends NamespacedSchema {
    public C_23055273() {
        super("V1451.3");
    }

    @Override
    protected void m_38279574() {
        C_18704686.m_06647566(this, m_64538209(this), C_27908529.m_16456547(this));
    }

    protected static Map<String, Supplier<C_00455740>> m_64538209(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = C_13445011.m_92318873(c_16776919);
        c_16776919.m_79700567(map, "minecraft:egg");
        c_16776919.m_79700567(map, "minecraft:ender_pearl");
        c_16776919.m_79700567(map, "minecraft:fireball");
        c_16776919.m_22822763(map, "minecraft:potion", string -> C_17592268.m_52596825("Potion", C_17592268.f_31537164.m_97104800(c_16776919)));
        c_16776919.m_79700567(map, "minecraft:small_fireball");
        c_16776919.m_79700567(map, "minecraft:snowball");
        c_16776919.m_79700567(map, "minecraft:wither_skull");
        c_16776919.m_79700567(map, "minecraft:xp_bottle");
        c_16776919.m_49239632(map, "minecraft:arrow", () -> C_17592268.m_52596825("inBlockState", C_17592268.f_38658452.m_97104800(c_16776919)));
        c_16776919.m_49239632(
            map,
            "minecraft:enderman",
            () -> C_17592268.m_63771250("carriedBlockState", C_17592268.f_38658452.m_97104800(c_16776919), C_35606293.m_92805970(c_16776919))
        );
        c_16776919.m_49239632(
            map,
            "minecraft:falling_block",
            () -> C_17592268.m_60011126(
                "BlockState", C_17592268.f_38658452.m_97104800(c_16776919), "TileEntityData", C_17592268.f_52617100.m_97104800(c_16776919)
            )
        );
        c_16776919.m_49239632(map, "minecraft:spectral_arrow", () -> C_17592268.m_52596825("inBlockState", C_17592268.f_38658452.m_97104800(c_16776919)));
        c_16776919.m_49239632(
            map,
            "minecraft:chest_minecart",
            () -> C_17592268.m_60011126(
                "Items", C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)), "DisplayState", C_17592268.f_38658452.m_97104800(c_16776919)
            )
        );
        c_16776919.m_49239632(map, "minecraft:commandblock_minecart", () -> C_17592268.m_52596825("DisplayState", C_17592268.f_38658452.m_97104800(c_16776919)));
        c_16776919.m_49239632(map, "minecraft:furnace_minecart", () -> C_17592268.m_52596825("DisplayState", C_17592268.f_38658452.m_97104800(c_16776919)));
        c_16776919.m_49239632(
            map,
            "minecraft:hopper_minecart",
            () -> C_17592268.m_60011126(
                "Items", C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)), "DisplayState", C_17592268.f_38658452.m_97104800(c_16776919)
            )
        );
        c_16776919.m_49239632(map, "minecraft:minecart", () -> C_17592268.m_52596825("DisplayState", C_17592268.f_38658452.m_97104800(c_16776919)));
        c_16776919.m_49239632(
            map,
            "minecraft:spawner_minecart",
            () -> C_17592268.m_63771250("DisplayState", C_17592268.f_38658452.m_97104800(c_16776919), C_17592268.f_72103131.m_97104800(c_16776919))
        );
        c_16776919.m_49239632(map, "minecraft:tnt_minecart", () -> C_17592268.m_52596825("DisplayState", C_17592268.f_38658452.m_97104800(c_16776919)));
        return map;
    }
}

