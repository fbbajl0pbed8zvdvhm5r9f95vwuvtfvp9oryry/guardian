package net.minecraft.block;

import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.DyeColor;
import net.minecraft.unmapped.C_45290866;
import net.minecraft.unmapped.C_74339678;

public class StainedGlassBlock extends C_74339678 implements C_45290866 {
    private final DyeColor color;

    public StainedGlassBlock(DyeColor dyeColor, Block.Properties properties) {
        super(properties);
        this.color = dyeColor;
    }

    @Override
    public DyeColor m_94751362() {
        return this.color;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }
}

