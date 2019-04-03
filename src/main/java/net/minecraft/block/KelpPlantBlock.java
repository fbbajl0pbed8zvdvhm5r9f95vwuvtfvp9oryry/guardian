package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class KelpPlantBlock extends Block implements LiquidBlockContainer {
    private final KelpBlock top;

    protected KelpPlantBlock(KelpBlock kelpBlock, Block.Properties properties) {
        super(properties);
        this.top = kelpBlock;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return Fluids.WATER.asSource(false);
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!blockState.canSurvive(world, blockPos)) {
            world.breakBlock(blockPos, true);
        }

        super.tick(blockState, world, blockPos, random);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (direction == Direction.DOWN && !blockState.canSurvive(worldAccess, blockPos)) {
            worldAccess.getBlockTicks().scheduleTick(blockPos, this, 1);
        }

        if (direction == Direction.UP) {
            Block block = blockState2.getBlock();
            if (block != this && block != this.top) {
                return this.top.getPlacementState(worldAccess);
            }
        }

        worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickRate(worldAccess));
        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        BlockState blockState2 = worldView.getBlockState(blockPos2);
        Block block = blockState2.getBlock();
        return block != Blocks.MAGMA && (block == this || Block.m_32626984(blockState2, worldView, blockPos2, Direction.UP));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getPickItem(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Blocks.KELP);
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

