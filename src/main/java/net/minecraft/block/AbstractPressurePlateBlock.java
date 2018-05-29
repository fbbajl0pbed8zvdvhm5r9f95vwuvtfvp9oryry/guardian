package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public abstract class AbstractPressurePlateBlock extends Block {
    protected static final VoxelShape PRESSED_SHAPE = VoxelShapes.block(0.0625, 0.0, 0.0625, 0.9375, 0.03125, 0.9375);
    protected static final VoxelShape UNPRESSED_SHAPE = VoxelShapes.block(0.0625, 0.0, 0.0625, 0.9375, 0.0625, 0.9375);
    protected static final Box COLLISION_SHAPE = new Box(0.125, 0.0, 0.125, 0.875, 0.25, 0.875);

    protected AbstractPressurePlateBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return this.getOutputSignal(blockState) > 0 ? PRESSED_SHAPE : UNPRESSED_SHAPE;
    }

    @Override
    public int getTickRate(WorldView worldView) {
        return 20;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return true;
    }

    @Override
    public boolean canRespawnIn() {
        return true;
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return direction == Direction.DOWN && !blockState.canSurvive(worldAccess, blockPos)
            ? Blocks.AIR.defaultState()
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockState blockState2 = worldView.getBlockState(blockPos.down());
        return blockState2.isFullBlock() || blockState2.getBlock() instanceof FenceBlock;
    }

    @Override
    public void randomTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!world.isClient) {
            int i = this.getOutputSignal(blockState);
            if (i > 0) {
                this.updateOutputState(world, blockPos, blockState, i);
            }
        }
    }

    @Override
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        if (!world.isClient) {
            int i = this.getOutputSignal(blockState);
            if (i == 0) {
                this.updateOutputState(world, blockPos, blockState, i);
            }
        }
    }

    protected void updateOutputState(World world, BlockPos blockPos, BlockState blockState, int i) {
        int j = this.calculateOutputSignal(world, blockPos);
        boolean bl = i > 0;
        boolean bl2 = j > 0;
        if (i != j) {
            blockState = this.setOutputSignal(blockState, j);
            world.setBlockState(blockPos, blockState, 2);
            this.updateNeighbors(world, blockPos);
            world.notifyRegionChanged(blockPos, blockPos);
        }

        if (!bl2 && bl) {
            this.playUnpressSound(world, blockPos);
        } else if (bl2 && !bl) {
            this.playPressSound(world, blockPos);
        }

        if (bl2) {
            world.getBlockTicks().scheduleTick(new BlockPos(blockPos), this, this.getTickRate(world));
        }
    }

    protected abstract void playPressSound(WorldAccess worldAccess, BlockPos blockPos);

    protected abstract void playUnpressSound(WorldAccess worldAccess, BlockPos blockPos);

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            if (this.getOutputSignal(blockState) > 0) {
                this.updateNeighbors(world, blockPos);
            }

            super.onRemoved(blockState, world, blockPos, blockState2);
        }
    }

    protected void updateNeighbors(World world, BlockPos blockPos) {
        world.updateNeighbors(blockPos, this);
        world.updateNeighbors(blockPos.down(), this);
    }

    @Override
    public int getSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        return this.getOutputSignal(blockState);
    }

    @Override
    public int getDirectSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        return direction == Direction.UP ? this.getOutputSignal(blockState) : 0;
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return PistonMoveBehavior.DESTROY;
    }

    protected abstract int calculateOutputSignal(World world, BlockPos blockPos);

    protected abstract int getOutputSignal(BlockState blockState);

    protected abstract BlockState setOutputSignal(BlockState blockState, int i);

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

