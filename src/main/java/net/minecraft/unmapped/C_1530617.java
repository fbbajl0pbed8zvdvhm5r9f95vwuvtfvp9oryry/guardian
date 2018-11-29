package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import net.minecraft.block.state.BlockState;

public class C_1530617 extends C_9760061 {
    private final BlockState f_9613741;
    private final float f_7080495;

    public C_1530617(BlockState blockState, float f) {
        this.f_9613741 = blockState;
        this.f_7080495 = f;
    }

    public <T> C_1530617(Dynamic<T> dynamic) {
        this(BlockState.m_3594061(dynamic.get("blockstate").orElse(dynamic.emptyMap())), dynamic.getFloat("probability", 1.0F));
    }

    @Override
    public boolean m_6214299(BlockState blockState, Random random) {
        return blockState == this.f_9613741 && random.nextFloat() < this.f_7080495;
    }

    @Override
    protected C_5703211 m_2147460() {
        return C_5703211.RANDOM_BLOCKSTATE_TEST;
    }

    @Override
    protected <T> Dynamic<T> m_7320141(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("blockstate"),
                    BlockState.m_0532093(dynamicOps, this.f_9613741).getValue(),
                    dynamicOps.createString("probability"),
                    dynamicOps.createFloat(this.f_7080495)
                )
            )
        );
    }
}

