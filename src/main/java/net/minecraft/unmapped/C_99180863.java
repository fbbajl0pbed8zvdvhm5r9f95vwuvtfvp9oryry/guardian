package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_99180863 extends C_16776919 {
    public C_99180863() {
        super("V1022");
    }

    @Override
    protected void m_38279574() {
        m_96274627(this, C_13445011.m_92318873(this), C_07048070.m_04182396(this));
    }

    public static void m_96274627(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        C_13445011.m_04104334(c_16776919, map, map2);
        c_16776919.m_36778807(
            false,
            "player",
            () -> C_17592268.m_28286194(
                "RootVehicle",
                C_17592268.m_52596825("Entity", C_17592268.f_56349174.m_97104800(c_16776919)),
                "Inventory",
                C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)),
                "EnderItems",
                C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)),
                "ShoulderEntityLeft",
                C_17592268.f_56349174.m_97104800(c_16776919),
                "ShoulderEntityRight",
                C_17592268.f_56349174.m_97104800(c_16776919)
            )
        );
    }
}

