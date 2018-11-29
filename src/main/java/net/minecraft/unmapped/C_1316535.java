package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import net.minecraft.block.state.BlockState;

public class C_1316535 extends C_9760061 {
    private final BlockState f_5069328;

    public C_1316535(BlockState blockState) {
        this.f_5069328 = blockState;
    }

    public <T> C_1316535(Dynamic<T> dynamic) {
        this(BlockState.m_3594061(dynamic.get("blockstate").orElse(dynamic.emptyMap())));
    }

    @Override
    public boolean m_6214299(BlockState blockState, Random random) {
        return blockState == this.f_5069328;
    }

    @Override
    protected C_5703211 m_2147460() {
        return C_5703211.BLOCKSTATE_TEST;
    }

    @Override
    protected <T> Dynamic<T> m_7320141(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("blockstate"), BlockState.m_0532093(dynamicOps, this.f_5069328).getValue()))
        );
    }
}

