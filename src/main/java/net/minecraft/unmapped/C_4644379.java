package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_4644379 extends C_9760061 {
    private final Block f_5469044;

    public C_4644379(Block block) {
        this.f_5469044 = block;
    }

    public <T> C_4644379(Dynamic<T> dynamic) {
        this(Registry.BLOCK.getOrDefault(new Identifier(dynamic.get("block").asString(""))));
    }

    @Override
    public boolean m_6214299(BlockState blockState, Random random) {
        return blockState.getBlock() == this.f_5469044;
    }

    @Override
    protected C_5703211 m_2147460() {
        return C_5703211.f_7198217;
    }

    @Override
    protected <T> Dynamic<T> m_7320141(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("block"), dynamicOps.createString(Registry.BLOCK.getKey(this.f_5469044).toString())))
        );
    }
}

