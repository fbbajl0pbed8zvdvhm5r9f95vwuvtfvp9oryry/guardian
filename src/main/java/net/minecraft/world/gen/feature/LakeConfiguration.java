package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class LakeConfiguration implements Configuration {
    public final BlockState liquid;

    public LakeConfiguration(BlockState blockState) {
        this.liquid = blockState;
    }

    public static <T> LakeConfiguration m_25004300(Dynamic<T> dynamic) {
        BlockState blockState = dynamic.get("state").map(BlockState::m_49083147).orElse(Blocks.AIR.defaultState());
        return new LakeConfiguration(blockState);
    }
}

