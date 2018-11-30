package net.minecraft.unmapped;

import net.minecraft.util.registry.Registry;

public interface C_5703211 extends C_6023402<C_9760061> {
    C_5703211 f_1581076 = m_6296815("always_true", dynamic -> C_3214853.f_0104300);
    C_5703211 f_7198217 = m_6296815("block_match", C_4644379::new);
    C_5703211 f_2089693 = m_6296815("blockstate_match", C_1316535::new);
    C_5703211 f_7529788 = m_6296815("tag_match", C_0093569::new);
    C_5703211 f_6548503 = m_6296815("random_block_match", C_4232870::new);
    C_5703211 f_1508252 = m_6296815("random_blockstate_match", C_1530617::new);

    static C_5703211 m_6296815(String string, C_5703211 c_5703211) {
        return Registry.register(Registry.f_9533145, string, c_5703211);
    }
}

