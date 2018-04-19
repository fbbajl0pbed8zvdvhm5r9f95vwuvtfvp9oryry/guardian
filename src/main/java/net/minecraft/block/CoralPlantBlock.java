package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

public class CoralPlantBlock extends Block {
    protected CoralPlantBlock(Block.Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockPos blockPos = blockPlaceContext.getPos();
        BlockView blockView = blockPlaceContext.getWorld();
        BlockState blockState = blockView.getBlockState(blockPos);
        FluidState fluidState = blockState.getFluidState();
        return fluidState.getFluid() == Fluids.EMPTY && fluidState.isFalling() && blockView.getBlockState(blockPos.down()).isSolid()
            ? super.getPlacementState(blockPlaceContext)
            : null;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return Fluids.EMPTY.createState(8, false, true);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        BlockState blockState3 = super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
        if (!blockState3.isAir()) {
            worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.EMPTY, Fluids.EMPTY.getTickRate(worldAccess));
        }

        return blockState3;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

