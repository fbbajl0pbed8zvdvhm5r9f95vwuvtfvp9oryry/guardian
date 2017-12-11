package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class StainedGlassBlock extends TransparentBlock {
    private final DyeColor color;

    public StainedGlassBlock(DyeColor dyeColor) {
        super(Material.GLASS, dyeColor.getMapColor());
        this.color = dyeColor;
    }

    @Override
    public boolean propagatesSkyLight(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return true;
    }

    public DyeColor getColor() {
        return this.color;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return 0;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState2.getBlock() != blockState.getBlock()) {
            if (!world.isClient) {
                BeaconBlock.updateBeam(world, blockPos);
            }
        }
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            if (!world.isClient) {
                BeaconBlock.updateBeam(world, blockPos);
            }
        }
    }
}

