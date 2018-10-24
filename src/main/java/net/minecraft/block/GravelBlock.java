package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;

public class GravelBlock extends FallingBlock {
    public GravelBlock(Block.Properties properties) {
        super(properties);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getParticleColor(BlockState blockState) {
        return -8356741;
    }
}

