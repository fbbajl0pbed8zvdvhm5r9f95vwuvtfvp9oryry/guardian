package net.minecraft.world.gen.feature;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.AbstractLeavesBlock;
import net.minecraft.block.AbstractLogBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class LargeOakTreeFeature extends AbstractTreeFeature {
    private Random random;
    private World world;
    private BlockPos origin = BlockPos.ORIGIN;
    int height;
    int trunkHeight;
    double trunkScale = 0.618;
    double branchSlope = 0.381;
    double branchLengthScale = 1.0;
    double foliageDensity = 1.0;
    int trunkWidth = 1;
    int maxTrunkHeight = 12;
    int foliageClusterHeight = 4;
    List<LargeOakTreeFeature.BranchPos> branches;

    public LargeOakTreeFeature(boolean bl) {
        super(bl);
    }

    void makeBranches() {
        this.trunkHeight = (int)(this.height * this.trunkScale);
        if (this.trunkHeight >= this.height) {
            this.trunkHeight = this.height - 1;
        }

        int i = (int)(1.382 + Math.pow(this.foliageDensity * this.height / 13.0, 2.0));
        if (i < 1) {
            i = 1;
        }

        int j = this.origin.getY() + this.trunkHeight;
        int k = this.height - this.foliageClusterHeight;
        this.branches = Lists.newArrayList();
        this.branches.add(new LargeOakTreeFeature.BranchPos(this.origin.up(k), j));

        for (; k >= 0; k--) {
            float f = this.getTreeShape(k);
            if (!(f < 0.0F)) {
                for (int l = 0; l < i; l++) {
                    double d = this.branchLengthScale * f * (this.random.nextFloat() + 0.328);
                    double e = this.random.nextFloat() * 2.0F * Math.PI;
                    double g = d * Math.sin(e) + 0.5;
                    double h = d * Math.cos(e) + 0.5;
                    BlockPos blockPos = this.origin.add(g, k - 1, h);
                    BlockPos blockPos2 = blockPos.up(this.foliageClusterHeight);
                    if (this.tryBranch(blockPos, blockPos2) == -1) {
                        int m = this.origin.getX() - blockPos.getX();
                        int n = this.origin.getZ() - blockPos.getZ();
                        double o = blockPos.getY() - Math.sqrt(m * m + n * n) * this.branchSlope;
                        int p = o > j ? j : (int)o;
                        BlockPos blockPos3 = new BlockPos(this.origin.getX(), p, this.origin.getZ());
                        if (this.tryBranch(blockPos3, blockPos) == -1) {
                            this.branches.add(new LargeOakTreeFeature.BranchPos(blockPos, blockPos3.getY()));
                        }
                    }
                }
            }
        }
    }

    void placeCluster(BlockPos blockPos, float f, BlockState blockState) {
        int i = (int)(f + 0.618);

        for (int j = -i; j <= i; j++) {
            for (int k = -i; k <= i; k++) {
                if (Math.pow(Math.abs(j) + 0.5, 2.0) + Math.pow(Math.abs(k) + 0.5, 2.0) <= f * f) {
                    BlockPos blockPos2 = blockPos.add(j, 0, k);
                    Material material = this.world.getBlockState(blockPos2).getBlock().getMaterial();
                    if (material == Material.AIR || material == Material.LEAVES) {
                        this.setBlockState(this.world, blockPos2, blockState);
                    }
                }
            }
        }
    }

    float getTreeShape(int i) {
        if (i < this.height * 0.3F) {
            return -1.0F;
        }

        float f = this.height / 2.0F;
        float g = f - i;
        float h = MathHelper.sqrt(f * f - g * g);
        if (g == 0.0F) {
            h = f;
        } else if (Math.abs(g) >= f) {
            return 0.0F;
        }

        return h * 0.5F;
    }

    float getClusterShape(int i) {
        if (i < 0 || i >= this.foliageClusterHeight) {
            return -1.0F;
        } else {
            return i != 0 && i != this.foliageClusterHeight - 1 ? 3.0F : 2.0F;
        }
    }

    void placeFoliageCluster(BlockPos blockPos) {
        for (int i = 0; i < this.foliageClusterHeight; i++) {
            this.placeCluster(blockPos.up(i), this.getClusterShape(i), Blocks.LEAVES.defaultState().set(AbstractLeavesBlock.CHECK_DECAY, false));
        }
    }

    void placeBranch(BlockPos blockPos, BlockPos blockPos2, Block block) {
        BlockPos blockPos3 = blockPos2.add(-blockPos.getX(), -blockPos.getY(), -blockPos.getZ());
        int i = this.max(blockPos3);
        float f = (float)blockPos3.getX() / i;
        float g = (float)blockPos3.getY() / i;
        float h = (float)blockPos3.getZ() / i;

        for (int j = 0; j <= i; j++) {
            BlockPos blockPos4 = blockPos.add(0.5F + j * f, 0.5F + j * g, 0.5F + j * h);
            AbstractLogBlock.LogAxis logAxis = this.getLogAxis(blockPos, blockPos4);
            this.setBlockState(this.world, blockPos4, block.defaultState().set(AbstractLogBlock.LOG_AXIS, logAxis));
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

    private AbstractLogBlock.LogAxis getLogAxis(BlockPos blockPos, BlockPos blockPos2) {
        AbstractLogBlock.LogAxis logAxis = AbstractLogBlock.LogAxis.Y;
        int i = Math.abs(blockPos2.getX() - blockPos.getX());
        int j = Math.abs(blockPos2.getZ() - blockPos.getZ());
        int k = Math.max(i, j);
        if (k > 0) {
            if (i == k) {
                logAxis = AbstractLogBlock.LogAxis.X;
            } else if (j == k) {
                logAxis = AbstractLogBlock.LogAxis.Z;
            }
        }

        return logAxis;
    }

    void placeFoliage() {
        for (LargeOakTreeFeature.BranchPos branchPos : this.branches) {
            this.placeFoliageCluster(branchPos);
        }
    }

    boolean shouldPlaceBranch(int i) {
        return i >= this.height * 0.2;
    }

    void placeTrunk() {
        BlockPos blockPos = this.origin;
        BlockPos blockPos2 = this.origin.up(this.trunkHeight);
        Block block = Blocks.LOG;
        this.placeBranch(blockPos, blockPos2, block);
        if (this.trunkWidth == 2) {
            this.placeBranch(blockPos.east(), blockPos2.east(), block);
            this.placeBranch(blockPos.east().south(), blockPos2.east().south(), block);
            this.placeBranch(blockPos.south(), blockPos2.south(), block);
        }
    }

    void placeBranches() {
        for (LargeOakTreeFeature.BranchPos branchPos : this.branches) {
            int i = branchPos.getBaseY();
            BlockPos blockPos = new BlockPos(this.origin.getX(), i, this.origin.getZ());
            if (!blockPos.equals(branchPos) && this.shouldPlaceBranch(i - this.origin.getY())) {
                this.placeBranch(blockPos, branchPos, Blocks.LOG);
            }
        }
    }

    int tryBranch(BlockPos blockPos, BlockPos blockPos2) {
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
            if (!this.canReplace(this.world.getBlockState(blockPos4).getBlock())) {
                return j;
            }
        }

        return -1;
    }

    @Override
    public void prepare() {
        this.foliageClusterHeight = 5;
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        this.world = world;
        this.origin = blockPos;
        this.random = new Random(random.nextLong());
        if (this.height == 0) {
            this.height = 5 + this.random.nextInt(this.maxTrunkHeight);
        }

        if (!this.canPlace()) {
            return false;
        }

        this.makeBranches();
        this.placeFoliage();
        this.placeTrunk();
        this.placeBranches();
        return true;
    }

    private boolean canPlace() {
        Block block = this.world.getBlockState(this.origin.down()).getBlock();
        if (block != Blocks.DIRT && block != Blocks.GRASS && block != Blocks.FARMLAND) {
            return false;
        }

        int i = this.tryBranch(this.origin, this.origin.up(this.height - 1));
        if (i == -1) {
            return true;
        }

        if (i < 6) {
            return false;
        }

        this.height = i;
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

