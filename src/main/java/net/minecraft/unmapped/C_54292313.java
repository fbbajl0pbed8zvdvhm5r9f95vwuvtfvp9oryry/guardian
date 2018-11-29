package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import net.minecraft.block.state.BlockState;

public class C_54292313 extends C_39791074 {
    public static final C_54292313 f_35333305 = new C_54292313();

    private C_54292313() {
    }

    @Override
    public boolean m_40270976(BlockState blockState, Random random) {
        return true;
    }

    @Override
    protected C_69358602 m_54572700() {
        return C_69358602.f_85034592;
    }

    @Override
    protected <T> Dynamic<T> m_38138481(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.emptyMap());
    }
}

