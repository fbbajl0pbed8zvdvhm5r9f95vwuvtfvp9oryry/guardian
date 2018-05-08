package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_07284136 extends C_16776919 {
    public C_07284136() {
        super("V106");
    }

    @Override
    protected void m_38279574() {
        m_16350727(this, C_35606293.m_23887048(this), C_69176614.m_04362351(this));
    }

    public static void m_16350727(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        C_60660911.m_35494675(c_16776919, map, map2);
        c_16776919.m_36778807(
            true,
            "untagged_spawner",
            () -> C_17592268.m_60011126(
                "SpawnPotentials",
                C_17592268.m_99867739(C_17592268.m_95104174("Entity", C_17592268.f_56349174.m_97104800(c_16776919))),
                "SpawnData",
                C_17592268.f_56349174.m_97104800(c_16776919)
            )
        );
    }
}

