package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_85519546 extends C_39791074 {
    private final Block f_89513337;

    public C_85519546(Block block) {
        this.f_89513337 = block;
    }

    public <T> C_85519546(Dynamic<T> dynamic) {
        this(Registry.BLOCK.getOrDefault(new Identifier(dynamic.get("block").asString(""))));
    }

    @Override
    public boolean m_40270976(BlockState blockState, Random random) {
        return blockState.getBlock() == this.f_89513337;
    }

    @Override
    protected C_69358602 m_54572700() {
        return C_69358602.f_57155138;
    }

    @Override
    protected <T> Dynamic<T> m_38138481(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("block"), dynamicOps.createString(Registry.BLOCK.getKey(this.f_89513337).toString())))
        );
    }
}

