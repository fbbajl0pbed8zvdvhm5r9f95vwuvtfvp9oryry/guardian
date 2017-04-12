package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class DiodeBlock extends HorizontalFacingBlock {
    protected static final Box SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 0.125, 1.0);
    protected final boolean powered;

    protected DiodeBlock(boolean bl) {
        super(Material.DECORATION);
        this.powered = bl;
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos.down()).isFullBlock() ? super.canBePlaced(world, blockPos) : false;
    }

    public boolean canSurvive(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos.down()).isFullBlock();
    }

    @Override
    public void randomTick(World world, BlockPos blockPos, BlockState blockState, Random random) {
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!this.isLocked(world, blockPos, blockState)) {
            boolean bl = this.shouldBePowered(world, blockPos, blockState);
            if (this.powered && !bl) {
                world.setBlockState(blockPos, this.setPowered(blockState), 2);
            } else if (!this.powered) {
                world.setBlockState(blockPos, this.setUnpowered(blockState), 2);
                if (!bl) {
                    world.scheduleTick(blockPos, this.setUnpowered(blockState).getBlock(), this.getTickingDelay(blockState), -1);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return direction.getAxis() != Direction.Axis.Y;
    }

    protected boolean isPowered(BlockState blockState) {
        return this.powered;
    }

    @Override
    public int getDirectSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return blockState.getSignal(worldView, blockPos, direction);
    }

    @Override
    public int getSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        if (!this.isPowered(blockState)) {
            return 0;
        } else {
            return blockState.get(FACING) == direction ? this.getOutputSignal(worldView, blockPos, blockState) : 0;
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (this.canSurvive(world, blockPos)) {
            this.checkOutputState(world, blockPos, blockState);
        } else {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);

            for (Direction direction : Direction.values()) {
                world.updateNeighbors(blockPos.offset(direction), this, false);
            }
        }
    }

    protected void checkOutputState(World world, BlockPos blockPos, BlockState blockState) {
        if (!this.isLocked(world, blockPos, blockState)) {
            boolean bl = this.shouldBePowered(world, blockPos, blockState);
            if (this.powered != bl && !world.willTickThisTick(blockPos, this)) {
                int i = -1;
                if (this.shouldPrioritize(world, blockPos, blockState)) {
                    i = -3;
                } else if (this.powered) {
                    i = -2;
                }

                world.scheduleTick(blockPos, this, this.getDelay(blockState), i);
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
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(FACING, livingEntity.getHorizontalFacing().getOpposite());
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        if (this.shouldBePowered(world, blockPos, blockState)) {
            world.scheduleTick(blockPos, this, 1);
        }
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        this.updateNeighbors(world, blockPos, blockState);
    }

    protected void updateNeighbors(World world, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.get(FACING);
        BlockPos blockPos2 = blockPos.offset(direction.getOpposite());
        world.neighborChanged(blockPos2, this, blockPos);
        world.updateNeighborsExcept(blockPos2, this, direction);
    }

    @Override
    public void onBroken(World world, BlockPos blockPos, BlockState blockState) {
        if (this.powered) {
            for (Direction direction : Direction.values()) {
                world.updateNeighbors(blockPos.offset(direction), this, false);
            }
        }

        super.onBroken(world, blockPos, blockState);
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    protected boolean isValidSideInput(BlockState blockState) {
        return blockState.isSignalSource();
    }

    protected int getOutputSignal(WorldView worldView, BlockPos blockPos, BlockState blockState) {
        return 15;
    }

    public static boolean isDiode(BlockState blockState) {
        return Blocks.REPEATER.isSameDiode(blockState) || Blocks.COMPARATOR.isSameDiode(blockState);
    }

    public boolean isSameDiode(BlockState blockState) {
        Block block = blockState.getBlock();
        return block == this.setUnpowered(this.defaultState()).getBlock() || block == this.setPowered(this.defaultState()).getBlock();
    }

    public boolean shouldPrioritize(World world, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.get(FACING).getOpposite();
        BlockPos blockPos2 = blockPos.offset(direction);
        return isDiode(world.getBlockState(blockPos2)) ? world.getBlockState(blockPos2).get(FACING) != direction : false;
    }

    protected int getTickingDelay(BlockState blockState) {
        return this.getDelay(blockState);
    }

    protected abstract int getDelay(BlockState blockState);

    protected abstract BlockState setUnpowered(BlockState blockState);

    protected abstract BlockState setPowered(BlockState blockState);

    @Override
    public boolean is(Block block) {
        return this.isSameDiode(block.defaultState());
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }
}

