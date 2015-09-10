package net.minecraft.block;

import java.util.Random;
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
    protected AbstractPressurePlateBlock(Material material) {
        this(material, material.getColor());
    }

    protected AbstractPressurePlateBlock(Material material, MapColor mapColor) {
        super(material, mapColor);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.setTicksRandomly(true);
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        this.updateShape(worldView.getBlockState(blockPos));
    }

    protected void updateShape(BlockState blockState) {
        boolean bl = this.getOutputSignal(blockState) > 0;
        float f = 0.0625F;
        if (bl) {
            this.setShape(new Box(0.0625, 0.0, 0.0625, 0.9375, 0.03125, 0.9375));
        } else {
            this.setShape(new Box(0.0625, 0.0, 0.0625, 0.9375, 0.0625, 0.9375));
        }
    }

    @Override
    public int getTickRate(World world) {
        return 20;
    }

    @Override
    public Box getCollisionShape(BlockState blockState, World world, BlockPos blockPos) {
        return null;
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
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (!this.canSitOnTop(world, blockPos.down())) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
        }
    }

    private boolean canSitOnTop(World world, BlockPos blockPos) {
        return World.hasSolidTop(world, blockPos) || world.getBlockState(blockPos).getBlock() instanceof FenceBlock;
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
            world.playSound(blockPos.getX() + 0.5, blockPos.getY() + 0.1, blockPos.getZ() + 0.5, "random.click", 0.3F, 0.5F);
        } else if (bl2 && !bl) {
            world.playSound(blockPos.getX() + 0.5, blockPos.getY() + 0.1, blockPos.getZ() + 0.5, "random.click", 0.3F, 0.6F);
        }

        if (bl2) {
            world.scheduleTick(new BlockPos(blockPos), this, this.getTickRate(world));
        }
    }

    protected Box getActivationBounds(BlockPos blockPos) {
        float f = 0.125F;
        return new Box(
            blockPos.getX() + 0.125F,
            blockPos.getY(),
            blockPos.getZ() + 0.125F,
            blockPos.getX() + 1 - 0.125F,
            blockPos.getY() + 0.25,
            blockPos.getZ() + 1 - 0.125F
        );
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        if (this.getOutputSignal(blockState) > 0) {
            this.updateNeighbors(world, blockPos);
        }

        super.onRemoved(world, blockPos, blockState);
    }

    protected void updateNeighbors(World world, BlockPos blockPos) {
        world.updateNeighbors(blockPos, this);
        world.updateNeighbors(blockPos.down(), this);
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
    public void resetShape() {
        float f = 0.5F;
        float g = 0.125F;
        float h = 0.5F;
        this.setShape(new Box(0.0, 0.375, 0.0, 1.0, 0.625, 1.0));
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return PistonMoveBehavior.DESTROY;
    }

    protected abstract int calculateOutputSignal(World world, BlockPos blockPos);

    protected abstract int getOutputSignal(BlockState blockState);

    protected abstract BlockState setOutputSignal(BlockState blockState, int i);
}

