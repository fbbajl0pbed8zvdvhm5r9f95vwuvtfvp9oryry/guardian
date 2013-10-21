package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class LargeOakTreeFeature extends AbstractTreeFeature {
    static final byte[] MINOR_AXES = new byte[]{2, 0, 0, 1, 2, 1};
    Random random = new Random();
    World world;
    int[] origin = new int[]{0, 0, 0};
    int height;
    int trunkHeight;
    double trunkScale = 0.618;
    double branchDensity = 1.0;
    double branchSlope = 0.381;
    double branchLengthScale = 1.0;
    double foliageDensity = 1.0;
    int trunkWidth = 1;
    int maxTrunkHeight = 12;
    int foliageClusterHeight = 4;
    int[][] branches;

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

        int[][] var2 = new int[var1 * this.height][4];
        int var3 = this.origin[1] + this.height - this.foliageClusterHeight;
        int var4 = 1;
        int var5 = this.origin[1] + this.trunkHeight;
        int var6 = var3 - this.origin[1];
        var2[0][0] = this.origin[0];
        var2[0][1] = var3;
        var2[0][2] = this.origin[2];
        var2[0][3] = var5;
        var3--;

        while (var6 >= 0) {
            int var7 = 0;
            float var8 = this.getTreeShape(var6);
            if (var8 < 0.0F) {
                var3--;
                var6--;
            } else {
                double var9 = 0.5;

                while (var7 < var1) {
                    double var11 = this.branchLengthScale * (var8 * (this.random.nextFloat() + 0.328));
                    double var13 = this.random.nextFloat() * 2.0 * 3.14159;
                    int var15 = MathHelper.floor(var11 * Math.sin(var13) + this.origin[0] + var9);
                    int var16 = MathHelper.floor(var11 * Math.cos(var13) + this.origin[2] + var9);
                    int[] var17 = new int[]{var15, var3, var16};
                    int[] var18 = new int[]{var15, var3 + this.foliageClusterHeight, var16};
                    if (this.tryBranch(var17, var18) == -1) {
                        int[] var19 = new int[]{this.origin[0], this.origin[1], this.origin[2]};
                        double var20 = Math.sqrt(Math.pow(Math.abs(this.origin[0] - var17[0]), 2.0) + Math.pow(Math.abs(this.origin[2] - var17[2]), 2.0));
                        double var22 = var20 * this.branchSlope;
                        if (var17[1] - var22 > var5) {
                            var19[1] = var5;
                        } else {
                            var19[1] = (int)(var17[1] - var22);
                        }

                        if (this.tryBranch(var19, var17) == -1) {
                            var2[var4][0] = var15;
                            var2[var4][1] = var3;
                            var2[var4][2] = var16;
                            var2[var4][3] = var19[1];
                            var4++;
                        }
                    }

                    var7++;
                }

                var3--;
                var6--;
            }
        }

        this.branches = new int[var4][4];
        System.arraycopy(var2, 0, this.branches, 0, var4);
    }

    void placeCluster(int var1, int var2, int var3, float var4, byte var5, Block var6) {
        int var7 = (int)(var4 + 0.618);
        byte var8 = MINOR_AXES[var5];
        byte var9 = MINOR_AXES[var5 + 3];
        int[] var10 = new int[]{var1, var2, var3};
        int[] var11 = new int[]{0, 0, 0};
        int var12 = -var7;
        int var13 = -var7;

        for (var11[var5] = var10[var5]; var12 <= var7; var12++) {
            var11[var8] = var10[var8] + var12;
            var13 = -var7;

            while (var13 <= var7) {
                double var15 = Math.pow(Math.abs(var12) + 0.5, 2.0) + Math.pow(Math.abs(var13) + 0.5, 2.0);
                if (var15 > var4 * var4) {
                    var13++;
                } else {
                    var11[var9] = var10[var9] + var13;
                    Block var14 = this.world.getBlock(var11[0], var11[1], var11[2]);
                    if (var14.getMaterial() != Material.AIR && var14.getMaterial() != Material.LEAVES) {
                        var13++;
                    } else {
                        this.setBlockWithMetadata(this.world, var11[0], var11[1], var11[2], var6, 0);
                        var13++;
                    }
                }
            }
        }
    }

    float getTreeShape(int var1) {
        if (var1 < this.height * 0.3) {
            return -1.618F;
        }

        float var2 = this.height / 2.0F;
        float var3 = this.height / 2.0F - var1;
        float var4;
        if (var3 == 0.0F) {
            var4 = var2;
        } else if (Math.abs(var3) >= var2) {
            var4 = 0.0F;
        } else {
            var4 = (float)Math.sqrt(Math.pow(Math.abs(var2), 2.0) - Math.pow(Math.abs(var3), 2.0));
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

    void placeFoliageCluster(int var1, int var2, int var3) {
        int var4 = var2;

        for (int var5 = var2 + this.foliageClusterHeight; var4 < var5; var4++) {
            float var6 = this.getClusterShape(var4 - var2);
            this.placeCluster(var1, var4, var3, var6, (byte)1, Blocks.LEAVES);
        }
    }

    void placeBranch(int[] var1, int[] var2, Block var3) {
        int[] var4 = new int[]{0, 0, 0};
        byte var5 = 0;
        byte var6 = 0;

        while (var5 < 3) {
            var4[var5] = var2[var5] - var1[var5];
            if (Math.abs(var4[var5]) > Math.abs(var4[var6])) {
                var6 = var5;
            }

            var5++;
        }

        if (var4[var6] != 0) {
            byte var7 = MINOR_AXES[var6];
            byte var8 = MINOR_AXES[var6 + 3];
            byte var9;
            if (var4[var6] > 0) {
                var9 = 1;
            } else {
                var9 = -1;
            }

            double var10 = (double)var4[var7] / var4[var6];
            double var12 = (double)var4[var8] / var4[var6];
            int[] var14 = new int[]{0, 0, 0};
            byte var15 = 0;

            for (int var16 = var4[var6] + var9; var15 != var16; var15 += var9) {
                var14[var6] = MathHelper.floor(var1[var6] + var15 + 0.5);
                var14[var7] = MathHelper.floor(var1[var7] + var15 * var10 + 0.5);
                var14[var8] = MathHelper.floor(var1[var8] + var15 * var12 + 0.5);
                byte var17 = 0;
                int var18 = Math.abs(var14[0] - var1[0]);
                int var19 = Math.abs(var14[2] - var1[2]);
                int var20 = Math.max(var18, var19);
                if (var20 > 0) {
                    if (var18 == var20) {
                        var17 = 4;
                    } else if (var19 == var20) {
                        var17 = 8;
                    }
                }

                this.setBlockWithMetadata(this.world, var14[0], var14[1], var14[2], var3, var17);
            }
        }
    }

    void placeFoliage() {
        int var1 = 0;

        for (int var2 = this.branches.length; var1 < var2; var1++) {
            int var3 = this.branches[var1][0];
            int var4 = this.branches[var1][1];
            int var5 = this.branches[var1][2];
            this.placeFoliageCluster(var3, var4, var5);
        }
    }

    boolean shouldPlaceBranch(int var1) {
        return !(var1 < this.height * 0.2);
    }

    void placeTrunk() {
        int var1 = this.origin[0];
        int var2 = this.origin[1];
        int var3 = this.origin[1] + this.trunkHeight;
        int var4 = this.origin[2];
        int[] var5 = new int[]{var1, var2, var4};
        int[] var6 = new int[]{var1, var3, var4};
        this.placeBranch(var5, var6, Blocks.LOG);
        if (this.trunkWidth == 2) {
            var5[0]++;
            var6[0]++;
            this.placeBranch(var5, var6, Blocks.LOG);
            var5[2]++;
            var6[2]++;
            this.placeBranch(var5, var6, Blocks.LOG);
            var5[0] += -1;
            var6[0] += -1;
            this.placeBranch(var5, var6, Blocks.LOG);
        }
    }

    void placeBranches() {
        int var1 = 0;
        int var2 = this.branches.length;
        int[] var3 = new int[]{this.origin[0], this.origin[1], this.origin[2]};

        while (var1 < var2) {
            int[] var4 = this.branches[var1];
            int[] var5 = new int[]{var4[0], var4[1], var4[2]};
            var3[1] = var4[3];
            int var6 = var3[1] - this.origin[1];
            if (this.shouldPlaceBranch(var6)) {
                this.placeBranch(var3, var5, Blocks.LOG);
            }

            var1++;
        }
    }

    int tryBranch(int[] var1, int[] var2) {
        int[] var3 = new int[]{0, 0, 0};
        byte var4 = 0;
        byte var5 = 0;

        while (var4 < 3) {
            var3[var4] = var2[var4] - var1[var4];
            if (Math.abs(var3[var4]) > Math.abs(var3[var5])) {
                var5 = var4;
            }

            var4++;
        }

        if (var3[var5] == 0) {
            return -1;
        }

        byte var6 = MINOR_AXES[var5];
        byte var7 = MINOR_AXES[var5 + 3];
        byte var8;
        if (var3[var5] > 0) {
            var8 = 1;
        } else {
            var8 = -1;
        }

        double var9 = (double)var3[var6] / var3[var5];
        double var11 = (double)var3[var7] / var3[var5];
        int[] var13 = new int[]{0, 0, 0};
        byte var14 = 0;

        int var15;
        for (var15 = var3[var5] + var8; var14 != var15; var14 += var8) {
            var13[var5] = var1[var5] + var14;
            var13[var6] = MathHelper.floor(var1[var6] + var14 * var9);
            var13[var7] = MathHelper.floor(var1[var7] + var14 * var11);
            Block var16 = this.world.getBlock(var13[0], var13[1], var13[2]);
            if (!this.canReplace(var16)) {
                break;
            }
        }

        return var14 == var15 ? -1 : Math.abs(var14);
    }

    boolean canPlace() {
        int[] var1 = new int[]{this.origin[0], this.origin[1], this.origin[2]};
        int[] var2 = new int[]{this.origin[0], this.origin[1] + this.height - 1, this.origin[2]};
        Block var3 = this.world.getBlock(this.origin[0], this.origin[1] - 1, this.origin[2]);
        if (var3 != Blocks.DIRT && var3 != Blocks.GRASS && var3 != Blocks.FARMLAND) {
            return false;
        }

        int var4 = this.tryBranch(var1, var2);
        if (var4 == -1) {
            return true;
        }

        if (var4 < 6) {
            return false;
        }

        this.height = var4;
        return true;
    }

    @Override
    public void prepare(double var1, double var3, double var5) {
        this.maxTrunkHeight = (int)(var1 * 12.0);
        if (var1 > 0.5) {
            this.foliageClusterHeight = 5;
        }

        this.branchLengthScale = var3;
        this.foliageDensity = var5;
    }

    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        this.world = var1;
        long var6 = var2.nextLong();
        this.random.setSeed(var6);
        this.origin[0] = var3;
        this.origin[1] = var4;
        this.origin[2] = var5;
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
}

