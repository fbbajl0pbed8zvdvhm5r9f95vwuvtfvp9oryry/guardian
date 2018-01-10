package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;

public class SandBlock extends FallingBlock {
    private final int particleColor;

    public SandBlock(int i, Block.Properties properties) {
        super(properties);
        this.particleColor = i;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getParticleColor(BlockState blockState) {
        return this.particleColor;
    }
}

