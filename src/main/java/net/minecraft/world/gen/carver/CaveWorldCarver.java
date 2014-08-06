package net.minecraft.world.gen.carver;

import com.google.common.base.Objects;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.SandBlock;
import net.minecraft.block.SandBlock__Variant;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.gen.Generator;

public class CaveWorldCarver extends Generator {
    protected void carveRoom(long var1, int var3, int var4, BlockStateStorage var5, double var6, double var8, double var10) {
        this.carveTunnel(var1, var3, var4, var5, var6, var8, var10, 1.0F + this.random.nextFloat() * 6.0F, 0.0F, 0.0F, -1, -1, 0.5);
    }

    protected void carveTunnel(
        long var1,
        int var3,
        int var4,
        BlockStateStorage var5,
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
        double var19 = var3 * 16 + 8;
        double var21 = var4 * 16 + 8;
        float var23 = 0.0F;
        float var24 = 0.0F;
        Random var25 = new Random(var1);
        if (var16 <= 0) {
            int var26 = this.range * 16 - 16;
            var16 = var26 - var25.nextInt(var26 / 4);
        }

        boolean var57 = false;
        if (var15 == -1) {
            var15 = var16 / 2;
            var57 = true;
        }

        int var27 = var25.nextInt(var16 / 2) + var16 / 4;
        boolean var28 = var25.nextInt(6) == 0;

        while (var15 < var16) {
            double var29 = 1.5 + MathHelper.sin(var15 * (float) Math.PI / var16) * var12 * 1.0F;
            double var31 = var29 * var17;
            float var33 = MathHelper.cos(var14);
            float var34 = MathHelper.sin(var14);
            var6 += MathHelper.cos(var13) * var33;
            var8 += var34;
            var10 += MathHelper.sin(var13) * var33;
            if (var28) {
                var14 *= 0.92F;
            } else {
                var14 *= 0.7F;
            }

            var14 += var24 * 0.1F;
            var13 += var23 * 0.1F;
            var24 *= 0.9F;
            var23 *= 0.75F;
            var24 += (var25.nextFloat() - var25.nextFloat()) * var25.nextFloat() * 2.0F;
            var23 += (var25.nextFloat() - var25.nextFloat()) * var25.nextFloat() * 4.0F;
            if (!var57 && var15 == var27 && var12 > 1.0F && var16 > 0) {
                this.carveTunnel(
                    var25.nextLong(),
                    var3,
                    var4,
                    var5,
                    var6,
                    var8,
                    var10,
                    var25.nextFloat() * 0.5F + 0.5F,
                    var13 - (float) (Math.PI / 2),
                    var14 / 3.0F,
                    var15,
                    var16,
                    1.0
                );
                this.carveTunnel(
                    var25.nextLong(),
                    var3,
                    var4,
                    var5,
                    var6,
                    var8,
                    var10,
                    var25.nextFloat() * 0.5F + 0.5F,
                    var13 + (float) (Math.PI / 2),
                    var14 / 3.0F,
                    var15,
                    var16,
                    1.0
                );
                return;
            }

            if (var57 || var25.nextInt(4) != 0) {
                double var35 = var6 - var19;
                double var37 = var10 - var21;
                double var39 = var16 - var15;
                double var41 = var12 + 2.0F + 16.0F;
                if (var35 * var35 + var37 * var37 - var39 * var39 > var41 * var41) {
                    return;
                }

                if (!(var6 < var19 - 16.0 - var29 * 2.0)
                    && !(var10 < var21 - 16.0 - var29 * 2.0)
                    && !(var6 > var19 + 16.0 + var29 * 2.0)
                    && !(var10 > var21 + 16.0 + var29 * 2.0)) {
                    int var58 = MathHelper.floor(var6 - var29) - var3 * 16 - 1;
                    int var36 = MathHelper.floor(var6 + var29) - var3 * 16 + 1;
                    int var59 = MathHelper.floor(var8 - var31) - 1;
                    int var38 = MathHelper.floor(var8 + var31) + 1;
                    int var60 = MathHelper.floor(var10 - var29) - var4 * 16 - 1;
                    int var40 = MathHelper.floor(var10 + var29) - var4 * 16 + 1;
                    if (var58 < 0) {
                        var58 = 0;
                    }

                    if (var36 > 16) {
                        var36 = 16;
                    }

                    if (var59 < 1) {
                        var59 = 1;
                    }

                    if (var38 > 248) {
                        var38 = 248;
                    }

                    if (var60 < 0) {
                        var60 = 0;
                    }

                    if (var40 > 16) {
                        var40 = 16;
                    }

                    boolean var61 = false;

                    for (int var42 = var58; !var61 && var42 < var36; var42++) {
                        for (int var43 = var60; !var61 && var43 < var40; var43++) {
                            for (int var44 = var38 + 1; !var61 && var44 >= var59 - 1; var44--) {
                                if (var44 >= 0 && var44 < 256) {
                                    BlockState var45 = var5.get(var42, var44, var43);
                                    if (var45.getBlock() == Blocks.FLOWING_WATER || var45.getBlock() == Blocks.WATER) {
                                        var61 = true;
                                    }

                                    if (var44 != var59 - 1 && var42 != var58 && var42 != var36 - 1 && var43 != var60 && var43 != var40 - 1) {
                                        var44 = var59;
                                    }
                                }
                            }
                        }
                    }

                    if (!var61) {
                        for (int var62 = var58; var62 < var36; var62++) {
                            double var63 = (var62 + var3 * 16 + 0.5 - var6) / var29;

                            for (int var64 = var60; var64 < var40; var64++) {
                                double var46 = (var64 + var4 * 16 + 0.5 - var10) / var29;
                                boolean var48 = false;
                                if (var63 * var63 + var46 * var46 < 1.0) {
                                    for (int var49 = var38; var49 > var59; var49--) {
                                        double var50 = (var49 - 1 + 0.5 - var8) / var31;
                                        if (var50 > -0.7 && var63 * var63 + var50 * var50 + var46 * var46 < 1.0) {
                                            BlockState var52 = var5.get(var62, var49, var64);
                                            BlockState var53 = (BlockState)Objects.firstNonNull(var5.get(var62, var49 + 1, var64), Blocks.AIR.defaultState());
                                            if (var52.getBlock() == Blocks.GRASS || var52.getBlock() == Blocks.MYCELIUM) {
                                                var48 = true;
                                            }

                                            if (this.canReplace(var52, var53)) {
                                                if (var49 - 1 < 10) {
                                                    var5.set(var62, var49, var64, Blocks.LAVA.defaultState());
                                                } else {
                                                    var5.set(var62, var49, var64, Blocks.AIR.defaultState());
                                                    if (var53.getBlock() == Blocks.SAND) {
                                                        var5.set(
                                                            var62,
                                                            var49 + 1,
                                                            var64,
                                                            var53.get(SandBlock.VARIANT) == SandBlock__Variant.RED_SAND
                                                                ? Blocks.RED_SANDSTONE.defaultState()
                                                                : Blocks.SANDSTONE.defaultState()
                                                        );
                                                    }

                                                    if (var48 && var5.get(var62, var49 - 1, var64).getBlock() == Blocks.DIRT) {
                                                        var5.set(
                                                            var62,
                                                            var49 - 1,
                                                            var64,
                                                            this.world
                                                                .getBiome(new BlockPos(var62 + var3 * 16, 0, var64 + var4 * 16))
                                                                .surfaceBlock
                                                                .getBlock()
                                                                .defaultState()
                                                        );
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (var57) {
                            break;
                        }
                    }
                }
            }

            var15++;
        }
    }

    protected boolean canReplace(BlockState var1, BlockState var2) {
        if (var1.getBlock() == Blocks.STONE) {
            return true;
        } else if (var1.getBlock() == Blocks.DIRT) {
            return true;
        } else if (var1.getBlock() == Blocks.GRASS) {
            return true;
        } else if (var1.getBlock() == Blocks.HARDENED_CLAY) {
            return true;
        } else if (var1.getBlock() == Blocks.STAINED_HARDENED_CLAY) {
            return true;
        } else if (var1.getBlock() == Blocks.SANDSTONE) {
            return true;
        } else if (var1.getBlock() == Blocks.RED_SANDSTONE) {
            return true;
        } else if (var1.getBlock() == Blocks.MYCELIUM) {
            return true;
        } else {
            return var1.getBlock() == Blocks.SNOW_LAYER
                ? true
                : (var1.getBlock() == Blocks.SAND || var1.getBlock() == Blocks.GRAVEL) && var2.getBlock().getMaterial() != Material.WATER;
        }
    }

    @Override
    protected void place(World var1, int var2, int var3, int var4, int var5, BlockStateStorage var6) {
        int var7 = this.random.nextInt(this.random.nextInt(this.random.nextInt(15) + 1) + 1);
        if (this.random.nextInt(7) != 0) {
            var7 = 0;
        }

        for (int var8 = 0; var8 < var7; var8++) {
            double var9 = var2 * 16 + this.random.nextInt(16);
            double var11 = this.random.nextInt(this.random.nextInt(120) + 8);
            double var13 = var3 * 16 + this.random.nextInt(16);
            int var15 = 1;
            if (this.random.nextInt(4) == 0) {
                this.carveRoom(this.random.nextLong(), var4, var5, var6, var9, var11, var13);
                var15 += this.random.nextInt(4);
            }

            for (int var16 = 0; var16 < var15; var16++) {
                float var17 = this.random.nextFloat() * (float) Math.PI * 2.0F;
                float var18 = (this.random.nextFloat() - 0.5F) * 2.0F / 8.0F;
                float var19 = this.random.nextFloat() * 2.0F + this.random.nextFloat();
                if (this.random.nextInt(10) == 0) {
                    var19 *= this.random.nextFloat() * this.random.nextFloat() * 3.0F + 1.0F;
                }

                this.carveTunnel(this.random.nextLong(), var4, var5, var6, var9, var11, var13, var19, var17, var18, 0, 0, 1.0);
            }
        }
    }
}

