package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;

public class SandBlock extends FallingBlock {
    private final int particleColor;

    public SandBlock(Material material, MapColor mapColor, int i) {
        super(material, mapColor);
        this.particleColor = i;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getParticleColor(BlockState blockState) {
        return this.particleColor;
    }
}

