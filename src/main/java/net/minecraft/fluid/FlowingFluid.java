package net.minecraft.fluid;

import java.util.EnumSet;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FaceShape;
import net.minecraft.block.LiquidBlockContainer;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public abstract class FlowingFluid implements Fluid {
    @Override
    public Vec3d getFlow(WorldView worldView, BlockPos blockPos, FluidState fluidState) {
        double d = 0.0;
        double e = 0.0;
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            pooledMutable.set(blockPos).move(direction);
            BlockState blockState = worldView.getBlockState(pooledMutable);
            float f = blockState.getFluidState().getHeight();
            float g = 0.0F;
            if (f == 0.0F) {
                if (!blockState.getMaterial().blocksMovement()) {
                    f = worldView.getFluidState(pooledMutable.down()).getHeight();
                    if (f > 0.0F) {
                        g = f - fluidState.getHeight();
                    }
                }
            } else if (f > 0.0F) {
                g = fluidState.getHeight() - f;
            }

            if (g != 0.0F) {
                d += direction.getOffsetX() * g;
                e += direction.getOffsetZ() * g;
            }
        }

        Vec3d vec3d = new Vec3d(d, 0.0, e);
        if (fluidState.isSource()) {
            for (Direction direction2 : Direction.Plane.HORIZONTAL) {
                pooledMutable.set(blockPos).move(direction2);
                if (this.isSolidFace(worldView, pooledMutable, direction2) || this.isSolidFace(worldView, pooledMutable.up(), direction2)) {
                    vec3d = vec3d.normalize().add(0.0, -6.0, 0.0);
                    break;
                }
            }
        }

        pooledMutable.release();
        return vec3d.normalize();
    }

    protected boolean isSolidFace(BlockView blockView, BlockPos blockPos, Direction direction) {
        BlockState blockState = blockView.getBlockState(blockPos);
        Block block = blockState.getBlock();
        FluidState fluidState = blockState.getFluidState();
        if (fluidState.getFluid() == this) {
            return false;
        }

        if (direction == Direction.UP) {
            return true;
        }

        if (blockState.getMaterial() == Material.ICE) {
            return false;
        }

        boolean bl = Block.isExceptionForAttachment(block) || block instanceof StairsBlock;
        return !bl && blockState.getFaceShape(blockView, blockPos, direction) == FaceShape.SOLID;
    }

    protected void spread(WorldAccess worldAccess, BlockPos blockPos, FluidState fluidState) {
        if (!fluidState.isEmpty()) {
            BlockState blockState = worldAccess.getBlockState(blockPos);
            BlockPos blockPos2 = blockPos.down();
            BlockState blockState2 = worldAccess.getBlockState(blockPos2);
            if (this.canSpreadTo(worldAccess, blockPos, blockState, Direction.DOWN, blockPos2, blockState2)) {
                this.spreadTo(worldAccess, blockPos2, blockState2, Direction.DOWN);
            } else if (fluidState.isFalling() || !this.canHoldFluid(worldAccess, blockPos, blockState, Direction.DOWN, blockPos2, blockState2)) {
                Set<Direction> set = this.getSpread(worldAccess, blockPos, blockState);
                int i = fluidState.getLevel() - this.getLevelDrop(worldAccess);
                if (fluidState.isSource()) {
                    i = 7;
                }

                if (i <= 0) {
                    return;
                }

                for (Direction direction : set) {
                    BlockPos blockPos3 = blockPos.offset(direction);
                    BlockState blockState3 = worldAccess.getBlockState(blockPos3);
                    if (this.canSpreadTo(worldAccess, blockPos, blockState, direction, blockPos3, blockState3)) {
                        this.spreadTo(worldAccess, blockPos3, blockState3, direction);
                    }
                }
            }
        }
    }

    protected FluidState getSpreadFluid(WorldView worldView, BlockPos blockPos, BlockState blockState) {
        int i = 0;
        int j = 0;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction);
            BlockState blockState2 = worldView.getBlockState(blockPos2);
            FluidState fluidState = blockState2.getFluidState();
            if (fluidState.getFluid() == this
                && !VoxelShapes.adjacentSidesCoverSquare(
                    blockState.getCollisionShape(worldView, blockPos), blockState2.getCollisionShape(worldView, blockPos2), direction
                )) {
                if (fluidState.isFalling()) {
                    j++;
                }

                i = Math.max(i, fluidState.getLevel());
            }
        }

        if (this.canConvertToSource() && j >= 2) {
            BlockState blockState3 = worldView.getBlockState(blockPos.down());
            if (blockState3.getMaterial().isSolid() || blockState3.getFluidState().getFluid() == this && blockState3.getFluidState().isFalling()) {
                return this.createState(8, false, true);
            }
        }

        FluidState fluidState2 = worldView.getFluidState(blockPos.up());
        if (!fluidState2.isEmpty()
            && fluidState2.getFluid() == this
            && !VoxelShapes.adjacentSidesCoverSquare(
                blockState.getCollisionShape(worldView, blockPos),
                worldView.getBlockState(blockPos.up()).getCollisionShape(worldView, blockPos.up()),
                Direction.UP
            )) {
            return this.createState(8, true, false);
        }

        int k = i - this.getLevelDrop(worldView);
        return k <= 0 ? FluidState.EMPTY : this.createState(k, fluidState2.getFluid() == this, false);
    }

    protected abstract boolean canConvertToSource();

    protected void spreadTo(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, Direction direction) {
        FluidState fluidState = this.getSpreadFluid(worldAccess, blockPos, blockState);
        if (blockState.getBlock() instanceof LiquidBlockContainer) {
            ((LiquidBlockContainer)blockState.getBlock()).placeLiquid(worldAccess, blockPos, blockState, fluidState);
        } else {
            if (!blockState.isAir()) {
                this.beforeBreakBlock(worldAccess, blockPos, blockState);
            }

            worldAccess.setBlockState(blockPos, this.getLegacyBlockState(fluidState), 3);
        }
    }

    protected abstract void beforeBreakBlock(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState);

    protected int findDistanceToSlope(WorldView worldView, BlockPos blockPos, int i, Direction direction, BlockState blockState) {
        int j = 1000;

        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
            if (direction2 != direction) {
                BlockPos blockPos2 = blockPos.offset(direction2);
                BlockState blockState2 = worldView.getBlockState(blockPos2);
                FluidState fluidState = blockState2.getFluidState();
                if (this.canHoldFluid(worldView, blockPos, blockState, direction2, blockPos2, blockState2)
                    && (fluidState.getFluid() != this || !fluidState.isFalling())) {
                    if (this.canHoldFluid(worldView, blockPos2, blockState2, Direction.DOWN, blockPos2.down(), worldView.getBlockState(blockPos2.down()))) {
                        return i;
                    }

                    if (i < this.getSlopeFindDistance(worldView)) {
                        int k = this.findDistanceToSlope(worldView, blockPos2, i + 1, direction2.getOpposite(), blockState2);
                        if (k < j) {
                            j = k;
                        }
                    }
                }
            }
        }

        return j;
    }

    protected abstract int getSlopeFindDistance(WorldView worldView);

    protected Set<Direction> getSpread(WorldView worldView, BlockPos blockPos, BlockState blockState) {
        int i = 1000;
        Set<Direction> set = EnumSet.noneOf(Direction.class);

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction);
            BlockState blockState2 = worldView.getBlockState(blockPos2);
            FluidState fluidState = blockState2.getFluidState();
            if (this.canHoldFluid(worldView, blockPos, blockState, direction, blockPos2, blockState2)
                && (fluidState.getFluid() != this || !fluidState.isFalling())) {
                int j;
                if (!this.canHoldFluid(worldView, blockPos2, blockState2, Direction.DOWN, blockPos2.down(), worldView.getBlockState(blockPos2.down()))) {
                    j = this.findDistanceToSlope(worldView, blockPos2, 1, direction.getOpposite(), blockState2);
                } else {
                    j = 0;
                }

                if (j < i) {
                    set.clear();
                }

                if (j <= i) {
                    set.add(direction);
                    i = j;
                }
            }
        }

        return set;
    }

    protected boolean canHoldFluid(
        BlockView blockView, BlockPos blockPos, BlockState blockState, Direction direction, BlockPos blockPos2, BlockState blockState2
    ) {
        Block block = blockState2.getBlock();
        if (VoxelShapes.adjacentSidesCoverSquare(
            blockState.getCollisionShape(blockView, blockPos), blockState2.getCollisionShape(blockView, blockPos2), direction
        )) {
            return false;
        } else if (block instanceof LiquidBlockContainer) {
            return ((LiquidBlockContainer)block).canPlaceLiquid(blockView, blockPos2, blockState2, this);
        } else if (!(block instanceof DoorBlock)
            && block != Blocks.STANDING_SIGN
            && block != Blocks.LADDER
            && block != Blocks.REEDS
            && block != Blocks.BUBBLE_COLUMN) {
            Material material = blockState2.getMaterial();
            return material != Material.PORTAL
                    && material != Material.STRUCTURE_VOID
                    && material != Material.WATER_PLANT
                    && material != Material.REPLACEABLE_WATER_PLANT
                ? !material.blocksMovement()
                : false;
        } else {
            return false;
        }
    }

    protected boolean canSpreadTo(
        BlockView blockView, BlockPos blockPos, BlockState blockState, Direction direction, BlockPos blockPos2, BlockState blockState2
    ) {
        return blockState2.getFluidState().getFluid().canBeReplaced(this, direction)
            && this.canHoldFluid(blockView, blockPos, blockState, direction, blockPos2, blockState2);
    }

    protected abstract int getLevelDrop(WorldView worldView);

    protected int getSpreadDelay(World world, FluidState fluidState, FluidState fluidState2) {
        return this.getTickRate(world);
    }

    @Override
    public void tick(World world, BlockPos blockPos, FluidState fluidState) {
        if (!fluidState.isFalling()) {
            FluidState fluidState2 = this.getSpreadFluid(world, blockPos, world.getBlockState(blockPos));
            int i = this.getSpreadDelay(world, fluidState, fluidState2);
            if (fluidState2.isEmpty()) {
                fluidState = fluidState2;
                world.setBlockState(blockPos, Blocks.AIR.defaultState(), 3);
            } else if (!fluidState2.equals(fluidState)) {
                fluidState = fluidState2;
                BlockState blockState = this.getLegacyBlockState(fluidState);
                world.setBlockState(blockPos, blockState, 2);
                world.getFluidTicks().scheduleTick(blockPos, this, i);
                world.updateNeighbors(blockPos, blockState.getBlock());
            }
        }

        this.spread(world, blockPos, fluidState);
    }
}

