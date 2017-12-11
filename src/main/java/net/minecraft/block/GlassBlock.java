package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class GlassBlock extends TransparentBlock {
    public GlassBlock(Material material, boolean bl) {
        super(material);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public boolean propagatesSkyLight(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return true;
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return 0;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }
}

