package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class AbstractPressurePlateBlock extends Block {
    protected static final Box PRESSED_SHAPE = new Box(0.0625, 0.0, 0.0625, 0.9375, 0.03125, 0.9375);
    protected static final Box UNPRESSED_SHAPE = new Box(0.0625, 0.0, 0.0625, 0.9375, 0.0625, 0.9375);
    protected static final Box COLLISION_SHAPE = new Box(0.125, 0.0, 0.125, 0.875, 0.25, 0.875);

    protected AbstractPressurePlateBlock(Material material) {
        this(material, material.getColor());
    }

    protected AbstractPressurePlateBlock(Material material, MapColor mapColor) {
        super(material, mapColor);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.setTicksRandomly(true);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        boolean bl = this.getOutputSignal(blockState) > 0;
        return bl ? PRESSED_SHAPE : UNPRESSED_SHAPE;
    }

    @Override
    public int getTickRate(World world) {
        return 20;
    }

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return EMPTY_BLOCK_SHAPE;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView worldView, BlockPos blockPos) {
        return true;
    }

    @Override
    public boolean canRespawnIn() {
        return true;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return this.canSitOnTop(world, blockPos.down());
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!this.canSitOnTop(world, blockPos.down())) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
        }
    }

    private boolean canSitOnTop(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos).isFullBlock() || world.getBlockState(blockPos).getBlock() instanceof FenceBlock;
    }

    @Override
    public void randomTick(World world, BlockPos blockPos, BlockState blockState, Random random) {
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!world.isClient) {
            int i = this.getOutputSignal(blockState);
            if (i > 0) {
                this.updateOutputState(world, blockPos, blockState, i);
            }
        }
    }

    @Override
    public void onEntityCollision(World world, BlockPos blockPos, BlockState blockState, Entity entity) {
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
            world.scheduleTick(new BlockPos(blockPos), this, this.getTickRate(world));
        }
    }

    protected abstract void playPressSound(World world, BlockPos blockPos);

    protected abstract void playUnpressSound(World world, BlockPos blockPos);

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        if (this.getOutputSignal(blockState) > 0) {
            this.updateNeighbors(world, blockPos);
        }

        super.onRemoved(world, blockPos, blockState);
    }

    protected void updateNeighbors(World world, BlockPos blockPos) {
        world.updateNeighbors(blockPos, this, false);
        world.updateNeighbors(blockPos.down(), this, false);
    }

    @Override
    public int getSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return this.getOutputSignal(blockState);
    }

    @Override
    public int getDirectSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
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
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

