package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_4232870 extends C_9760061 {
    private final Block f_9741066;
    private final float f_1596377;

    public C_4232870(Block block, float f) {
        this.f_9741066 = block;
        this.f_1596377 = f;
    }

    public <T> C_4232870(Dynamic<T> dynamic) {
        this(Registry.BLOCK.getOrDefault(new Identifier(dynamic.get("block").asString(""))), dynamic.get("probability").asFloat(1.0F));
    }

    @Override
    public boolean m_6214299(BlockState blockState, Random random) {
        return blockState.getBlock() == this.f_9741066 && random.nextFloat() < this.f_1596377;
    }

    @Override
    protected C_5703211 m_2147460() {
        return C_5703211.f_6548503;
    }

    @Override
    protected <T> Dynamic<T> m_7320141(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("block"),
                    dynamicOps.createString(Registry.BLOCK.getKey(this.f_9741066).toString()),
                    dynamicOps.createString("probability"),
                    dynamicOps.createFloat(this.f_1596377)
                )
            )
        );
    }
}

