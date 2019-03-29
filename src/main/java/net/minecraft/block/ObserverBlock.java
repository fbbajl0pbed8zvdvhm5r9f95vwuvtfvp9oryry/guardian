package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class ObserverBlock extends FacingBlock {
    public static final BooleanProperty POWERED = net.minecraft.state.property.Properties.POWERED;

    public ObserverBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.SOUTH).set(POWERED, false));
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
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
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.get(POWERED)) {
            world.setBlockState(blockPos, blockState.set(POWERED, false), 2);
        } else {
            world.setBlockState(blockPos, blockState.set(POWERED, true), 2);
            world.getBlockTicks().scheduleTick(blockPos, this, 2);
        }

        this.updateNeighbors(world, blockPos, blockState);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (blockState.get(FACING) == direction && !blockState.get(POWERED)) {
            this.update(worldAccess, blockPos);
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    private void update(WorldAccess worldAccess, BlockPos blockPos) {
        if (!worldAccess.isClient() && !worldAccess.getBlockTicks().hasScheduledTick(blockPos, this)) {
            worldAccess.getBlockTicks().scheduleTick(blockPos, this, 2);
        }
    }

    protected void updateNeighbors(World world, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.get(FACING);
        BlockPos blockPos2 = blockPos.offset(direction.getOpposite());
        world.neighborChanged(blockPos2, this, blockPos);
        world.updateNeighborsExcept(blockPos2, this, direction);
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getDirectSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        return blockState.getSignal(blockView, blockPos, direction);
    }

    @Override
    public int getSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        return blockState.get(POWERED) && blockState.get(FACING) == direction ? 15 : 0;
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            if (!world.isClient() && blockState.get(POWERED) && !world.getBlockTicks().hasScheduledTick(blockPos, this)) {
                BlockState blockState3 = blockState.set(POWERED, false);
                world.setBlockState(blockPos, blockState3, 18);
                this.updateNeighbors(world, blockPos, blockState3);
            }
        }
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            if (!world.isClient && blockState.get(POWERED) && world.getBlockTicks().hasScheduledTick(blockPos, this)) {
                this.updateNeighbors(world, blockPos, blockState.set(POWERED, false));
            }
        }
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(FACING, blockPlaceContext.getNearestLookingDirection().getOpposite().getOpposite());
    }
}

