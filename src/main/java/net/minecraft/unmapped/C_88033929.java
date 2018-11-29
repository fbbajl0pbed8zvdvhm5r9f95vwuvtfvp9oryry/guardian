package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import net.minecraft.block.state.BlockState;

public class C_88033929 extends C_39791074 {
    private final BlockState f_32877688;
    private final float f_14067421;

    public C_88033929(BlockState blockState, float f) {
        this.f_32877688 = blockState;
        this.f_14067421 = f;
    }

    public <T> C_88033929(Dynamic<T> dynamic) {
        this(BlockState.m_49083147(dynamic.get("blockstate").orElse(dynamic.emptyMap())), dynamic.getFloat("probability", 1.0F));
    }

    @Override
    public boolean m_40270976(BlockState blockState, Random random) {
        return blockState == this.f_32877688 && random.nextFloat() < this.f_14067421;
    }

    @Override
    protected C_69358602 m_54572700() {
        return C_69358602.f_26662826;
    }

    @Override
    protected <T> Dynamic<T> m_38138481(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("blockstate"),
                    BlockState.m_12177257(dynamicOps, this.f_32877688).getValue(),
                    dynamicOps.createString("probability"),
                    dynamicOps.createFloat(this.f_14067421)
                )
            )
        );
    }
}

