package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import net.minecraft.block.state.BlockState;

public class C_3214853 extends C_9760061 {
    public static final C_3214853 f_0104300 = new C_3214853();

    private C_3214853() {
    }

    @Override
    public boolean m_6214299(BlockState blockState, Random random) {
        return true;
    }

    @Override
    protected C_5703211 m_2147460() {
        return C_5703211.ALWAYS_TRUE_TEST;
    }

    @Override
    protected <T> Dynamic<T> m_7320141(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.emptyMap());
    }
}

