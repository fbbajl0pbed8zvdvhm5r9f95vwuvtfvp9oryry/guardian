package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_18704686 extends NamespacedSchema {
    public C_18704686(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    @Override
    public void m_08817192(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        super.m_08817192(c_16776919, map, map2);
        c_16776919.m_36778807(
            false,
            C_17592268.f_90491188,
            () -> C_17592268.m_95104174(
                "Level",
                C_17592268.m_01880754(
                    "Entities",
                    C_17592268.m_99867739(C_17592268.f_56349174.m_97104800(c_16776919)),
                    "TileEntities",
                    C_17592268.m_99867739(C_17592268.f_52617100.m_97104800(c_16776919)),
                    "TileTicks",
                    C_17592268.m_99867739(C_17592268.m_95104174("i", C_17592268.f_92231324.m_97104800(c_16776919))),
                    "Sections",
                    C_17592268.m_99867739(C_17592268.m_52596825("Palette", C_17592268.m_99867739(C_17592268.f_38658452.m_97104800(c_16776919))))
                )
            )
        );
    }
}

