package net.minecraft.unmapped;

import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public interface C_2686800 {
    C_2686800 f_1799754 = m_2110530("none");
    C_2686800 f_3374738 = m_2110530("armorer");
    C_2686800 f_2516148 = m_2110530("butcher");
    C_2686800 f_7645670 = m_2110530("cartographer");
    C_2686800 f_0822461 = m_2110530("cleric");
    C_2686800 f_8752463 = m_2110530("farmer");
    C_2686800 f_3287792 = m_2110530("fisherman");
    C_2686800 f_2651034 = m_2110530("fletcher");
    C_2686800 f_3085493 = m_2110530("leatherworker");
    C_2686800 f_6714482 = m_2110530("librarian");
    C_2686800 f_8216118 = m_2110530("mason");
    C_2686800 f_8773640 = m_2110530("nitwit");
    C_2686800 f_3453380 = m_2110530("shepherd");
    C_2686800 f_8775902 = m_2110530("toolsmith");
    C_2686800 f_5008122 = m_2110530("weaponsmith");

    static C_2686800 m_2110530(final String string) {
        return Registry.register(Registry.f_6709405, new Identifier(string), new C_2686800() {
            @Override
            public String toString() {
                return string;
            }
        });
    }
}

