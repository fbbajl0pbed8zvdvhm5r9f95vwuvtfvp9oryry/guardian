package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class LakeConfiguration implements Configuration {
    public final BlockState liquid;

    public LakeConfiguration(BlockState blockState) {
        this.liquid = blockState;
    }

    @Override
    public <T> Dynamic<T> m_0420110(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("state"), BlockState.m_0532093(dynamicOps, this.liquid).getValue()))
        );
    }

    public static <T> LakeConfiguration m_7537452(Dynamic<T> dynamic) {
        BlockState blockState = dynamic.get("state").map(BlockState::m_3594061).orElse(Blocks.AIR.defaultState());
        return new LakeConfiguration(blockState);
    }
}

