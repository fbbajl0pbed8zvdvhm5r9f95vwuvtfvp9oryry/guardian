package net.minecraft.world.gen.carver;

import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkBlockStateStorage;

public class RavineCarver extends Carver {
    private float[] heightToHorizontalStretchFactor = new float[1024];

    protected void carveRavine(
        long var1,
        int var3,
        int var4,
        ChunkBlockStateStorage var5,
        double var6,
        double var8,
        double var10,
        float var12,
        float var13,
        float var14,
        int var15,
        int var16,
        double var17
    ) {
        Random var19 = new Random(var1);
        double var20 = var3 * 16 + 8;
        double var22 = var4 * 16 + 8;
        float var24 = 0.0F;
        float var25 = 0.0F;
        if (var16 <= 0) {
            int var26 = this.complexity * 16 - 16;
            var16 = var26 - var19.nextInt(var26 / 4);
        }

        boolean var55 = false;
        if (var15 == -1) {
            var15 = var16 / 2;
            var55 = true;
        }

        float var27 = 1.0F;

        for (int var28 = 0; var28 < 256; var28++) {
            if (var28 == 0 || var19.nextInt(3) == 0) {
                var27 = 1.0F + var19.nextFloat() * var19.nextFloat() * 1.0F;
            }

            this.heightToHorizontalStretchFactor[var28] = var27 * var27;
        }

        for (; var15 < var16; var15++) {
            double var56 = 1.5 + MathHelper.sin(var15 * (float) Math.PI / var16) * var12 * 1.0F;
            double var30 = var56 * var17;
            var56 *= var19.nextFloat() * 0.25 + 0.75;
            var30 *= var19.nextFloat() * 0.25 + 0.75;
            float var32 = MathHelper.cos(var14);
            float var33 = MathHelper.sin(var14);
            var6 += MathHelper.cos(var13) * var32;
            var8 += var33;
            var10 += MathHelper.sin(var13) * var32;
            var14 *= 0.7F;
            var14 += var25 * 0.05F;
            var13 += var24 * 0.05F;
            var25 *= 0.8F;
            var24 *= 0.5F;
            var25 += (var19.nextFloat() - var19.nextFloat()) * var19.nextFloat() * 2.0F;
            var24 += (var19.nextFloat() - var19.nextFloat()) * var19.nextFloat() * 4.0F;
            if (var55 || var19.nextInt(4) != 0) {
                double var34 = var6 - var20;
                double var36 = var10 - var22;
                double var38 = var16 - var15;
                double var40 = var12 + 2.0F + 16.0F;
                if (var34 * var34 + var36 * var36 - var38 * var38 > var40 * var40) {
                    return;
                }

                if (!(var6 < var20 - 16.0 - var56 * 2.0)
                    && !(var10 < var22 - 16.0 - var56 * 2.0)
                    && !(var6 > var20 + 16.0 + var56 * 2.0)
                    && !(var10 > var22 + 16.0 + var56 * 2.0)) {
                    int var59 = MathHelper.floor(var6 - var56) - var3 * 16 - 1;
                    int var35 = MathHelper.floor(var6 + var56) - var3 * 16 + 1;
                    int var60 = MathHelper.floor(var8 - var30) - 1;
                    int var37 = MathHelper.floor(var8 + var30) + 1;
                    int var61 = MathHelper.floor(var10 - var56) - var4 * 16 - 1;
                    int var39 = MathHelper.floor(var10 + var56) - var4 * 16 + 1;
                    if (var59 < 0) {
                        var59 = 0;
                    }

                    if (var35 > 16) {
                        var35 = 16;
                    }

                    if (var60 < 1) {
                        var60 = 1;
                    }

                    if (var37 > 248) {
                        var37 = 248;
                    }

                    if (var61 < 0) {
                        var61 = 0;
                    }

                    if (var39 > 16) {
                        var39 = 16;
                    }

                    boolean var62 = false;

                    for (int var41 = var59; !var62 && var41 < var35; var41++) {
                        for (int var42 = var61; !var62 && var42 < var39; var42++) {
                            for (int var43 = var37 + 1; !var62 && var43 >= var60 - 1; var43--) {
                                if (var43 >= 0 && var43 < 256) {
                                    BlockState var44 = var5.get(var41, var43, var42);
                                    if (var44.getBlock() == Blocks.FLOWING_WATER || var44.getBlock() == Blocks.WATER) {
                                        var62 = true;
                                    }

                                    if (var43 != var60 - 1 && var41 != var59 && var41 != var35 - 1 && var42 != var61 && var42 != var39 - 1) {
                                        var43 = var60;
                                    }
                                }
                            }
                        }
                    }

                    if (!var62) {
                        for (int var63 = var59; var63 < var35; var63++) {
                            double var64 = (var63 + var3 * 16 + 0.5 - var6) / var56;

                            for (int var65 = var61; var65 < var39; var65++) {
                                double var45 = (var65 + var4 * 16 + 0.5 - var10) / var56;
                                boolean var47 = false;
                                if (var64 * var64 + var45 * var45 < 1.0) {
                                    for (int var48 = var37; var48 > var60; var48--) {
                                        double var49 = (var48 - 1 + 0.5 - var8) / var30;
                                        if ((var64 * var64 + var45 * var45) * this.heightToHorizontalStretchFactor[var48 - 1] + var49 * var49 / 6.0 < 1.0) {
                                            BlockState var51 = var5.get(var63, var48, var65);
                                            if (var51.getBlock() == Blocks.GRASS) {
                                                var47 = true;
                                            }

                                            if (var51.getBlock() == Blocks.STONE || var51.getBlock() == Blocks.DIRT || var51.getBlock() == Blocks.GRASS) {
                                                if (var48 - 1 < 10) {
                                                    var5.set(var63, var48, var65, Blocks.FLOWING_LAVA.getDefaultState());
                                                } else {
                                                    var5.set(var63, var48, var65, Blocks.AIR.getDefaultState());
                                                    if (var47 && var5.get(var63, var48 - 1, var65).getBlock() == Blocks.DIRT) {
                                                        var5.set(
                                                            var63,
                                                            var48 - 1,
                                                            var65,
                                                            this.world.getBiome(new BlockPos(var63 + var3 * 16, 0, var65 + var4 * 16)).topBlock
                                                        );
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (var55) {
                            break;
                        }
                    }
                }
            }
        }
    }

    @Override
    protected void carve(World var1, int var2, int var3, int var4, int var5, ChunkBlockStateStorage var6) {
        if (this.random.nextInt(50) == 0) {
            double var7 = var2 * 16 + this.random.nextInt(16);
            double var9 = this.random.nextInt(this.random.nextInt(40) + 8) + 20;
            double var11 = var3 * 16 + this.random.nextInt(16);
            byte var13 = 1;

            for (int var14 = 0; var14 < var13; var14++) {
                float var15 = this.random.nextFloat() * (float) Math.PI * 2.0F;
                float var16 = (this.random.nextFloat() - 0.5F) * 2.0F / 8.0F;
                float var17 = (this.random.nextFloat() * 2.0F + this.random.nextFloat()) * 2.0F;
                this.carveRavine(this.random.nextLong(), var4, var5, var6, var7, var9, var11, var17, var15, var16, 0, 0, 3.0);
            }
        }
    }
}

