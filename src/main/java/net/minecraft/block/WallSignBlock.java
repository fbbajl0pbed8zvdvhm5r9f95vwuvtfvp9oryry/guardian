package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.util.math.BlockPos;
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
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        switch (direction) {
            case NORTH:
                this.setShape(h, f, 1.0F - j, i, g, 1.0F);
                break;
            case SOUTH:
                this.setShape(h, f, 0.0F, i, g, j);
                break;
            case WEST:
                this.setShape(1.0F - j, f, h, 1.0F, g, i);
                break;
            case EAST:
                this.setShape(0.0F, f, h, j, g, i);
        }
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        Direction direction = blockState.get(FACING);
        if (!world.getBlockState(blockPos.offset(direction.getOpposite())).getBlock().getMaterial().isSolid()) {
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
    public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
        return blockState.getBlock() != this ? blockState : blockState.set(FACING, rotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, Block.Mirror mirror) {
        return blockState.getBlock() != this ? blockState : this.rotate(blockState, mirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }
}

