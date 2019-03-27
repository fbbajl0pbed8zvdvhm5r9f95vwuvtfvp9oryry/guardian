package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.AttachFace;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class FaceAttachedHorizontalFacingBlock extends HorizontalFacingBlock {
    public static final EnumProperty<AttachFace> FACE = net.minecraft.state.property.Properties.FACE;

    protected FaceAttachedHorizontalFacingBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return m_36574914(worldView, blockPos, getFacing(blockState).getOpposite());
    }

    public static boolean m_36574914(WorldView worldView, BlockPos blockPos, Direction direction) {
        BlockPos blockPos2 = blockPos.offset(direction);
        return Block.m_32626984(worldView.getBlockState(blockPos2), worldView, blockPos2, direction.getOpposite());
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        for (Direction direction : blockPlaceContext.getNearestLookingDirections()) {
            BlockState blockState;
            if (direction.getAxis() == Direction.Axis.Y) {
                blockState = this.defaultState()
                    .set(FACE, direction == Direction.UP ? AttachFace.CEILING : AttachFace.FLOOR)
                    .set(FACING, blockPlaceContext.getFacing());
            } else {
                blockState = this.defaultState().set(FACE, AttachFace.WALL).set(FACING, direction.getOpposite());
            }

            if (blockState.canSurvive(blockPlaceContext.getWorld(), blockPlaceContext.getPos())) {
                return blockState;
            }
        }

        return null;
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return getFacing(blockState).getOpposite() == direction && !blockState.canSurvive(worldAccess, blockPos)
            ? Blocks.AIR.defaultState()
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    protected static Direction getFacing(BlockState blockState) {
        switch ((AttachFace)blockState.get(FACE)) {
            case CEILING:
                return Direction.DOWN;
            case FLOOR:
                return Direction.UP;
            default:
                return blockState.get(FACING);
        }
    }
}

