package net.minecraft.unmapped;

import java.util.Objects;
import java.util.function.Function;

public class C_53162658 extends C_44893374 {
    public C_53162658(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "Villager trade fix", C_17592268.f_06849254, "minecraft:villager");
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        C_82644596<?> c_82644596 = c_32811432.m_42817709().m_75424284("Offers");
        C_82644596<?> c_826445962 = c_82644596.m_45374451().m_75424284("Recipes");
        C_50967849<?> c_50967849 = c_826445962.m_45374451();
        if (!(c_50967849 instanceof C_49663353.C_24725443)) {
            throw new IllegalStateException("Recipes are expected to be a list.");
        }

        C_49663353.C_24725443<?> c_24725443 = (C_49663353.C_24725443<?>)c_50967849;
        C_50967849<?> c_509678492 = c_24725443.m_71077336();
        C_82644596<?> c_826445963 = C_17592268.m_80820022(c_509678492);
        C_82644596<?> c_826445964 = c_509678492.m_75424284("buy");
        C_82644596<?> c_826445965 = c_509678492.m_75424284("buyB");
        C_82644596<?> c_826445966 = c_509678492.m_75424284("sell");
        C_82644596<C_16692459<String, String>> c_826445967 = C_17592268.m_30143339(
            "id", C_17592268.m_65684056(C_17592268.f_88183208.m_39296074(), C_17592268.m_73240577())
        );
        Function<C_32811432<?>, C_32811432<?>> function = c_32811432x -> this.m_94787268(c_826445967, c_32811432x);
        return c_32811432.m_93288156(
            c_82644596,
            c_32811432x -> c_32811432x.m_93288156(
                c_826445962,
                c_32811432xx -> c_32811432xx.m_93288156(
                    c_826445963,
                    c_32811432xxx -> c_32811432xxx.m_93288156(c_826445964, function).m_93288156(c_826445965, function).m_93288156(c_826445966, function)
                )
            )
        );
    }

    private C_32811432<?> m_94787268(C_82644596<C_16692459<String, String>> c_82644596, C_32811432<?> c_32811432) {
        return c_32811432.m_21880976(
            c_82644596, c_16692459 -> c_16692459.m_12029887(string -> Objects.equals(string, "minecraft:carved_pumpkin") ? "minecraft:pumpkin" : string)
        );
    }
}

