package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_06708521 extends NamespacedSchema {
    public C_06708521(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    @Override
    public void m_08817192(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        super.m_08817192(c_16776919, map, map2);
        c_16776919.m_36778807(
            false,
            C_17592268.f_73426393,
            () -> C_17592268.m_52596825(
                "data",
                C_17592268.m_52596825(
                    "Features",
                    C_17592268.m_46942576(
                        C_17592268.m_52596825(
                            "Children",
                            C_17592268.m_99867739(
                                C_17592268.m_01880754(
                                    "CA",
                                    C_17592268.f_38658452.m_97104800(c_16776919),
                                    "CB",
                                    C_17592268.f_38658452.m_97104800(c_16776919),
                                    "CC",
                                    C_17592268.f_38658452.m_97104800(c_16776919),
                                    "CD",
                                    C_17592268.f_38658452.m_97104800(c_16776919)
                                )
                            )
                        )
                    )
                )
            )
        );
    }
}

