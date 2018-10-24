package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.TickPriority;

public abstract class DiodeBlock extends HorizontalFacingBlock {
    protected static final VoxelShape SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);
    public static final BooleanProperty POWERED = net.minecraft.state.property.Properties.POWERED;

    protected DiodeBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return worldView.getBlockState(blockPos.down()).isFullBlock();
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!this.isLocked(world, blockPos, blockState)) {
            boolean bl = blockState.get(POWERED);
            boolean bl2 = this.shouldBePowered(world, blockPos, blockState);
            if (bl && !bl2) {
                world.setBlockState(blockPos, blockState.set(POWERED, false), 2);
            } else if (!bl) {
                world.setBlockState(blockPos, blockState.set(POWERED, true), 2);
                if (!bl2) {
                    world.getBlockTicks().scheduleTick(blockPos, this, this.getDelay(blockState), TickPriority.HIGH);
                }
            }
        }
    }

    @Override
    public int getDirectSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        return blockState.getSignal(blockView, blockPos, direction);
    }

    @Override
    public int getSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        if (!blockState.get(POWERED)) {
            return 0;
        } else {
            return blockState.get(FACING) == direction ? this.getOutputSignal(blockView, blockPos, blockState) : 0;
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (blockState.canSurvive(world, blockPos)) {
            this.checkOutputState(world, blockPos, blockState);
        } else {
            BlockEntity blockEntity = this.hasBlockEntity() ? world.getBlockEntity(blockPos) : null;
            dropItems(blockState, world, blockPos, blockEntity);
            world.removeBlock(blockPos);

            for (Direction direction : Direction.values()) {
                world.updateNeighbors(blockPos.offset(direction), this);
            }
        }
    }

    protected void checkOutputState(World world, BlockPos blockPos, BlockState blockState) {
        if (!this.isLocked(world, blockPos, blockState)) {
            boolean bl = blockState.get(POWERED);
            boolean bl2 = this.shouldBePowered(world, blockPos, blockState);
            if (bl != bl2 && !world.getBlockTicks().willTickThisTick(blockPos, this)) {
                TickPriority tickPriority = TickPriority.HIGH;
                if (this.shouldPrioritize(world, blockPos, blockState)) {
                    tickPriority = TickPriority.EXTREMELY_HIGH;
                } else if (bl) {
                    tickPriority = TickPriority.VERY_HIGH;
                }

                world.getBlockTicks().scheduleTick(blockPos, this, this.getDelay(blockState), tickPriority);
            }
        }
    }

    public boolean isLocked(WorldView worldView, BlockPos blockPos, BlockState blockState) {
        return false;
    }

    protected boolean shouldBePowered(World world, BlockPos blockPos, BlockState blockState) {
        return this.getInputSignal(world, blockPos, blockState) > 0;
    }

    protected int getInputSignal(World world, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.get(FACING);
        BlockPos blockPos2 = blockPos.offset(direction);
        int i = world.getSignal(blockPos2, direction);
        if (i >= 15) {
            return i;
        }

        BlockState blockState2 = world.getBlockState(blockPos2);
        return Math.max(i, blockState2.getBlock() == Blocks.REDSTONE_WIRE ? blockState2.get(RedstoneWireBlock.POWER) : 0);
    }

    protected int getInputSignalFromSides(WorldView worldView, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.get(FACING);
        Direction direction2 = direction.clockwiseY();
        Direction direction3 = direction.counterClockwiseY();
        return Math.max(
            this.getInputSignalFromSide(worldView, blockPos.offset(direction2), direction2),
            this.getInputSignalFromSide(worldView, blockPos.offset(direction3), direction3)
        );
    }

    protected int getInputSignalFromSide(WorldView worldView, BlockPos blockPos, Direction direction) {
        BlockState blockState = worldView.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (this.isValidSideInput(blockState)) {
            if (block == Blocks.REDSTONE_BLOCK) {
                return 15;
            } else {
                return block == Blocks.REDSTONE_WIRE ? blockState.get(RedstoneWireBlock.POWER) : worldView.getDirectSignal(blockPos, direction);
            }
        } else {
            return 0;
        }
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(FACING, blockPlaceContext.getFacing().getOpposite());
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        if (this.shouldBePowered(world, blockPos, blockState)) {
            world.getBlockTicks().scheduleTick(blockPos, this, 1);
        }
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        this.updateNeighbors(world, blockPos, blockState);
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (!bl && blockState.getBlock() != blockState2.getBlock()) {
            super.onRemoved(blockState, world, blockPos, blockState2, bl);
            this.removeBlockEntity(world, blockPos);
            this.updateNeighbors(world, blockPos, blockState);
        }
    }

    protected void removeBlockEntity(World world, BlockPos blockPos) {
    }

    protected void updateNeighbors(World world, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.get(FACING);
        BlockPos blockPos2 = blockPos.offset(direction.getOpposite());
        world.neighborChanged(blockPos2, this, blockPos);
        world.updateNeighborsExcept(blockPos2, this, direction);
    }

    protected boolean isValidSideInput(BlockState blockState) {
        return blockState.isSignalSource();
    }

    protected int getOutputSignal(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        return 15;
    }

    public static boolean isDiode(BlockState blockState) {
        return blockState.getBlock() instanceof DiodeBlock;
    }

    public boolean shouldPrioritize(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.get(FACING).getOpposite();
        BlockState blockState2 = blockView.getBlockState(blockPos.offset(direction));
        return isDiode(blockState2) && blockState2.get(FACING) != direction;
    }

    protected abstract int getDelay(BlockState blockState);

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public boolean hasAmbientOcclusion(BlockState blockState) {
        return true;
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }
}

