package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import net.minecraft.block.state.BlockState;

public class C_26953397 extends C_39791074 {
    private final BlockState f_15405636;

    public C_26953397(BlockState blockState) {
        this.f_15405636 = blockState;
    }

    public <T> C_26953397(Dynamic<T> dynamic) {
        this(BlockState.m_49083147(dynamic.get("blockstate").orElse(dynamic.emptyMap())));
    }

    @Override
    public boolean m_40270976(BlockState blockState, Random random) {
        return blockState == this.f_15405636;
    }

    @Override
    protected C_69358602 m_54572700() {
        return C_69358602.f_21647568;
    }

    @Override
    protected <T> Dynamic<T> m_38138481(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("blockstate"), BlockState.m_12177257(dynamicOps, this.f_15405636).getValue()))
        );
    }
}

