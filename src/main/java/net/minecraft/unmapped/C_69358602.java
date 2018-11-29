package net.minecraft.unmapped;

import net.minecraft.util.registry.Registry;

public interface C_69358602 extends C_70705804<C_39791074> {
    C_69358602 f_85034592 = m_89216158("always_true", dynamic -> C_54292313.f_35333305);
    C_69358602 f_57155138 = m_89216158("block_match", C_85519546::new);
    C_69358602 f_21647568 = m_89216158("blockstate_match", C_26953397::new);
    C_69358602 f_28333691 = m_89216158("tag_match", C_07773231::new);
    C_69358602 f_99544586 = m_89216158("random_block_match", C_50275489::new);
    C_69358602 f_26662826 = m_89216158("random_blockstate_match", C_88033929::new);

    static C_69358602 m_89216158(String string, C_69358602 c_69358602) {
        return Registry.register(Registry.RULE_TEST, string, c_69358602);
    }
}

