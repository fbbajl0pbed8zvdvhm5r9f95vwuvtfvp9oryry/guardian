package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TallSeaGrassBlock extends DoublePlantBlock {
    public TallSeaGrassBlock(Block block, Block.Properties properties) {
        super(block, properties);
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.isSolid() && blockState.getBlock() != Blocks.MAGMA;
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.AIR;
    }

    @Override
    public ItemStack getPickItem(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Blocks.SEA_GRASS);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        if (blockState.get(HALF) != BushBlock.Half.UPPER) {
            BlockPos blockPos2 = blockPos.down();
            return this.canBePlacedOn(worldView.getBlockState(blockPos2), worldView, blockPos2);
        } else {
            BlockState blockState2 = worldView.getBlockState(blockPos.down());
            return blockState2.getBlock() == this && blockState2.get(HALF) == BushBlock.Half.LOWER;
        }
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return Fluids.EMPTY.createState(8, false, true);
    }
}

