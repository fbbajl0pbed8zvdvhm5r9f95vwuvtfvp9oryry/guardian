package net.minecraft.world.gen.feature;

import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class DoublePlantConfiguration implements Configuration {
    public final BlockState plant;

    public DoublePlantConfiguration(BlockState blockState) {
        this.plant = blockState;
    }
}

