package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;

public class TreeFeature extends AbstractTreeFeature {
    private final int baseHeight;
    private final boolean placeVines;
    private final int logVariant;
    private final int leavesVariant;

    public TreeFeature(boolean var1) {
        this(var1, 4, 0, 0, false);
    }

    public TreeFeature(boolean var1, int var2, int var3, int var4, boolean var5) {
        super(var1);
        this.baseHeight = var2;
        this.logVariant = var3;
        this.leavesVariant = var4;
        this.placeVines = var5;
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        int var4 = var2.nextInt(3) + this.baseHeight;
        boolean var5 = true;
        if (var3.getY() >= 1 && var3.getY() + var4 + 1 <= 256) {
            for (int var6 = var3.getY(); var6 <= var3.getY() + 1 + var4; var6++) {
                byte var7 = 1;
                if (var6 == var3.getY()) {
                    var7 = 0;
                }

                if (var6 >= var3.getY() + 1 + var4 - 2) {
                    var7 = 2;
                }

                for (int var8 = var3.getX() - var7; var8 <= var3.getX() + var7 && var5; var8++) {
                    for (int var9 = var3.getZ() - var7; var9 <= var3.getZ() + var7 && var5; var9++) {
                        if (var6 >= 0 && var6 < 256) {
                            Block var10 = var1.getBlock(new BlockPos(var8, var6, var9));
                            if (!this.canReplace(var10)) {
                                var5 = false;
                            }
                        } else {
                            var5 = false;
                        }
                    }
                }
            }

            if (!var5) {
                return false;
            }

            Block var17 = var1.getBlock(new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ()));
            if ((var17 == Blocks.GRASS || var17 == Blocks.DIRT || var17 == Blocks.FARMLAND) && var3.getY() < 256 - var4 - 1) {
                this.setBlock(var1, new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ()), Blocks.DIRT);
                byte var18 = 3;
                byte var19 = 0;

                for (int var20 = var3.getY() - var18 + var4; var20 <= var3.getY() + var4; var20++) {
                    int var24 = var20 - (var3.getY() + var4);
                    int var11 = var19 + 1 - var24 / 2;

                    for (int var12 = var3.getX() - var11; var12 <= var3.getX() + var11; var12++) {
                        int var13 = var12 - var3.getX();

                        for (int var14 = var3.getZ() - var11; var14 <= var3.getZ() + var11; var14++) {
                            int var15 = var14 - var3.getZ();
                            if (Math.abs(var13) != var11 || Math.abs(var15) != var11 || var2.nextInt(2) != 0 && var24 != 0) {
                                Block var16 = var1.getBlock(new BlockPos(var12, var20, var14));
                                if (var16.getMaterial() == Material.AIR || var16.getMaterial() == Material.LEAVES) {
                                    this.setBlockWithMetadata(var1, new BlockPos(var12, var20, var14), Blocks.LEAVES, this.leavesVariant);
                                }
                            }
                        }
                    }
                }

                for (int var21 = 0; var21 < var4; var21++) {
                    Block var25 = var1.getBlock(new BlockPos(var3.getX(), var3.getY() + var21, var3.getZ()));
                    if (var25.getMaterial() == Material.AIR || var25.getMaterial() == Material.LEAVES) {
                        this.setBlockWithMetadata(var1, new BlockPos(var3.getX(), var3.getY() + var21, var3.getZ()), Blocks.LOG, this.logVariant);
                        if (this.placeVines && var21 > 0) {
                            if (var2.nextInt(3) > 0 && var1.isAir(new BlockPos(var3.getX() - 1, var3.getY() + var21, var3.getZ()))) {
                                this.setBlockWithMetadata(var1, new BlockPos(var3.getX() - 1, var3.getY() + var21, var3.getZ()), Blocks.VINE, 8);
                            }

                            if (var2.nextInt(3) > 0 && var1.isAir(new BlockPos(var3.getX() + 1, var3.getY() + var21, var3.getZ()))) {
                                this.setBlockWithMetadata(var1, new BlockPos(var3.getX() + 1, var3.getY() + var21, var3.getZ()), Blocks.VINE, 2);
                            }

                            if (var2.nextInt(3) > 0 && var1.isAir(new BlockPos(var3.getX(), var3.getY() + var21, var3.getZ() - 1))) {
                                this.setBlockWithMetadata(var1, new BlockPos(var3.getX(), var3.getY() + var21, var3.getZ() - 1), Blocks.VINE, 1);
                            }

                            if (var2.nextInt(3) > 0 && var1.isAir(new BlockPos(var3.getX(), var3.getY() + var21, var3.getZ() + 1))) {
                                this.setBlockWithMetadata(var1, new BlockPos(var3.getX(), var3.getY() + var21, var3.getZ() + 1), Blocks.VINE, 4);
                            }
                        }
                    }
                }

                if (this.placeVines) {
                    for (int var22 = var3.getY() - 3 + var4; var22 <= var3.getY() + var4; var22++) {
                        int var26 = var22 - (var3.getY() + var4);
                        int var28 = 2 - var26 / 2;

                        for (int var30 = var3.getX() - var28; var30 <= var3.getX() + var28; var30++) {
                            for (int var31 = var3.getZ() - var28; var31 <= var3.getZ() + var28; var31++) {
                                if (var1.getBlock(new BlockPos(var30, var22, var31)).getMaterial() == Material.LEAVES) {
                                    if (var2.nextInt(4) == 0 && var1.getBlock(new BlockPos(var30 - 1, var22, var31)).getMaterial() == Material.AIR) {
                                        this.placeVines(var1, var30 - 1, var22, var31, 8);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.getBlock(new BlockPos(var30 + 1, var22, var31)).getMaterial() == Material.AIR) {
                                        this.placeVines(var1, var30 + 1, var22, var31, 2);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.getBlock(new BlockPos(var30, var22, var31 - 1)).getMaterial() == Material.AIR) {
                                        this.placeVines(var1, var30, var22, var31 - 1, 1);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.getBlock(new BlockPos(var30, var22, var31 + 1)).getMaterial() == Material.AIR) {
                                        this.placeVines(var1, var30, var22, var31 + 1, 4);
                                    }
                                }
                            }
                        }
                    }

                    if (var2.nextInt(5) == 0 && var4 > 5) {
                        for (int var23 = 0; var23 < 2; var23++) {
                            for (int var27 = 0; var27 < 4; var27++) {
                                if (var2.nextInt(4 - var23) == 0) {
                                    int var29 = var2.nextInt(3);
                                    this.setBlockWithMetadata(
                                        var1,
                                        new BlockPos(
                                            var3.getX() + Facings.X_OFFSET[Facings.OPPOSITE[var27]],
                                            var3.getY() + var4 - 5 + var23,
                                            var3.getZ() + Facings.Z_OFFSET[Facings.OPPOSITE[var27]]
                                        ),
                                        Blocks.COCOA,
                                        var29 << 2 | var27
                                    );
                                }
                            }
                        }
                    }
                }

                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private void placeVines(World var1, int var2, int var3, int var4, int var5) {
        this.setBlockWithMetadata(var1, new BlockPos(var2, var3, var4), Blocks.VINE, var5);

        for (int var6 = 4; var1.getBlock(new BlockPos(var2, --var3, var4)).getMaterial() == Material.AIR && var6 > 0; var6--) {
            this.setBlockWithMetadata(var1, new BlockPos(var2, var3, var4), Blocks.VINE, var5);
        }
    }
}

