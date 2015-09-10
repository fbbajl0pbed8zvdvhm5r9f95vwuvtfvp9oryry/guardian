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

    public WallSignBlock() {
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        Direction direction = worldView.getBlockState(blockPos).get(FACING);
        float f = 0.28125F;
        float g = 0.78125F;
        float h = 0.0F;
        float i = 1.0F;
        float j = 0.125F;
        this.setShape(new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
        switch (direction) {
            case NORTH:
                this.setShape(new Box(h, f, 1.0F - j, i, g, 1.0));
                break;
            case SOUTH:
                this.setShape(new Box(h, f, 0.0, i, g, j));
                break;
            case WEST:
                this.setShape(new Box(1.0F - j, f, h, 1.0, g, i));
                break;
            case EAST:
                this.setShape(new Box(0.0, f, h, j, g, i));
        }
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        Direction direction = blockState.get(FACING);
        if (!world.getBlockState(blockPos.offset(direction.getOpposite())).getMaterial().isSolid()) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
        }

        super.neighborChanged(world, blockPos, blockState, block);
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

