package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class BlockVeinConfiguration implements Configuration {
    public final BlockState block;
    public final int size;

    public BlockVeinConfiguration(BlockState blockState, int i) {
        this.block = blockState;
        this.size = i;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("state"),
                    BlockState.m_12177257(dynamicOps, this.block).getValue(),
                    dynamicOps.createString("start_radius"),
                    dynamicOps.createInt(this.size)
                )
            )
        );
    }

    public static <T> BlockVeinConfiguration m_18974468(Dynamic<T> dynamic) {
        BlockState blockState = dynamic.get("state").map(BlockState::m_49083147).orElse(Blocks.AIR.defaultState());
        int i = dynamic.get("start_radius").asInt(0);
        return new BlockVeinConfiguration(blockState, i);
    }
}

