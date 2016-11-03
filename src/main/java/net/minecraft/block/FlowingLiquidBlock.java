package net.minecraft.block;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class FlowingLiquidBlock extends LiquidBlock {
    int adjacentSources;

    protected FlowingLiquidBlock(Material material) {
        super(material);
    }

    private void convertToSource(World world, BlockPos blockPos, BlockState blockState) {
        world.setBlockState(blockPos, getSource(this.material).defaultState().set(LEVEL, blockState.get(LEVEL)), 2);
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        int i = blockState.get(LEVEL);
        int j = 1;
        if (this.material == Material.LAVA && !world.dimension.yeetsWater()) {
            j = 2;
        }

        int k = this.getTickRate(world);
        if (i > 0) {
            int l = -100;
            this.adjacentSources = 0;

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                l = this.getLowestDepth(world, blockPos.offset(direction), l);
            }

            int m = l + j;
            if (m >= 8 || l < 0) {
                m = -1;
            }

            int n = this.getLiquidState(world.getBlockState(blockPos.up()));
            if (n >= 0) {
                if (n >= 8) {
                    m = n;
                } else {
                    m = n + 8;
                }
            }

            if (this.adjacentSources >= 2 && this.material == Material.WATER) {
                BlockState blockState2 = world.getBlockState(blockPos.down());
                if (blockState2.getMaterial().isSolid()) {
                    m = 0;
                } else if (blockState2.getMaterial() == this.material && blockState2.get(LEVEL) == 0) {
                    m = 0;
                }
            }

            if (this.material == Material.LAVA && i < 8 && m < 8 && m > i && random.nextInt(4) != 0) {
                k *= 4;
            }

            if (m == i) {
                this.convertToSource(world, blockPos, blockState);
            } else {
                i = m;
                if (i < 0) {
                    world.removeBlock(blockPos);
                } else {
                    blockState = blockState.set(LEVEL, i);
                    world.setBlockState(blockPos, blockState, 2);
                    world.scheduleTick(blockPos, this, k);
                    world.updateNeighbors(blockPos, this, false);
                }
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

            if (i >= 8) {
                this.spreadTo(world, blockPos.down(), blockState3, i);
            } else {
                this.spreadTo(world, blockPos.down(), blockState3, i + 8);
            }
        } else if (i >= 0 && (i == 0 || this.isLiquidBlocking(world, blockPos.down(), blockState3))) {
            Set<Direction> set = this.getSpread(world, blockPos);
            int o = i + j;
            if (i >= 8) {
                o = 1;
            }

            if (o >= 8) {
                return;
            }

            for (Direction direction2 : set) {
                this.spreadTo(world, blockPos.offset(direction2), world.getBlockState(blockPos.offset(direction2)), o);
            }
        }
    }

    private void spreadTo(World world, BlockPos blockPos, BlockState blockState, int i) {
        if (this.canSpreadTo(world, blockPos, blockState)) {
            if (blockState.getMaterial() != Material.AIR) {
                if (this.material == Material.LAVA) {
                    this.fizz(world, blockPos);
                } else {
                    blockState.getBlock().dropItems(world, blockPos, blockState, 0);
                }
            }

            world.setBlockState(blockPos, this.defaultState().set(LEVEL, i), 3);
        }
    }

    private int getDistanceToGap(World world, BlockPos blockPos, int i, Direction direction) {
        int j = 1000;

        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
            if (direction2 != direction) {
                BlockPos blockPos2 = blockPos.offset(direction2);
                BlockState blockState = world.getBlockState(blockPos2);
                if (!this.isLiquidBlocking(world, blockPos2, blockState) && (blockState.getMaterial() != this.material || blockState.get(LEVEL) > 0)) {
                    if (!this.isLiquidBlocking(world, blockPos2.down(), blockState)) {
                        return i;
                    }

                    if (i < this.getLevelDecrease(world)) {
                        int k = this.getDistanceToGap(world, blockPos2, i + 1, direction2.getOpposite());
                        if (k < j) {
                            j = k;
                        }
                    }
                }
            }
        }

        return j;
    }

    private int getLevelDecrease(World world) {
        return this.material == Material.LAVA && !world.dimension.yeetsWater() ? 2 : 4;
    }

    private Set<Direction> getSpread(World world, BlockPos blockPos) {
        int i = 1000;
        Set<Direction> set = EnumSet.noneOf(Direction.class);

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction);
            BlockState blockState = world.getBlockState(blockPos2);
            if (!this.isLiquidBlocking(world, blockPos2, blockState) && (blockState.getMaterial() != this.material || blockState.get(LEVEL) > 0)) {
                int j;
                if (this.isLiquidBlocking(world, blockPos2.down(), world.getBlockState(blockPos2.down()))) {
                    j = this.getDistanceToGap(world, blockPos2, 1, direction.getOpposite());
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

    private boolean isLiquidBlocking(World world, BlockPos blockPos, BlockState blockState) {
        Block block = world.getBlockState(blockPos).getBlock();
        if (block instanceof DoorBlock || block == Blocks.STANDING_SIGN || block == Blocks.LADDER || block == Blocks.REEDS) {
            return true;
        } else {
            return block.material != Material.PORTAL && block.material != Material.STRUCTURE_VOID ? block.material.blocksMovement() : true;
        }
    }

    protected int getLowestDepth(World world, BlockPos blockPos, int i) {
        int j = this.getLiquidState(world.getBlockState(blockPos));
        if (j < 0) {
            return i;
        }

        if (j == 0) {
            this.adjacentSources++;
        }

        if (j >= 8) {
            j = 0;
        }

        return i >= 0 && j >= i ? i : j;
    }

    private boolean canSpreadTo(World world, BlockPos blockPos, BlockState blockState) {
        Material material = blockState.getMaterial();
        return material != this.material && material != Material.LAVA && !this.isLiquidBlocking(world, blockPos, blockState);
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        if (!this.checkSpreadCollisions(world, blockPos, blockState)) {
            world.scheduleTick(blockPos, this, this.getTickRate(world));
        }
    }
}

