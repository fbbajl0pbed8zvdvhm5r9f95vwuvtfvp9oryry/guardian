package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;
import net.minecraft.util.datafix.fixes.ItemBlockEntityTagFix;

public class C_07048070 extends NamespacedSchema {
    public C_07048070() {
        super("V808");
    }

    @Override
    protected void m_38279574() {
        C_13445011.m_04104334(this, C_13445011.m_92318873(this), m_04182396(this));
    }

    protected static void m_52356844(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> C_17592268.m_52596825("Items", C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919))));
    }

    protected static Map<String, Supplier<C_00455740>> m_04182396(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = ItemBlockEntityTagFix.m_07415094(c_16776919);
        m_52356844(c_16776919, map, "minecraft:shulker_box");
        return map;
    }
}

