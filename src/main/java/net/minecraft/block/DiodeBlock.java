package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class DiodeBlock extends HorizontalFacingBlock {
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.125, 1.0);
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");

    protected DiodeBlock() {
        super(Material.DECORATION);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        return world.getBlockState(blockPos.down()).isFullBlock();
    }

    @Override
    public void randomTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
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
                    world.scheduleTick(blockPos, this, this.getDelay(blockState), -1);
                }
            }
        }
    }

    @Override
    public int getDirectSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return blockState.getSignal(worldView, blockPos, direction);
    }

    @Override
    public int getSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        if (!blockState.get(POWERED)) {
            return 0;
        } else {
            return blockState.get(FACING) == direction ? this.getOutputSignal(worldView, blockPos, blockState) : 0;
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (blockState.getOutlineShape(world, blockPos)) {
            this.checkOutputState(world, blockPos, blockState);
        } else {
            blockState.dropItems(world, blockPos, 0);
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
            if (bl != bl2 && !world.willTickThisTick(blockPos, this)) {
                int i = -1;
                if (this.shouldPrioritize(world, blockPos, blockState)) {
                    i = -3;
                } else if (bl) {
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
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(FACING, blockPlaceContext.getFacing().getOpposite());
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        if (this.shouldBePowered(world, blockPos, blockState)) {
            world.scheduleTick(blockPos, this, 1);
        }
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        this.updateNeighbors(world, blockPos, blockState);
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            super.onRemoved(blockState, world, blockPos, blockState2);
            this.updateNeighbors(world, blockPos, blockState);
        }
    }

    protected void updateNeighbors(World world, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.get(FACING);
        BlockPos blockPos2 = blockPos.offset(direction.getOpposite());
        world.neighborChanged(blockPos2, this, blockPos);
        world.updateNeighborsExcept(blockPos2, this, direction);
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
        return blockState.getBlock() instanceof DiodeBlock;
    }

    public boolean shouldPrioritize(World world, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.get(FACING).getOpposite();
        BlockState blockState2 = world.getBlockState(blockPos.offset(direction));
        return isDiode(blockState2) && blockState2.get(FACING) != direction;
    }

    protected abstract int getDelay(BlockState blockState);

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldNotRender(BlockState blockState, WorldView worldView, BlockPos blockPos, BlockState blockState2, Direction direction) {
        return true;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }
}

