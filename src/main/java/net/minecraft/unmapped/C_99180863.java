package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_99180863 extends C_16776919 {
    public C_99180863(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    @Override
    public void m_08817192(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        super.m_08817192(c_16776919, map, map2);
        c_16776919.m_36778807(
            false,
            C_17592268.f_67382933,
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
        c_16776919.m_36778807(false, C_17592268.f_29083242, () -> C_17592268.m_46942576(C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919))));
    }
}

