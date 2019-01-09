package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_50275489 extends C_39791074 {
    private final Block f_77980563;
    private final float f_20011866;

    public C_50275489(Block block, float f) {
        this.f_77980563 = block;
        this.f_20011866 = f;
    }

    public <T> C_50275489(Dynamic<T> dynamic) {
        this(Registry.BLOCK.getOrDefault(new Identifier(dynamic.get("block").asString(""))), dynamic.get("probability").asFloat(1.0F));
    }

    @Override
    public boolean m_40270976(BlockState blockState, Random random) {
        return blockState.getBlock() == this.f_77980563 && random.nextFloat() < this.f_20011866;
    }

    @Override
    protected C_69358602 m_54572700() {
        return C_69358602.f_99544586;
    }

    @Override
    protected <T> Dynamic<T> m_38138481(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("block"),
                    dynamicOps.createString(Registry.BLOCK.getKey(this.f_77980563).toString()),
                    dynamicOps.createString("probability"),
                    dynamicOps.createFloat(this.f_20011866)
                )
            )
        );
    }
}

