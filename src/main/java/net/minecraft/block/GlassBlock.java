package net.minecraft.block;

import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.unmapped.C_74339678;

public class GlassBlock extends C_74339678 {
    public GlassBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }
}

