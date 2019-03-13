package net.minecraft.unmapped;

public interface C_29700699 {
    C_29700699 ZOMBIE_VILLAGER_CURED = m_24417540("zombie_villager_cured");
    C_29700699 GOLEM_KILLED = m_24417540("golem_killed");
    C_29700699 VILLAGER_HURT = m_24417540("villager_hurt");
    C_29700699 VILLAGER_KILLED = m_24417540("villager_killed");
    C_29700699 TRADE = m_24417540("trade");

    static C_29700699 m_24417540(final String string) {
        return new C_29700699() {
            @Override
            public String toString() {
                return string;
            }
        };
    }
}

