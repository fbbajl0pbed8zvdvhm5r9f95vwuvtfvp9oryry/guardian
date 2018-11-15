package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class LanternBlock extends Block {
    public static final BooleanProperty HANGING = net.minecraft.state.property.Properties.HANGING;
    protected static final VoxelShape NORMAL_SHAPE = VoxelShapes.or(Block.block(5.0, 0.0, 5.0, 11.0, 7.0, 11.0), Block.block(6.0, 7.0, 6.0, 10.0, 9.0, 10.0));
    protected static final VoxelShape HANGING_SHAPE = VoxelShapes.or(Block.block(5.0, 1.0, 5.0, 11.0, 8.0, 11.0), Block.block(6.0, 8.0, 6.0, 10.0, 10.0, 10.0));

    public LanternBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(HANGING, false));
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        for (Direction direction : blockPlaceContext.getNearestLookingDirections()) {
            if (direction.getAxis() == Direction.Axis.Y) {
                BlockState blockState = this.defaultState().set(HANGING, direction == Direction.UP);
                if (blockState.canSurvive(blockPlaceContext.getWorld(), blockPlaceContext.getPos())) {
                    return blockState;
                }
            }
        }

        return null;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.get(HANGING) ? HANGING_SHAPE : NORMAL_SHAPE;
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HANGING);
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Direction direction = m_3025401(blockState).getOpposite();
        BlockPos blockPos2 = blockPos.offset(direction);
        BlockState blockState2 = worldView.getBlockState(blockPos2);
        Block block = blockState2.getBlock();
        if (isExceptionForPlacement(block)) {
            return false;
        }

        boolean bl = blockState2.getFaceShape(worldView, blockPos2, direction.getOpposite()) == FaceShape.SOLID
            || block.is(BlockTags.f_1995398)
            || block.is(BlockTags.f_7578940);
        return direction == Direction.UP ? block == Blocks.HOPPER || bl : !isExceptionForAttachment(block) && bl;
    }

    protected static Direction m_3025401(BlockState blockState) {
        return blockState.get(HANGING) ? Direction.DOWN : Direction.UP;
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return m_3025401(blockState).getOpposite() == direction && !blockState.canSurvive(worldAccess, blockPos)
            ? Blocks.AIR.defaultState()
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }
}

