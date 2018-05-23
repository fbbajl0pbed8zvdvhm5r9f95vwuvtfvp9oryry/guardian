package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class KelpPlantBlock extends Block implements LiquidBlockContainer {
    protected KelpPlantBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return Fluids.WATER.asSource(false);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (!blockState.canSurvive(worldAccess, blockPos)) {
            return Blocks.AIR.defaultState();
        }

        Block block = worldAccess.getBlockState(blockPos.up()).getBlock();
        if (block != Blocks.KELP && block != Blocks.KELP_PLANT) {
            worldAccess.getBlockTicks().scheduleTick(blockPos, this, 1);
        }

        worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickRate(worldAccess));
        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        BlockState blockState2 = worldView.getBlockState(blockPos2);
        Block block = blockState2.getBlock();
        return (block == this || Block.isFaceFull(blockState2.getCollisionShape(worldView, blockPos2), Direction.UP)) && block != Blocks.MAGMA;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        Block block = world.getBlockState(blockPos.up()).getBlock();
        if (block != Blocks.KELP && block != Blocks.KELP_PLANT) {
            world.setBlockState(blockPos, KelpBlock.m_71271314(world.random), 2);
        }
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Blocks.KELP;
    }

    @Override
    public ItemStack getPickItem(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Blocks.KELP);
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return super.getBaseDropCount(blockState, random);
    }

    @Override
    public boolean canPlaceLiquid(BlockView blockView, BlockPos blockPos, BlockState blockState, Fluid fluid) {
        return false;
    }

    @Override
    public boolean placeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        return false;
    }
}

