package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_04409523 extends NamespacedSchema {
    public C_04409523(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    protected static void m_83959581(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> C_35606293.m_92805970(c_16776919));
    }

    @Override
    protected Map<String, Supplier<C_00455740>> m_96755247(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = super.m_96755247(c_16776919);
        m_83959581(c_16776919, map, "minecraft:turtle");
        m_83959581(c_16776919, map, "minecraft:cod_mob");
        m_83959581(c_16776919, map, "minecraft:tropical_fish");
        m_83959581(c_16776919, map, "minecraft:salmon_mob");
        m_83959581(c_16776919, map, "minecraft:puffer_fish");
        m_83959581(c_16776919, map, "minecraft:phantom");
        m_83959581(c_16776919, map, "minecraft:dolphin");
        m_83959581(c_16776919, map, "minecraft:drowned");
        c_16776919.m_22822763(map, "minecraft:trident", string -> C_17592268.m_52596825("inBlockState", C_17592268.f_38658452.m_97104800(c_16776919)));
        return map;
    }
}

