package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_07284136 extends C_16776919 {
    public C_07284136(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    @Override
    public void m_08817192(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        super.m_08817192(c_16776919, map, map2);
        c_16776919.m_36778807(
            true,
            C_17592268.f_72103131,
            () -> C_17592268.m_60011126(
                "SpawnPotentials",
                C_17592268.m_99867739(C_17592268.m_95104174("Entity", C_17592268.f_56349174.m_97104800(c_16776919))),
                "SpawnData",
                C_17592268.f_56349174.m_97104800(c_16776919)
            )
        );
    }
}

