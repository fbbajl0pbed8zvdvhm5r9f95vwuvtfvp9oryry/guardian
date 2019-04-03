package net.minecraft.block;

import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.DyeColor;
import net.minecraft.unmapped.C_5322126;
import net.minecraft.unmapped.C_8536877;

public class StainedGlassBlock extends C_8536877 implements C_5322126 {
    private final DyeColor color;

    public StainedGlassBlock(DyeColor dyeColor, Block.Properties properties) {
        super(properties);
        this.color = dyeColor;
    }

    @Override
    public DyeColor m_6402304() {
        return this.color;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }
}

