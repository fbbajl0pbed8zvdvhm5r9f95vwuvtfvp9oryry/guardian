package net.minecraft.unmapped;

import net.minecraft.util.registry.Registry;

public interface C_5703211 extends C_6023402<C_9760061> {
    C_5703211 ALWAYS_TRUE_TEST = register("always_true", dynamic -> C_3214853.f_0104300);
    C_5703211 BLOCK_TEST = register("block_match", C_4644379::new);
    C_5703211 BLOCKSTATE_TEST = register("blockstate_match", C_1316535::new);
    C_5703211 TAG_TEST = register("tag_match", C_0093569::new);
    C_5703211 RANDOM_BLOCK_TEST = register("random_block_match", C_4232870::new);
    C_5703211 RANDOM_BLOCKSTATE_TEST = register("random_blockstate_match", C_1530617::new);

    static C_5703211 register(String string, C_5703211 c_5703211) {
        return Registry.register(Registry.f_9533145, string, c_5703211);
    }
}

