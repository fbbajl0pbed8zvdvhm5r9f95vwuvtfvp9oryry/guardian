package net.minecraft.unmapped;

public interface C_0999955 {
    C_0999955 f_1820506 = m_1800861("zombie_villager_cured");
    C_0999955 f_6125308 = m_1800861("golem_killed");
    C_0999955 f_9335866 = m_1800861("villager_hurt");
    C_0999955 f_6707180 = m_1800861("villager_killed");
    C_0999955 f_1656473 = m_1800861("trade");

    static C_0999955 m_1800861(final String string) {
        return new C_0999955() {
            @Override
            public String toString() {
                return string;
            }
        };
    }
}

