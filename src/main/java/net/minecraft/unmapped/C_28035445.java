package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_28035445 extends NamespacedSchema {
    @Override
    protected void m_38279574() {
        m_19850304(this, C_13445011.m_92318873(this), C_67935498.m_14509232(this));
    }

    public static void m_19850304(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        C_99180863.m_96274627(c_16776919, map, map2);
        c_16776919.m_36778807(false, "hotbar", () -> C_17592268.m_46942576(C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919))));
    }
}

