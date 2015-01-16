package net.minecraft.world.gen.feature;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.AbstractLogBlock;
import net.minecraft.block.AbstractLogBlock__LogAxis;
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
    List branches;

    public LargeOakTreeFeature(boolean var1) {
        super(var1);
    }

    void makeBranches() {
        this.trunkHeight = (int)(this.height * this.trunkScale);
        if (this.trunkHeight >= this.height) {
            this.trunkHeight = this.height - 1;
        }

        int var1 = (int)(1.382 + Math.pow(this.foliageDensity * this.height / 13.0, 2.0));
        if (var1 < 1) {
            var1 = 1;
        }

        int var2 = this.origin.getY() + this.trunkHeight;
        int var3 = this.height - this.foliageClusterHeight;
        this.branches = Lists.newArrayList();
        this.branches.add(new LargeOakTreeFeature__BranchPos(this.origin.up(var3), var2));

        for (; var3 >= 0; var3--) {
            float var4 = this.getTreeShape(var3);
            if (!(var4 < 0.0F)) {
                for (int var5 = 0; var5 < var1; var5++) {
                    double var6 = this.branchLengthScale * var4 * (this.random.nextFloat() + 0.328);
                    double var8 = this.random.nextFloat() * 2.0F * Math.PI;
                    double var10 = var6 * Math.sin(var8) + 0.5;
                    double var12 = var6 * Math.cos(var8) + 0.5;
                    BlockPos var14 = this.origin.add(var10, var3 - 1, var12);
                    BlockPos var15 = var14.up(this.foliageClusterHeight);
                    if (this.tryBranch(var14, var15) == -1) {
                        int var16 = this.origin.getX() - var14.getX();
                        int var17 = this.origin.getZ() - var14.getZ();
                        double var18 = var14.getY() - Math.sqrt(var16 * var16 + var17 * var17) * this.branchSlope;
                        int var20 = var18 > var2 ? var2 : (int)var18;
                        BlockPos var21 = new BlockPos(this.origin.getX(), var20, this.origin.getZ());
                        if (this.tryBranch(var21, var14) == -1) {
                            this.branches.add(new LargeOakTreeFeature__BranchPos(var14, var21.getY()));
                        }
                    }
                }
            }
        }
    }

    void placeCluster(BlockPos var1, float var2, BlockState var3) {
        int var4 = (int)(var2 + 0.618);

        for (int var5 = -var4; var5 <= var4; var5++) {
            for (int var6 = -var4; var6 <= var4; var6++) {
                if (Math.pow(Math.abs(var5) + 0.5, 2.0) + Math.pow(Math.abs(var6) + 0.5, 2.0) <= var2 * var2) {
                    BlockPos var7 = var1.add(var5, 0, var6);
                    Material var8 = this.world.getBlockState(var7).getBlock().getMaterial();
                    if (var8 == Material.AIR || var8 == Material.LEAVES) {
                        this.setBlockState(this.world, var7, var3);
                    }
                }
            }
        }
    }

    float getTreeShape(int var1) {
        if (var1 < this.height * 0.3F) {
            return -1.0F;
        }

        float var2 = this.height / 2.0F;
        float var3 = var2 - var1;
        float var4 = MathHelper.sqrt(var2 * var2 - var3 * var3);
        if (var3 == 0.0F) {
            var4 = var2;
        } else if (Math.abs(var3) >= var2) {
            return 0.0F;
        }

        return var4 * 0.5F;
    }

    float getClusterShape(int var1) {
        if (var1 < 0 || var1 >= this.foliageClusterHeight) {
            return -1.0F;
        } else {
            return var1 != 0 && var1 != this.foliageClusterHeight - 1 ? 3.0F : 2.0F;
        }
    }

    void placeFoliageCluster(BlockPos var1) {
        for (int var2 = 0; var2 < this.foliageClusterHeight; var2++) {
            this.placeCluster(var1.up(var2), this.getClusterShape(var2), Blocks.LEAVES.defaultState());
        }
    }

    void placeBranch(BlockPos var1, BlockPos var2, Block var3) {
        BlockPos var4 = var2.add(-var1.getX(), -var1.getY(), -var1.getZ());
        int var5 = this.max(var4);
        float var6 = (float)var4.getX() / var5;
        float var7 = (float)var4.getY() / var5;
        float var8 = (float)var4.getZ() / var5;

        for (int var9 = 0; var9 <= var5; var9++) {
            BlockPos var10 = var1.add(0.5F + var9 * var6, 0.5F + var9 * var7, 0.5F + var9 * var8);
            AbstractLogBlock__LogAxis var11 = this.getLogAxis(var1, var10);
            this.setBlockState(this.world, var10, var3.defaultState().set(AbstractLogBlock.LOG_AXIS, var11));
        }
    }

    private int max(BlockPos var1) {
        int var2 = MathHelper.abs(var1.getX());
        int var3 = MathHelper.abs(var1.getY());
        int var4 = MathHelper.abs(var1.getZ());
        if (var4 > var2 && var4 > var3) {
            return var4;
        } else {
            return var3 > var2 ? var3 : var2;
        }
    }

    private AbstractLogBlock__LogAxis getLogAxis(BlockPos var1, BlockPos var2) {
        AbstractLogBlock__LogAxis var3 = AbstractLogBlock__LogAxis.Y;
        int var4 = Math.abs(var2.getX() - var1.getX());
        int var5 = Math.abs(var2.getZ() - var1.getZ());
        int var6 = Math.max(var4, var5);
        if (var6 > 0) {
            if (var4 == var6) {
                var3 = AbstractLogBlock__LogAxis.X;
            } else if (var5 == var6) {
                var3 = AbstractLogBlock__LogAxis.Z;
            }
        }

        return var3;
    }

    void placeFoliage() {
        for (LargeOakTreeFeature__BranchPos var2 : this.branches) {
            this.placeFoliageCluster(var2);
        }
    }

    boolean shouldPlaceBranch(int var1) {
        return var1 >= this.height * 0.2;
    }

    void placeTrunk() {
        BlockPos var1 = this.origin;
        BlockPos var2 = this.origin.up(this.trunkHeight);
        Block var3 = Blocks.LOG;
        this.placeBranch(var1, var2, var3);
        if (this.trunkWidth == 2) {
            this.placeBranch(var1.east(), var2.east(), var3);
            this.placeBranch(var1.east().south(), var2.east().south(), var3);
            this.placeBranch(var1.south(), var2.south(), var3);
        }
    }

    void placeBranches() {
        for (LargeOakTreeFeature__BranchPos var2 : this.branches) {
            int var3 = var2.getBaseY();
            BlockPos var4 = new BlockPos(this.origin.getX(), var3, this.origin.getZ());
            if (!var4.equals(var2) && this.shouldPlaceBranch(var3 - this.origin.getY())) {
                this.placeBranch(var4, var2, Blocks.LOG);
            }
        }
    }

    int tryBranch(BlockPos var1, BlockPos var2) {
        BlockPos var3 = var2.add(-var1.getX(), -var1.getY(), -var1.getZ());
        int var4 = this.max(var3);
        float var5 = (float)var3.getX() / var4;
        float var6 = (float)var3.getY() / var4;
        float var7 = (float)var3.getZ() / var4;
        if (var4 == 0) {
            return -1;
        }

        for (int var8 = 0; var8 <= var4; var8++) {
            BlockPos var9 = var1.add(0.5F + var8 * var5, 0.5F + var8 * var6, 0.5F + var8 * var7);
            if (!this.canReplace(this.world.getBlockState(var9).getBlock())) {
                return var8;
            }
        }

        return -1;
    }

    @Override
    public void prepare() {
        this.foliageClusterHeight = 5;
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        this.world = var1;
        this.origin = var3;
        this.random = new Random(var2.nextLong());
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
        Block var1 = this.world.getBlockState(this.origin.down()).getBlock();
        if (var1 != Blocks.DIRT && var1 != Blocks.GRASS && var1 != Blocks.FARMLAND) {
            return false;
        }

        int var2 = this.tryBranch(this.origin, this.origin.up(this.height - 1));
        if (var2 == -1) {
            return true;
        }

        if (var2 < 6) {
            return false;
        }

        this.height = var2;
        return true;
    }
}

