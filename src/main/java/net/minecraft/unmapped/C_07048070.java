package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_07048070 extends NamespacedSchema {
    public C_07048070(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    protected static void m_52356844(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> C_17592268.m_52596825("Items", C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919))));
    }

    @Override
    protected Map<String, Supplier<C_00455740>> m_41376092(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = super.m_41376092(c_16776919);
        m_52356844(c_16776919, map, "minecraft:shulker_box");
        return map;
    }
}

