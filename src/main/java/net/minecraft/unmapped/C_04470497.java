package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_04470497 extends C_16776919 {
    public C_04470497() {
        super("V135");
    }

    @Override
    protected void m_38279574() {
        m_28321566(this, C_04040474.m_29059516(this), C_69176614.m_04362351(this));
    }

    public static void m_28321566(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        C_07284136.m_16350727(c_16776919, map, map2);
        c_16776919.m_36778807(
            false,
            "player",
            () -> C_17592268.m_43979844(
                "RootVehicle",
                C_17592268.m_52596825("Entity", C_17592268.f_56349174.m_97104800(c_16776919)),
                "Inventory",
                C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)),
                "EnderItems",
                C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919))
            )
        );
        c_16776919.m_36778807(
            true,
            "entity",
            () -> C_17592268.m_63771250(
                "Passengers", C_17592268.m_99867739(C_17592268.f_56349174.m_97104800(c_16776919)), C_17592268.f_06849254.m_97104800(c_16776919)
            )
        );
    }
}

