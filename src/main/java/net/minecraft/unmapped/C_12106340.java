package net.minecraft.unmapped;

import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public interface C_12106340 {
    C_12106340 NONE = m_66928683("none");
    C_12106340 ARMORER = m_66928683("armorer");
    C_12106340 BUTCHER = m_66928683("butcher");
    C_12106340 CARTOGRAPHER = m_66928683("cartographer");
    C_12106340 CLERIC = m_66928683("cleric");
    C_12106340 FARMER = m_66928683("farmer");
    C_12106340 FISHERMAN = m_66928683("fisherman");
    C_12106340 FLETCHER = m_66928683("fletcher");
    C_12106340 LEATHERWORKER = m_66928683("leatherworker");
    C_12106340 LIBRARIAN = m_66928683("librarian");
    C_12106340 MASON = m_66928683("mason");
    C_12106340 NITWIT = m_66928683("nitwit");
    C_12106340 SHEPHERD = m_66928683("shepherd");
    C_12106340 TOOLSMITH = m_66928683("toolsmith");
    C_12106340 WEAPONSMITH = m_66928683("weaponsmith");

    static C_12106340 m_66928683(final String string) {
        return Registry.register(Registry.f_54084131, new Identifier(string), new C_12106340() {
            @Override
            public String toString() {
                return string;
            }
        });
    }
}

