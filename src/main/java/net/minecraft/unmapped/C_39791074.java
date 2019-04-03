package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.registry.Registry;

public abstract class C_39791074 {
    public abstract boolean m_40270976(BlockState blockState, Random random);

    public <T> Dynamic<T> m_50710670(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.mergeInto(
                this.m_38138481(dynamicOps).getValue(),
                dynamicOps.createString("predicate_type"),
                dynamicOps.createString(Registry.RULE_TEST.getKey(this.m_54572700()).toString())
            )
        );
    }

    protected abstract C_69358602 m_54572700();

    protected abstract <T> Dynamic<T> m_38138481(DynamicOps<T> dynamicOps);
}

