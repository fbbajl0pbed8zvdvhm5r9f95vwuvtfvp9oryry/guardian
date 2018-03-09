package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;

public class CoralBlock extends Block {
    private final Block deadBlock;

    public CoralBlock(Block block, Block.Properties properties) {
        super(properties);
        this.deadBlock = block;
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.canSurvive(blockPlaceContext.getWorld(), blockPlaceContext.getPos()) ? this.defaultState() : this.deadBlock.defaultState();
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return blockState2.getFluidState().getFluid() != Fluids.EMPTY && !this.canSurvive(worldAccess, blockPos)
            ? this.deadBlock.defaultState()
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    private boolean canSurvive(WorldAccess worldAccess, BlockPos blockPos) {
        for (Direction direction : Direction.values()) {
            BlockState blockState = worldAccess.getBlockState(blockPos.offset(direction));
            if (blockState.getFluidState().getFluid() == Fluids.EMPTY) {
                return true;
            }
        }

        return false;
    }
}

