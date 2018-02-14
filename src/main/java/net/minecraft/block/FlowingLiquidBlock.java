package net.minecraft.block;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class FlowingLiquidBlock extends LiquidBlock {
    protected FlowingLiquidBlock(Block.Properties properties) {
        super(properties);
    }

    private void convertToSource(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        worldAccess.setBlockState(blockPos, getSource(this.material).defaultState().set(LEVEL, blockState.get(LEVEL)), 2);
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        int i = blockState.get(LEVEL);
        int j = this.material == Material.LAVA && !world.getDimension().yeetsWater() ? 2 : 1;
        int k = this.getTickRate(world);
        if (i > 0) {
            int l = this.m_99800943(world, blockPos, j);
            if (this.material == Material.LAVA && i < 8 && l < 8 && l > i && random.nextInt(4) != 0) {
                k *= 4;
            }

            if (l < 0) {
                i = l;
                world.removeBlock(blockPos);
            } else if (l == i) {
                this.convertToSource(world, blockPos, blockState);
            } else {
                i = l;
                BlockState blockState2 = blockState.set(LEVEL, i);
                world.setBlockState(blockPos, blockState2, 2);
                world.scheduleTick(blockPos, this, k);
                world.updateNeighbors(blockPos, this);
            }
        } else {
            this.convertToSource(world, blockPos, blockState);
        }

        BlockState blockState3 = world.getBlockState(blockPos.down());
        if (this.canSpreadTo(world, blockPos.down(), blockState3)) {
            if (this.material == Material.LAVA && world.getBlockState(blockPos.down()).getMaterial() == Material.WATER) {
                world.setBlockState(blockPos.down(), Blocks.STONE.defaultState());
                this.fizz(world, blockPos.down());
                return;
            }

            this.spreadTo(world, blockPos.down(), blockState3, i % 8 + 8);
        } else if (i >= 0 && (i == 0 || this.isLiquidBlocking(world, blockPos.down(), blockState3))) {
            Set<Direction> set = this.getSpread(world, blockPos);
            int m = i + j;
            if (i >= 8) {
                m = 1;
            }

            if (m >= 8) {
                return;
            }

            for (Direction direction : set) {
                this.spreadTo(world, blockPos.offset(direction), world.getBlockState(blockPos.offset(direction)), m);
            }
        }
    }

    protected int m_99800943(WorldAccess worldAccess, BlockPos blockPos, int i) {
        int j = Integer.MAX_VALUE;
        int k = 0;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction);
            int l = this.getLiquidState(worldAccess.getBlockState(blockPos2));
            k += l == 0 ? 1 : 0;
            if (l >= 0) {
                j = Math.min(j, l < 8 ? l : 0);
            }
        }

        int m = j + i;
        if (m >= 8) {
            m = -1;
        }

        int n = this.getLiquidState(worldAccess.getBlockState(blockPos.up()));
        if (n >= 0) {
            m = n % 8 + 8;
        }

        if (this.material == Material.WATER && k >= 2) {
            BlockState blockState = worldAccess.getBlockState(blockPos.down());
            if (blockState.getMaterial().isSolid() || blockState.getMaterial() == this.material && blockState.get(LEVEL) == 0) {
                m = 0;
            }
        }

        return m;
    }

    private void spreadTo(World world, BlockPos blockPos, BlockState blockState, int i) {
        if (this.canSpreadTo(world, blockPos, blockState)) {
            if (!blockState.isAir()) {
                if (this.material == Material.LAVA) {
                    this.fizz(world, blockPos);
                } else {
                    blockState.dropItems(world, blockPos, 0);
                }
            }

            world.setBlockState(blockPos, this.defaultState().set(LEVEL, i), 3);
        }
    }

    private int getDistanceToGap(WorldAccess worldAccess, BlockPos blockPos, int i, Direction direction) {
        int j = 1000;

        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
            if (direction2 != direction) {
                BlockPos blockPos2 = blockPos.offset(direction2);
                BlockState blockState = worldAccess.getBlockState(blockPos2);
                if (!this.isLiquidBlocking(worldAccess, blockPos2, blockState) && (blockState.getMaterial() != this.material || blockState.get(LEVEL) > 0)) {
                    if (!this.isLiquidBlocking(worldAccess, blockPos2.down(), blockState)) {
                        return i;
                    }

                    if (i < this.getLevelDecrease(worldAccess)) {
                        int k = this.getDistanceToGap(worldAccess, blockPos2, i + 1, direction2.getOpposite());
                        if (k < j) {
                            j = k;
                        }
                    }
                }
            }
        }

        return j;
    }

    private int getLevelDecrease(WorldAccess worldAccess) {
        return this.material == Material.LAVA && !worldAccess.getDimension().yeetsWater() ? 2 : 4;
    }

    private Set<Direction> getSpread(WorldAccess worldAccess, BlockPos blockPos) {
        int i = 1000;
        Set<Direction> set = EnumSet.noneOf(Direction.class);

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction);
            BlockState blockState = worldAccess.getBlockState(blockPos2);
            if (!this.isLiquidBlocking(worldAccess, blockPos2, blockState) && (blockState.getMaterial() != this.material || blockState.get(LEVEL) > 0)) {
                int j;
                if (this.isLiquidBlocking(worldAccess, blockPos2.down(), worldAccess.getBlockState(blockPos2.down()))) {
                    j = this.getDistanceToGap(worldAccess, blockPos2, 1, direction.getOpposite());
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

    private boolean isLiquidBlocking(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        Block block = worldAccess.getBlockState(blockPos).getBlock();
        if (!(block instanceof DoorBlock)
            && block != Blocks.STANDING_SIGN
            && block != Blocks.LADDER
            && block != Blocks.REEDS
            && block != Blocks.BUBBLE_COLUMN
            && block != Blocks.KELP
            && block != Blocks.KELP_PLANT
            && block != Blocks.SEA_GRASS
            && block != Blocks.TALL_SEAGRASS) {
            Material material = blockState.getMaterial();
            return material != Material.PORTAL && material != Material.STRUCTURE_VOID ? block.material.blocksMovement() : true;
        } else {
            return true;
        }
    }

    private boolean canSpreadTo(World world, BlockPos blockPos, BlockState blockState) {
        Material material = blockState.getMaterial();
        return material != this.material && material != Material.LAVA && !this.isLiquidBlocking(world, blockPos, blockState);
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState2.getBlock() != blockState.getBlock()) {
            if (!this.checkSpreadCollisions(world, blockPos, blockState)) {
                world.scheduleTick(blockPos, this, this.getTickRate(world));
            }
        }
    }
}

