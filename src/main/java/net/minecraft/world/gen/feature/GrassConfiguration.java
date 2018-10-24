package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class GrassConfiguration implements Configuration {
    public final BlockState state;

    public GrassConfiguration(BlockState blockState) {
        this.state = blockState;
    }

    public static <T> GrassConfiguration m_62020699(Dynamic<T> dynamic) {
        BlockState blockState = dynamic.get("state").map(BlockState::m_49083147).orElse(Blocks.AIR.defaultState());
        return new GrassConfiguration(blockState);
    }
}

