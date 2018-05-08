package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_74171665 extends NamespacedSchema {
    public C_74171665() {
        super("V1451");
    }

    @Override
    protected void m_38279574() {
        C_28035445.m_19850304(this, C_13445011.m_92318873(this), m_48465909(this));
    }

    protected static Map<String, Supplier<C_00455740>> m_48465909(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = C_67935498.m_14509232(c_16776919);
        c_16776919.m_49239632(
            map, "minecraft:trapped_chest", () -> C_17592268.m_52596825("Items", C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)))
        );
        return map;
    }
}

