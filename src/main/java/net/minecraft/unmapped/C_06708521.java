package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_06708521 extends NamespacedSchema {
    public C_06708521() {
        super("V1451.6");
    }

    @Override
    protected void m_38279574() {
        m_67246484(this, C_23055273.m_64538209(this), C_37350404.m_09844113(this));
    }

    public static void m_67246484(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        C_72373308.m_52490027(c_16776919, map, map2);
        c_16776919.m_36778807(
            false,
            "saved_data",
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

