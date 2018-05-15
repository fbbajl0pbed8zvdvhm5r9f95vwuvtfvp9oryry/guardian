package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_27908529 extends NamespacedSchema {
    public C_27908529(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    @Override
    protected Map<String, Supplier<C_00455740>> m_41376092(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = super.m_41376092(c_16776919);
        c_16776919.m_22822763(map, "minecraft:piston", string -> C_17592268.m_52596825("blockState", C_17592268.f_38658452.m_97104800(c_16776919)));
        return map;
    }
}

