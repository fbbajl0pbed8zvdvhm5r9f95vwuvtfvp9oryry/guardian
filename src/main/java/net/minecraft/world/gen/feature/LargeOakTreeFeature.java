package net.minecraft.world.gen.feature;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.block.AbstractLogBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldAccess;

public class LargeOakTreeFeature extends AbstractTreeFeature<FlowerConfiguration> {
    private static final BlockState LOG = Blocks.OAK_LOG.defaultState();
    private static final BlockState LEAVES = Blocks.OAK_LEAVES.defaultState();

    public LargeOakTreeFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function, boolean bl) {
        super(function, bl);
    }

    private void placeCluster(WorldAccess worldAccess, BlockPos blockPos, float f) {
        int i = (int)(f + 0.618);

        for (int j = -i; j <= i; j++) {
            for (int k = -i; k <= i; k++) {
                if (Math.pow(Math.abs(j) + 0.5, 2.0) + Math.pow(Math.abs(k) + 0.5, 2.0) <= f * f) {
                    BlockPos blockPos2 = blockPos.add(j, 0, k);
                    BlockState blockState = worldAccess.getBlockState(blockPos2);
                    if (blockState.isAir() || blockState.getMaterial() == Material.LEAVES) {
                        this.setBlockState(worldAccess, blockPos2, LEAVES);
                    }
                }
            }
        }
    }

    private float getTreeShape(int i, int j) {
        if (j < i * 0.3F) {
            return -1.0F;
        }

        float f = i / 2.0F;
        float g = f - j;
        float h = MathHelper.sqrt(f * f - g * g);
        if (g == 0.0F) {
            h = f;
        } else if (Math.abs(g) >= f) {
            return 0.0F;
        }

        return h * 0.5F;
    }

    private float getClusterShape(int i) {
        if (i < 0 || i >= 5) {
            return -1.0F;
        } else {
            return i != 0 && i != 4 ? 3.0F : 2.0F;
        }
    }

    private void placeFoliageCluster(WorldAccess worldAccess, BlockPos blockPos) {
        for (int i = 0; i < 5; i++) {
            this.placeCluster(worldAccess, blockPos.up(i), this.getClusterShape(i));
        }
    }

    private int tryBranch(Set<BlockPos> set, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2, boolean bl) {
        if (!bl && Objects.equals(blockPos, blockPos2)) {
            return -1;
        }

        BlockPos blockPos3 = blockPos2.add(-blockPos.getX(), -blockPos.getY(), -blockPos.getZ());
        int i = this.max(blockPos3);
        float f = (float)blockPos3.getX() / i;
        float g = (float)blockPos3.getY() / i;
        float h = (float)blockPos3.getZ() / i;

        for (int j = 0; j <= i; j++) {
            BlockPos blockPos4 = blockPos.add(0.5F + j * f, 0.5F + j * g, 0.5F + j * h);
            if (bl) {
                this.setBlockState(set, worldAccess, blockPos4, LOG.set(AbstractLogBlock.AXIS, this.getLogAxis(blockPos, blockPos4)));
            } else if (!this.canReplace(worldAccess.getBlockState(blockPos4).getBlock())) {
                return j;
            }
        }

        return -1;
    }

    private int max(BlockPos blockPos) {
        int i = MathHelper.abs(blockPos.getX());
        int j = MathHelper.abs(blockPos.getY());
        int k = MathHelper.abs(blockPos.getZ());
        if (k > i && k > j) {
            return k;
        } else {
            return j > i ? j : i;
        }
    }

    private Direction.Axis getLogAxis(BlockPos blockPos, BlockPos blockPos2) {
        Direction.Axis axis = Direction.Axis.Y;
        int i = Math.abs(blockPos2.getX() - blockPos.getX());
        int j = Math.abs(blockPos2.getZ() - blockPos.getZ());
        int k = Math.max(i, j);
        if (k > 0) {
            if (i == k) {
                axis = Direction.Axis.X;
            } else if (j == k) {
                axis = Direction.Axis.Z;
            }
        }

        return axis;
    }

    private void placeFoliage(WorldAccess worldAccess, int i, BlockPos blockPos, List<LargeOakTreeFeature.BranchPos> list) {
        for (LargeOakTreeFeature.BranchPos branchPos : list) {
            if (this.shouldPlaceBranch(i, branchPos.getBaseY() - blockPos.getY())) {
                this.placeFoliageCluster(worldAccess, branchPos);
            }
        }
    }

    private boolean shouldPlaceBranch(int i, int j) {
        return j >= i * 0.2;
    }

    private void placeTrunk(Set<BlockPos> set, WorldAccess worldAccess, BlockPos blockPos, int i) {
        this.tryBranch(set, worldAccess, blockPos, blockPos.up(i), true);
    }

    private void placeBranches(Set<BlockPos> set, WorldAccess worldAccess, int i, BlockPos blockPos, List<LargeOakTreeFeature.BranchPos> list) {
        for (LargeOakTreeFeature.BranchPos branchPos : list) {
            int j = branchPos.getBaseY();
            BlockPos blockPos2 = new BlockPos(blockPos.getX(), j, blockPos.getZ());
            if (!blockPos2.equals(branchPos) && this.shouldPlaceBranch(i, j - blockPos.getY())) {
                this.tryBranch(set, worldAccess, blockPos2, branchPos, true);
            }
        }
    }

    @Override
    public boolean doPlace(Set<BlockPos> set, WorldAccess worldAccess, Random random, BlockPos blockPos) {
        Random random2 = new Random(random.nextLong());
        int i = this.canPlace(set, worldAccess, blockPos, 5 + random2.nextInt(12));
        if (i == -1) {
            return false;
        }

        this.placeDirt(worldAccess, blockPos.down());
        int j = (int)(i * 0.618);
        if (j >= i) {
            j = i - 1;
        }

        double d = 1.0;
        int k = (int)(1.382 + Math.pow(1.0 * i / 13.0, 2.0));
        if (k < 1) {
            k = 1;
        }

        int l = blockPos.getY() + j;
        int m = i - 5;
        List<LargeOakTreeFeature.BranchPos> list = Lists.newArrayList();
        list.add(new LargeOakTreeFeature.BranchPos(blockPos.up(m), l));

        for (; m >= 0; m--) {
            float f = this.getTreeShape(i, m);
            if (!(f < 0.0F)) {
                for (int n = 0; n < k; n++) {
                    double e = 1.0;
                    double g = 1.0 * f * (random2.nextFloat() + 0.328);
                    double h = random2.nextFloat() * 2.0F * Math.PI;
                    double o = g * Math.sin(h) + 0.5;
                    double p = g * Math.cos(h) + 0.5;
                    BlockPos blockPos2 = blockPos.add(o, m - 1, p);
                    BlockPos blockPos3 = blockPos2.up(5);
                    if (this.tryBranch(set, worldAccess, blockPos2, blockPos3, false) == -1) {
                        int q = blockPos.getX() - blockPos2.getX();
                        int r = blockPos.getZ() - blockPos2.getZ();
                        double s = blockPos2.getY() - Math.sqrt(q * q + r * r) * 0.381;
                        int t = s > l ? l : (int)s;
                        BlockPos blockPos4 = new BlockPos(blockPos.getX(), t, blockPos.getZ());
                        if (this.tryBranch(set, worldAccess, blockPos4, blockPos2, false) == -1) {
                            list.add(new LargeOakTreeFeature.BranchPos(blockPos2, blockPos4.getY()));
                        }
                    }
                }
            }
        }

        this.placeFoliage(worldAccess, i, blockPos, list);
        this.placeTrunk(set, worldAccess, blockPos, j);
        this.placeBranches(set, worldAccess, i, blockPos, list);
        return true;
    }

    private int canPlace(Set<BlockPos> set, WorldAccess worldAccess, BlockPos blockPos, int i) {
        Block block = worldAccess.getBlockState(blockPos.down()).getBlock();
        if (!Block.isDirt(block) && block != Blocks.GRASS_BLOCK && block != Blocks.FARMLAND) {
            return -1;
        } else {
            int j = this.tryBranch(set, worldAccess, blockPos, blockPos.up(i - 1), false);
            if (j == -1) {
                return i;
            } else {
                return j < 6 ? -1 : j;
            }
        }
    }

    static class BranchPos extends BlockPos {
        private final int baseY;

        public BranchPos(BlockPos blockPos, int i) {
            super(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            this.baseY = i;
        }

        public int getBaseY() {
            return this.baseY;
        }
    }
}

