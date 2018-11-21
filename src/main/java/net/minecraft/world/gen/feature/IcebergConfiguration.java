package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class IcebergConfiguration implements Configuration {
    public final BlockState ice;

    public IcebergConfiguration(BlockState blockState) {
        this.ice = blockState;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("state"), BlockState.m_12177257(dynamicOps, this.ice).getValue()))
        );
    }

    public static <T> IcebergConfiguration m_32390919(Dynamic<T> dynamic) {
        BlockState blockState = dynamic.get("state").map(BlockState::m_49083147).orElse(Blocks.AIR.defaultState());
        return new IcebergConfiguration(blockState);
    }
}

