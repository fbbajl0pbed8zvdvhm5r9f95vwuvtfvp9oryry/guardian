package net.minecraft.world.gen.feature;

import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class IcebergConfiguration implements Configuration {
    public final BlockState ice;

    public IcebergConfiguration(BlockState blockState) {
        this.ice = blockState;
    }
}

