package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_72373308 extends NamespacedSchema {
    public C_72373308() {
        super("V1451.4");
    }

    @Override
    protected void m_38279574() {
        m_52490027(this, C_23055273.m_64538209(this), C_27908529.m_16456547(this));
    }

    public static void m_52490027(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        C_18704686.m_06647566(c_16776919, map, map2);
        c_16776919.m_36778807(false, "block_name", () -> C_17592268.m_55339833(C_17592268.m_73240577()));
    }
}

