package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.registry.Registry;

public abstract class C_9760061 {
    public abstract boolean m_6214299(BlockState blockState, Random random);

    public <T> Dynamic<T> m_2521869(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.mergeInto(
                this.m_7320141(dynamicOps).getValue(),
                dynamicOps.createString("predicate_type"),
                dynamicOps.createString(Registry.f_9533145.getKey(this.m_2147460()).toString())
            )
        );
    }

    protected abstract C_5703211 m_2147460();

    protected abstract <T> Dynamic<T> m_7320141(DynamicOps<T> dynamicOps);
}

