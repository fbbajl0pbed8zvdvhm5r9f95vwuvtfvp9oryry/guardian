package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_04409523 extends NamespacedSchema {
    public C_04409523() {
        super("V1470");
    }

    @Override
    protected void m_38279574() {
        C_27997083.m_66203678(this, m_02339857(this), C_05446286.m_45237837(this));
    }

    protected static void m_83959581(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> C_35606293.m_92805970(c_16776919));
    }

    protected static Map<String, Supplier<C_00455740>> m_02339857(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = C_05446286.m_99716082(c_16776919);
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

