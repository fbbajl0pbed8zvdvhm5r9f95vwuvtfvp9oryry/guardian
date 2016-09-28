package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class WallSignBlock extends SignBlock {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    protected static final Box EAST_SHAPE = new Box(0.0, 0.28125, 0.0, 0.125, 0.78125, 1.0);
    protected static final Box WEST_SHAPE = new Box(0.875, 0.28125, 0.0, 1.0, 0.78125, 1.0);
    protected static final Box SOUTH_SHAPE = new Box(0.0, 0.28125, 0.0, 1.0, 0.78125, 0.125);
    protected static final Box NORTH_SHAPE = new Box(0.0, 0.28125, 0.875, 1.0, 0.78125, 1.0);

    public WallSignBlock() {
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        switch ((Direction)blockState.get(FACING)) {
            case NORTH:
            default:
                return NORTH_SHAPE;
            case SOUTH:
                return SOUTH_SHAPE;
            case WEST:
                return WEST_SHAPE;
            case EAST:
                return EAST_SHAPE;
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        Direction direction = blockState.get(FACING);
        if (!world.getBlockState(blockPos.offset(direction.getOpposite())).getMaterial().isSolid()) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
        }

        super.neighborChanged(blockState, world, blockPos, block, blockPos2);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        Direction direction = Direction.byId(i);
        if (direction.getAxis() == Direction.Axis.Y) {
            direction = Direction.NORTH;
        }

        return this.defaultState().set(FACING, direction);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(FACING).getId();
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }
}

