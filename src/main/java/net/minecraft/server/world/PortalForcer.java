package net.minecraft.server.world;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class PortalForcer {
    private Random random = new Random();

    public void onDimensionChanged(World var1, Entity var2) {
        if (var1.dimension.id != 1) {
            if (!this.findNetherPortal(var1, var2)) {
                this.generateNetherPortal(var1, var2);
                this.findNetherPortal(var1, var2);
            }
        } else {
            int var3 = MathHelper.floor(var2.x);
            int var4 = MathHelper.floor(var2.y) - 1;
            int var5 = MathHelper.floor(var2.z);
            byte var6 = 1;
            byte var7 = 0;

            for (int var8 = -2; var8 <= 2; var8++) {
                for (int var9 = -2; var9 <= 2; var9++) {
                    for (int var10 = -1; var10 < 3; var10++) {
                        int var11 = var3 + var9 * var6 + var8 * var7;
                        int var12 = var4 + var10;
                        int var13 = var5 + var9 * var7 - var8 * var6;
                        boolean var14 = var10 < 0;
                        var1.setBlock(var11, var12, var13, var14 ? Block.OBSIDIAN.id : 0);
                    }
                }
            }

            var2.setPositionAndAngles(var3, var4, var5, var2.yaw, 0.0F);
            var2.velocityX = var2.velocityY = var2.velocityZ = 0.0;
        }
    }

    public boolean findNetherPortal(World var1, Entity var2) {
        short var3 = 128;
        double var4 = -1.0;
        int var6 = 0;
        int var7 = 0;
        int var8 = 0;
        int var9 = MathHelper.floor(var2.x);
        int var10 = MathHelper.floor(var2.z);

        for (int var11 = var9 - var3; var11 <= var9 + var3; var11++) {
            double var12 = var11 + 0.5 - var2.x;

            for (int var14 = var10 - var3; var14 <= var10 + var3; var14++) {
                double var15 = var14 + 0.5 - var2.z;

                for (int var17 = var1.getDimensionHeight() - 1; var17 >= 0; var17--) {
                    if (var1.getBlock(var11, var17, var14) == Block.NETHER_PORTAL.id) {
                        while (var1.getBlock(var11, var17 - 1, var14) == Block.NETHER_PORTAL.id) {
                            var17--;
                        }

                        double var18 = var17 + 0.5 - var2.y;
                        double var20 = var12 * var12 + var18 * var18 + var15 * var15;
                        if (var4 < 0.0 || var20 < var4) {
                            var4 = var20;
                            var6 = var11;
                            var7 = var17;
                            var8 = var14;
                        }
                    }
                }
            }
        }

        if (var4 >= 0.0) {
            int var22 = var6;
            int var23 = var7;
            int var13 = var8;
            double var24 = var22 + 0.5;
            double var16 = var23 + 0.5;
            double var25 = var13 + 0.5;
            if (var1.getBlock(var22 - 1, var23, var13) == Block.NETHER_PORTAL.id) {
                var24 -= 0.5;
            }

            if (var1.getBlock(var22 + 1, var23, var13) == Block.NETHER_PORTAL.id) {
                var24 += 0.5;
            }

            if (var1.getBlock(var22, var23, var13 - 1) == Block.NETHER_PORTAL.id) {
                var25 -= 0.5;
            }

            if (var1.getBlock(var22, var23, var13 + 1) == Block.NETHER_PORTAL.id) {
                var25 += 0.5;
            }

            var2.setPositionAndAngles(var24, var16, var25, var2.yaw, 0.0F);
            var2.velocityX = var2.velocityY = var2.velocityZ = 0.0;
            return true;
        } else {
            return false;
        }
    }

    public boolean generateNetherPortal(World var1, Entity var2) {
        byte var3 = 16;
        double var4 = -1.0;
        int var6 = MathHelper.floor(var2.x);
        int var7 = MathHelper.floor(var2.y);
        int var8 = MathHelper.floor(var2.z);
        int var9 = var6;
        int var10 = var7;
        int var11 = var8;
        int var12 = 0;
        int var13 = this.random.nextInt(4);

        for (int var14 = var6 - var3; var14 <= var6 + var3; var14++) {
            double var15 = var14 + 0.5 - var2.x;

            for (int var17 = var8 - var3; var17 <= var8 + var3; var17++) {
                double var18 = var17 + 0.5 - var2.z;

                label299:
                for (int var20 = var1.getDimensionHeight() - 1; var20 >= 0; var20--) {
                    if (var1.isAir(var14, var20, var17)) {
                        while (var20 > 0 && var1.isAir(var14, var20 - 1, var17)) {
                            var20--;
                        }

                        for (int var21 = var13; var21 < var13 + 4; var21++) {
                            int var22 = var21 % 2;
                            int var23 = 1 - var22;
                            if (var21 % 4 >= 2) {
                                var22 = -var22;
                                var23 = -var23;
                            }

                            for (int var24 = 0; var24 < 3; var24++) {
                                for (int var25 = 0; var25 < 4; var25++) {
                                    for (int var26 = -1; var26 < 4; var26++) {
                                        int var27 = var14 + (var25 - 1) * var22 + var24 * var23;
                                        int var28 = var20 + var26;
                                        int var29 = var17 + (var25 - 1) * var23 - var24 * var22;
                                        if (var26 < 0 && !var1.getMaterial(var27, var28, var29).isSolid() || var26 >= 0 && !var1.isAir(var27, var28, var29)) {
                                            continue label299;
                                        }
                                    }
                                }
                            }

                            double var53 = var20 + 0.5 - var2.y;
                            double var63 = var15 * var15 + var53 * var53 + var18 * var18;
                            if (var4 < 0.0 || var63 < var4) {
                                var4 = var63;
                                var9 = var14;
                                var10 = var20;
                                var11 = var17;
                                var12 = var21 % 4;
                            }
                        }
                    }
                }
            }
        }

        if (var4 < 0.0) {
            for (int var30 = var6 - var3; var30 <= var6 + var3; var30++) {
                double var32 = var30 + 0.5 - var2.x;

                for (int var34 = var8 - var3; var34 <= var8 + var3; var34++) {
                    double var36 = var34 + 0.5 - var2.z;

                    label236:
                    for (int var38 = var1.getDimensionHeight() - 1; var38 >= 0; var38--) {
                        if (var1.isAir(var30, var38, var34)) {
                            while (var38 > 0 && var1.isAir(var30, var38 - 1, var34)) {
                                var38--;
                            }

                            for (int var41 = var13; var41 < var13 + 2; var41++) {
                                int var45 = var41 % 2;
                                int var49 = 1 - var45;

                                for (int var54 = 0; var54 < 4; var54++) {
                                    for (int var59 = -1; var59 < 4; var59++) {
                                        int var64 = var30 + (var54 - 1) * var45;
                                        int var68 = var38 + var59;
                                        int var69 = var34 + (var54 - 1) * var49;
                                        if (var59 < 0 && !var1.getMaterial(var64, var68, var69).isSolid() || var59 >= 0 && !var1.isAir(var64, var68, var69)) {
                                            continue label236;
                                        }
                                    }
                                }

                                double var55 = var38 + 0.5 - var2.y;
                                double var65 = var32 * var32 + var55 * var55 + var36 * var36;
                                if (var4 < 0.0 || var65 < var4) {
                                    var4 = var65;
                                    var9 = var30;
                                    var10 = var38;
                                    var11 = var34;
                                    var12 = var41 % 2;
                                }
                            }
                        }
                    }
                }
            }
        }

        int var31 = var12;
        int var33 = var9;
        int var16 = var10;
        int var35 = var11;
        int var37 = var31 % 2;
        int var19 = 1 - var37;
        if (var31 % 4 >= 2) {
            var37 = -var37;
            var19 = -var19;
        }

        if (var4 < 0.0) {
            if (var10 < 70) {
                var10 = 70;
            }

            if (var10 > var1.getDimensionHeight() - 10) {
                var10 = var1.getDimensionHeight() - 10;
            }

            var16 = var10;

            for (int var39 = -1; var39 <= 1; var39++) {
                for (int var42 = 1; var42 < 3; var42++) {
                    for (int var46 = -1; var46 < 3; var46++) {
                        int var50 = var33 + (var42 - 1) * var37 + var39 * var19;
                        int var56 = var16 + var46;
                        int var60 = var35 + (var42 - 1) * var19 - var39 * var37;
                        boolean var66 = var46 < 0;
                        var1.setBlock(var50, var56, var60, var66 ? Block.OBSIDIAN.id : 0);
                    }
                }
            }
        }

        for (int var40 = 0; var40 < 4; var40++) {
            var1.suppressNeighborChangedUpdates = true;

            for (int var43 = 0; var43 < 4; var43++) {
                for (int var47 = -1; var47 < 4; var47++) {
                    int var51 = var33 + (var43 - 1) * var37;
                    int var57 = var16 + var47;
                    int var61 = var35 + (var43 - 1) * var19;
                    boolean var67 = var43 == 0 || var43 == 3 || var47 == -1 || var47 == 3;
                    var1.setBlock(var51, var57, var61, var67 ? Block.OBSIDIAN.id : Block.NETHER_PORTAL.id);
                }
            }

            var1.suppressNeighborChangedUpdates = false;

            for (int var44 = 0; var44 < 4; var44++) {
                for (int var48 = -1; var48 < 4; var48++) {
                    int var52 = var33 + (var44 - 1) * var37;
                    int var58 = var16 + var48;
                    int var62 = var35 + (var44 - 1) * var19;
                    var1.updateNeighbors(var52, var58, var62, var1.getBlock(var52, var58, var62));
                }
            }
        }

        return true;
    }
}

