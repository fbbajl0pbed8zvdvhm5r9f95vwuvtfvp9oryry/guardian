package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class BigTreeFeature extends FoliageFeature {
    static final byte[] field_4862 = new byte[]{2, 0, 0, 1, 2, 1};
    Random field_4863 = new Random();
    World world;
    int[] field_4865 = new int[]{0, 0, 0};
    int maxHeight;
    int height;
    double heightModifier = 0.618;
    double field_4869 = 1.0;
    double branchAngle = 0.381;
    double leafSizeModifier = 1.0;
    double leafHeightModifier = 1.0;
    int trunkSize = 1;
    int heightLimit = 12;
    int leafRadius = 4;
    int[][] field_4876;

    public BigTreeFeature(boolean var1) {
        super(var1);
    }

    void addBlockCoords() {
        this.height = (int)(this.maxHeight * this.heightModifier);
        if (this.height >= this.maxHeight) {
            this.height = this.maxHeight - 1;
        }

        int var1 = (int)(1.382 + Math.pow(this.leafHeightModifier * this.maxHeight / 13.0, 2.0));
        if (var1 < 1) {
            var1 = 1;
        }

        int[][] var2 = new int[var1 * this.maxHeight][4];
        int var3 = this.field_4865[1] + this.maxHeight - this.leafRadius;
        int var4 = 1;
        int var5 = this.field_4865[1] + this.height;
        int var6 = var3 - this.field_4865[1];
        var2[0][0] = this.field_4865[0];
        var2[0][1] = var3;
        var2[0][2] = this.field_4865[2];
        var2[0][3] = var5;
        var3--;

        while (var6 >= 0) {
            int var7 = 0;
            float var8 = this.getLeafSizeAtHeight(var6);
            if (var8 < 0.0F) {
                var3--;
                var6--;
            } else {
                double var9 = 0.5;

                while (var7 < var1) {
                    double var11 = this.leafSizeModifier * (var8 * (this.field_4863.nextFloat() + 0.328));
                    double var13 = this.field_4863.nextFloat() * 2.0 * 3.14159;
                    int var15 = MathHelper.floor(var11 * Math.sin(var13) + this.field_4865[0] + var9);
                    int var16 = MathHelper.floor(var11 * Math.cos(var13) + this.field_4865[2] + var9);
                    int[] var17 = new int[]{var15, var3, var16};
                    int[] var18 = new int[]{var15, var3 + this.leafRadius, var16};
                    if (this.method_4017(var17, var18) == -1) {
                        int[] var19 = new int[]{this.field_4865[0], this.field_4865[1], this.field_4865[2]};
                        double var20 = Math.sqrt(
                            Math.pow(Math.abs(this.field_4865[0] - var17[0]), 2.0) + Math.pow(Math.abs(this.field_4865[2] - var17[2]), 2.0)
                        );
                        double var22 = var20 * this.branchAngle;
                        if (var17[1] - var22 > var5) {
                            var19[1] = var5;
                        } else {
                            var19[1] = (int)(var17[1] - var22);
                        }

                        if (this.method_4017(var19, var17) == -1) {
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

        this.field_4876 = new int[var4][4];
        System.arraycopy(var2, 0, this.field_4876, 0, var4);
    }

    void method_4016(int var1, int var2, int var3, float var4, byte var5, Block var6) {
        int var7 = (int)(var4 + 0.618);
        byte var8 = field_4862[var5];
        byte var9 = field_4862[var5 + 3];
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
                    if (var14.getMaterial() != Material.AIR && var14.getMaterial() != Material.FOLIAGE) {
                        var13++;
                    } else {
                        this.method_4027(this.world, var11[0], var11[1], var11[2], var6, 0);
                        var13++;
                    }
                }
            }
        }
    }

    float getLeafSizeAtHeight(int var1) {
        if (var1 < this.maxHeight * 0.3) {
            return -1.618F;
        }

        float var2 = this.maxHeight / 2.0F;
        float var3 = this.maxHeight / 2.0F - var1;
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

    float getLeafRadius(int var1) {
        if (var1 < 0 || var1 >= this.leafRadius) {
            return -1.0F;
        } else {
            return var1 != 0 && var1 != this.leafRadius - 1 ? 3.0F : 2.0F;
        }
    }

    void method_4015(int var1, int var2, int var3) {
        int var4 = var2;

        for (int var5 = var2 + this.leafRadius; var4 < var5; var4++) {
            float var6 = this.getLeafRadius(var4 - var2);
            this.method_4016(var1, var4, var3, var6, (byte)1, Blocks.LEAVES);
        }
    }

    void method_4018(int[] var1, int[] var2, Block var3) {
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
            byte var7 = field_4862[var6];
            byte var8 = field_4862[var6 + 3];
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

                this.method_4027(this.world, var14[0], var14[1], var14[2], var3, var17);
            }
        }
    }

    void generateLeaves() {
        int var1 = 0;

        for (int var2 = this.field_4876.length; var1 < var2; var1++) {
            int var3 = this.field_4876[var1][0];
            int var4 = this.field_4876[var1][1];
            int var5 = this.field_4876[var1][2];
            this.method_4015(var3, var4, var5);
        }
    }

    boolean moreLogsRequired(int var1) {
        return !(var1 < this.maxHeight * 0.2);
    }

    void generateTrunk() {
        int var1 = this.field_4865[0];
        int var2 = this.field_4865[1];
        int var3 = this.field_4865[1] + this.height;
        int var4 = this.field_4865[2];
        int[] var5 = new int[]{var1, var2, var4};
        int[] var6 = new int[]{var1, var3, var4};
        this.method_4018(var5, var6, Blocks.LOG);
        if (this.trunkSize == 2) {
            var5[0]++;
            var6[0]++;
            this.method_4018(var5, var6, Blocks.LOG);
            var5[2]++;
            var6[2]++;
            this.method_4018(var5, var6, Blocks.LOG);
            var5[0] += -1;
            var6[0] += -1;
            this.method_4018(var5, var6, Blocks.LOG);
        }
    }

    void method_4023() {
        int var1 = 0;
        int var2 = this.field_4876.length;
        int[] var3 = new int[]{this.field_4865[0], this.field_4865[1], this.field_4865[2]};

        while (var1 < var2) {
            int[] var4 = this.field_4876[var1];
            int[] var5 = new int[]{var4[0], var4[1], var4[2]};
            var3[1] = var4[3];
            int var6 = var3[1] - this.field_4865[1];
            if (this.moreLogsRequired(var6)) {
                this.method_4018(var3, var5, Blocks.LOG);
            }

            var1++;
        }
    }

    int method_4017(int[] var1, int[] var2) {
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

        byte var6 = field_4862[var5];
        byte var7 = field_4862[var5 + 3];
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
            if (!this.isBlockReplaceable(var16)) {
                break;
            }
        }

        return var14 == var15 ? -1 : Math.abs(var14);
    }

    boolean canGenerate() {
        int[] var1 = new int[]{this.field_4865[0], this.field_4865[1], this.field_4865[2]};
        int[] var2 = new int[]{this.field_4865[0], this.field_4865[1] + this.maxHeight - 1, this.field_4865[2]};
        Block var3 = this.world.getBlock(this.field_4865[0], this.field_4865[1] - 1, this.field_4865[2]);
        if (var3 != Blocks.DIRT && var3 != Blocks.GRASS && var3 != Blocks.FARMLAND) {
            return false;
        }

        int var4 = this.method_4017(var1, var2);
        if (var4 == -1) {
            return true;
        }

        if (var4 < 6) {
            return false;
        }

        this.maxHeight = var4;
        return true;
    }

    @Override
    public void method_4025(double var1, double var3, double var5) {
        this.heightLimit = (int)(var1 * 12.0);
        if (var1 > 0.5) {
            this.leafRadius = 5;
        }

        this.leafSizeModifier = var3;
        this.leafHeightModifier = var5;
    }

    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        this.world = var1;
        long var6 = var2.nextLong();
        this.field_4863.setSeed(var6);
        this.field_4865[0] = var3;
        this.field_4865[1] = var4;
        this.field_4865[2] = var5;
        if (this.maxHeight == 0) {
            this.maxHeight = 5 + this.field_4863.nextInt(this.heightLimit);
        }

        if (!this.canGenerate()) {
            return false;
        }

        this.addBlockCoords();
        this.generateLeaves();
        this.generateTrunk();
        this.method_4023();
        return true;
    }
}

