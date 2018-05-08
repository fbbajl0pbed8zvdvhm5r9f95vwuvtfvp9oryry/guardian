package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_27908529 extends NamespacedSchema {
    public C_27908529() {
        super("V1451.2");
    }

    @Override
    protected void m_38279574() {
        C_18704686.m_06647566(this, C_13445011.m_92318873(this), m_16456547(this));
    }

    protected static Map<String, Supplier<C_00455740>> m_16456547(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = C_74171665.m_48465909(c_16776919);
        c_16776919.m_22822763(map, "minecraft:piston", string -> C_17592268.m_52596825("blockState", C_17592268.f_38658452.m_97104800(c_16776919)));
        return map;
    }
}

