package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.VineBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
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
                            if (!this.canReplace(var1.getBlockState(new BlockPos(var8, var6, var9)).getBlock())) {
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

            Block var19 = var1.getBlockState(var3.down()).getBlock();
            if ((var19 == Blocks.GRASS || var19 == Blocks.DIRT || var19 == Blocks.FARMLAND) && var3.getY() < 256 - var4 - 1) {
                this.placeDirt(var1, var3.down());
                byte var20 = 3;
                byte var21 = 0;

                for (int var22 = var3.getY() - var20 + var4; var22 <= var3.getY() + var4; var22++) {
                    int var10 = var22 - (var3.getY() + var4);
                    int var11 = var21 + 1 - var10 / 2;

                    for (int var12 = var3.getX() - var11; var12 <= var3.getX() + var11; var12++) {
                        int var13 = var12 - var3.getX();

                        for (int var14 = var3.getZ() - var11; var14 <= var3.getZ() + var11; var14++) {
                            int var15 = var14 - var3.getZ();
                            if (Math.abs(var13) != var11 || Math.abs(var15) != var11 || var2.nextInt(2) != 0 && var10 != 0) {
                                BlockPos var16 = new BlockPos(var12, var22, var14);
                                Block var17 = var1.getBlockState(var16).getBlock();
                                if (var17.getMaterial() == Material.AIR
                                    || var17.getMaterial() == Material.LEAVES
                                    || var17.getMaterial() == Material.REPLACEABLE_PLANT) {
                                    this.setBlockWithMetadata(var1, var16, Blocks.LEAVES, this.leavesVariant);
                                }
                            }
                        }
                    }
                }

                for (int var23 = 0; var23 < var4; var23++) {
                    Block var26 = var1.getBlockState(var3.up(var23)).getBlock();
                    if (var26.getMaterial() == Material.AIR || var26.getMaterial() == Material.LEAVES || var26.getMaterial() == Material.REPLACEABLE_PLANT) {
                        this.setBlockWithMetadata(var1, var3.up(var23), Blocks.LOG, this.logVariant);
                        if (this.placeVines && var23 > 0) {
                            if (var2.nextInt(3) > 0 && var1.isAir(var3.add(-1, var23, 0))) {
                                this.setBlockWithMetadata(var1, var3.add(-1, var23, 0), Blocks.VINE, VineBlock.EAST_METADATA);
                            }

                            if (var2.nextInt(3) > 0 && var1.isAir(var3.add(1, var23, 0))) {
                                this.setBlockWithMetadata(var1, var3.add(1, var23, 0), Blocks.VINE, VineBlock.WEST_METADATA);
                            }

                            if (var2.nextInt(3) > 0 && var1.isAir(var3.add(0, var23, -1))) {
                                this.setBlockWithMetadata(var1, var3.add(0, var23, -1), Blocks.VINE, VineBlock.SOUTH_METADATA);
                            }

                            if (var2.nextInt(3) > 0 && var1.isAir(var3.add(0, var23, 1))) {
                                this.setBlockWithMetadata(var1, var3.add(0, var23, 1), Blocks.VINE, VineBlock.NORTH_METADATA);
                            }
                        }
                    }
                }

                if (this.placeVines) {
                    for (int var24 = var3.getY() - 3 + var4; var24 <= var3.getY() + var4; var24++) {
                        int var27 = var24 - (var3.getY() + var4);
                        int var29 = 2 - var27 / 2;

                        for (int var31 = var3.getX() - var29; var31 <= var3.getX() + var29; var31++) {
                            for (int var33 = var3.getZ() - var29; var33 <= var3.getZ() + var29; var33++) {
                                BlockPos var34 = new BlockPos(var31, var24, var33);
                                if (var1.getBlockState(var34).getBlock().getMaterial() == Material.LEAVES) {
                                    BlockPos var35 = var34.west();
                                    BlockPos var36 = var34.east();
                                    BlockPos var37 = var34.north();
                                    BlockPos var18 = var34.south();
                                    if (var2.nextInt(4) == 0 && var1.getBlockState(var35).getBlock().getMaterial() == Material.AIR) {
                                        this.placeVines(var1, var35, VineBlock.EAST_METADATA);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.getBlockState(var36).getBlock().getMaterial() == Material.AIR) {
                                        this.placeVines(var1, var36, VineBlock.WEST_METADATA);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.getBlockState(var37).getBlock().getMaterial() == Material.AIR) {
                                        this.placeVines(var1, var37, VineBlock.SOUTH_METADATA);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.getBlockState(var18).getBlock().getMaterial() == Material.AIR) {
                                        this.placeVines(var1, var18, VineBlock.NORTH_METADATA);
                                    }
                                }
                            }
                        }
                    }

                    if (var2.nextInt(5) == 0 && var4 > 5) {
                        for (int var25 = 0; var25 < 2; var25++) {
                            for (int var28 = 0; var28 < 4; var28++) {
                                if (var2.nextInt(4 - var25) == 0) {
                                    int var30 = var2.nextInt(3);
                                    Direction var32 = Direction.byIdHorizontal(var28).getOpposite();
                                    this.setBlockWithMetadata(
                                        var1,
                                        var3.add(var32.getOffsetX(), var4 - 5 + var25, var32.getOffsetZ()),
                                        Blocks.COCOA,
                                        var30 << 2 | Direction.byIdHorizontal(var28).getIdHorizontal()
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

    private void placeVines(World var1, BlockPos var2, int var3) {
        this.setBlockWithMetadata(var1, var2, Blocks.VINE, var3);
        int var4 = 4;

        for (BlockPos var5 = var2.down(); var1.getBlockState(var5).getBlock().getMaterial() == Material.AIR && var4 > 0; var4--) {
            this.setBlockWithMetadata(var1, var5, Blocks.VINE, var3);
            var5 = var5.down();
        }
    }
}

