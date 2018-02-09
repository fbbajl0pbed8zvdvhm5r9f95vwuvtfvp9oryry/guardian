package net.minecraft.world.gen.feature;

import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class GrassConfiguration implements Configuration {
    public final BlockState state;

    public GrassConfiguration(BlockState blockState) {
        this.state = blockState;
    }
}

