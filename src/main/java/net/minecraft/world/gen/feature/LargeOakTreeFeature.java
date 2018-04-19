package net.minecraft.world.gen.feature;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.AbstractLogBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class LargeOakTreeFeature extends AbstractTreeFeature<FeatureConfiguration> {
    private final double trunkScale = 0.618;
    private final double branchSlope = 0.381;
    private final double branchLengthScale = 1.0;
    private final double foliageDensity = 1.0;
    private final int trunkWidth = 1;
    private final int maxTrunkHeight = 12;
    private final int foliageClusterHeight = 5;

    public LargeOakTreeFeature(boolean bl) {
        super(bl);
    }

    void makeBranches(BlockView blockView, BlockPos blockPos, Random random, int i, int j, List<LargeOakTreeFeature.BranchPos> list) {
        int k = (int)(1.382 + Math.pow(1.0 * i / 13.0, 2.0));
        if (k < 1) {
            k = 1;
        }

        int l = blockPos.getY() + j;
        int m = i - 5;
        list.add(new LargeOakTreeFeature.BranchPos(blockPos.up(m), l));

        for (; m >= 0; m--) {
            float f = this.getTreeShape(i, m);
            if (!(f < 0.0F)) {
                for (int n = 0; n < k; n++) {
                    double d = 1.0 * f * (random.nextFloat() + 0.328);
                    double e = random.nextFloat() * 2.0F * Math.PI;
                    double g = d * Math.sin(e) + 0.5;
                    double h = d * Math.cos(e) + 0.5;
                    BlockPos blockPos2 = blockPos.add(g, m - 1, h);
                    BlockPos blockPos3 = blockPos2.up(5);
                    if (this.tryBranch(blockView, blockPos2, blockPos3) == -1) {
                        int o = blockPos.getX() - blockPos2.getX();
                        int p = blockPos.getZ() - blockPos2.getZ();
                        double q = blockPos2.getY() - Math.sqrt(o * o + p * p) * 0.381;
                        int r = q > l ? l : (int)q;
                        BlockPos blockPos4 = new BlockPos(blockPos.getX(), r, blockPos.getZ());
                        if (this.tryBranch(blockView, blockPos4, blockPos2) == -1) {
                            list.add(new LargeOakTreeFeature.BranchPos(blockPos2, blockPos4.getY()));
                        }
                    }
                }
            }
        }
    }

    void placeCluster(WorldAccess worldAccess, BlockPos blockPos, float f, BlockState blockState) {
        int i = (int)(f + 0.618);

        for (int j = -i; j <= i; j++) {
            for (int k = -i; k <= i; k++) {
                if (Math.pow(Math.abs(j) + 0.5, 2.0) + Math.pow(Math.abs(k) + 0.5, 2.0) <= f * f) {
                    BlockPos blockPos2 = blockPos.add(j, 0, k);
                    BlockState blockState2 = worldAccess.getBlockState(blockPos2);
                    if (blockState2.isAir() || blockState2.getMaterial() == Material.LEAVES) {
                        this.setBlockState(worldAccess, blockPos2, blockState);
                    }
                }
            }
        }
    }

    float getTreeShape(float f, int i) {
        if (i < f * 0.3F) {
            return -1.0F;
        }

        float g = f / 2.0F;
        float h = g - i;
        float j = MathHelper.sqrt(g * g - h * h);
        if (h == 0.0F) {
            j = g;
        } else if (Math.abs(h) >= g) {
            return 0.0F;
        }

        return j * 0.5F;
    }

    float getClusterShape(int i) {
        if (i < 0 || i >= 5) {
            return -1.0F;
        } else {
            return i != 0 && i != 4 ? 3.0F : 2.0F;
        }
    }

    void placeFoliageCluster(WorldAccess worldAccess, BlockPos blockPos) {
        for (int i = 0; i < 5; i++) {
            this.placeCluster(worldAccess, blockPos.up(i), this.getClusterShape(i), Blocks.OAK_LEAVES.defaultState().set(LeavesBlock.CHECK_DECAY, false));
        }
    }

    void placeBranch(WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2, Block block) {
        BlockPos blockPos3 = blockPos2.add(-blockPos.getX(), -blockPos.getY(), -blockPos.getZ());
        int i = this.max(blockPos3);
        float f = (float)blockPos3.getX() / i;
        float g = (float)blockPos3.getY() / i;
        float h = (float)blockPos3.getZ() / i;

        for (int j = 0; j <= i; j++) {
            BlockPos blockPos4 = blockPos.add(0.5F + j * f, 0.5F + j * g, 0.5F + j * h);
            Direction.Axis axis = this.getLogAxis(blockPos, blockPos4);
            this.setBlockState(worldAccess, blockPos4, block.defaultState().set(AbstractLogBlock.AXIS, axis));
        }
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

    void placeFoliage(WorldAccess worldAccess, List<LargeOakTreeFeature.BranchPos> list) {
        for (LargeOakTreeFeature.BranchPos branchPos : list) {
            this.placeFoliageCluster(worldAccess, branchPos);
        }
    }

    boolean shouldPlaceBranch(double d, int i) {
        return i >= d * 0.2;
    }

    void placeTrunk(WorldAccess worldAccess, BlockPos blockPos, int i) {
        BlockPos blockPos2 = blockPos;
        BlockPos blockPos3 = blockPos.up(i);
        Block block = Blocks.OAK_LOG;
        this.placeBranch(worldAccess, blockPos2, blockPos3, block);
    }

    void placeBranches(WorldAccess worldAccess, BlockPos blockPos, List<LargeOakTreeFeature.BranchPos> list, double d) {
        for (LargeOakTreeFeature.BranchPos branchPos : list) {
            int i = branchPos.getBaseY();
            BlockPos blockPos2 = new BlockPos(blockPos.getX(), i, blockPos.getZ());
            if (!blockPos2.equals(branchPos) && this.shouldPlaceBranch(d, i - blockPos.getY())) {
                this.placeBranch(worldAccess, blockPos2, branchPos, Blocks.OAK_LOG);
            }
        }
    }

    int tryBranch(BlockView blockView, BlockPos blockPos, BlockPos blockPos2) {
        BlockPos blockPos3 = blockPos2.add(-blockPos.getX(), -blockPos.getY(), -blockPos.getZ());
        int i = this.max(blockPos3);
        float f = (float)blockPos3.getX() / i;
        float g = (float)blockPos3.getY() / i;
        float h = (float)blockPos3.getZ() / i;
        if (i == 0) {
            return -1;
        }

        for (int j = 0; j <= i; j++) {
            BlockPos blockPos4 = blockPos.add(0.5F + j * f, 0.5F + j * g, 0.5F + j * h);
            if (!this.canReplace(blockView.getBlockState(blockPos4).getBlock())) {
                return j;
            }
        }

        return -1;
    }

    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FeatureConfiguration featureConfiguration
    ) {
        int i = 0;
        random = new Random(random.nextLong());
        if (i == 0) {
            i = 5 + random.nextInt(12);
        }

        Block block = worldAccess.getBlockState(blockPos.down()).getBlock();
        if (!Block.isDirt(block) && block != Blocks.GRASS_BLOCK && block != Blocks.FARMLAND) {
            return false;
        }

        int j = this.tryBranch(worldAccess, blockPos, blockPos.up(i - 1));
        if (j != -1) {
            i = j;
            if (j < 6) {
                return false;
            }
        }

        int k = (int)(i * 0.618);
        if (k >= i) {
            k = i - 1;
        }

        List<LargeOakTreeFeature.BranchPos> list = Lists.newArrayList();
        this.makeBranches(worldAccess, blockPos, random, i, k, list);
        this.placeFoliage(worldAccess, list);
        this.placeTrunk(worldAccess, blockPos, k);
        this.placeBranches(worldAccess, blockPos, list, i);
        return true;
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

