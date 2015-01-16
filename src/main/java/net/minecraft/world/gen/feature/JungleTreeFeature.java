package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.class_2202;
import net.minecraft.class_2553;
import net.minecraft.class_2560;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.Leaves1Block;
import net.minecraft.block.Log1Block;
import net.minecraft.block.VineBlock;
import net.minecraft.block.material.Material;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class JungleTreeFeature extends FoliageFeature {
    private static final BlockState LOG = Blocks.LOG.getDefaultState().with(Log1Block.VARIANT, class_2202.OAK);
    private static final BlockState LEAVES = Blocks.LEAVES.getDefaultState().with(Leaves1Block.VARIANT, class_2202.OAK);
    private final int baseHeight;
    private final boolean generateFeatures;
    private final BlockState treeLogState;
    private final BlockState treeLeafState;

    public JungleTreeFeature(boolean var1) {
        this(var1, 4, LOG, LEAVES, false);
    }

    public JungleTreeFeature(boolean var1, int var2, BlockState var3, BlockState var4, boolean var5) {
        super(var1);
        this.baseHeight = var2;
        this.treeLogState = var3;
        this.treeLeafState = var4;
        this.generateFeatures = var5;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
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

                class_2553 var8 = new class_2553();

                for (int var9 = var3.getX() - var7; var9 <= var3.getX() + var7 && var5; var9++) {
                    for (int var10 = var3.getZ() - var7; var10 <= var3.getZ() + var7 && var5; var10++) {
                        if (var6 < 0 || var6 >= 256) {
                            var5 = false;
                        } else if (!this.isBlockReplaceable(var1.getBlockState(var8.method_10512(var9, var6, var10)).getBlock())) {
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
                this.setDirt(var1, var3.down());
                byte var20 = 3;
                byte var21 = 0;

                for (int var22 = var3.getY() - var20 + var4; var22 <= var3.getY() + var4; var22++) {
                    int var26 = var22 - (var3.getY() + var4);
                    int var11 = var21 + 1 - var26 / 2;

                    for (int var12 = var3.getX() - var11; var12 <= var3.getX() + var11; var12++) {
                        int var13 = var12 - var3.getX();

                        for (int var14 = var3.getZ() - var11; var14 <= var3.getZ() + var11; var14++) {
                            int var15 = var14 - var3.getZ();
                            if (Math.abs(var13) != var11 || Math.abs(var15) != var11 || var2.nextInt(2) != 0 && var26 != 0) {
                                BlockPos var16 = new BlockPos(var12, var22, var14);
                                Block var17 = var1.getBlockState(var16).getBlock();
                                if (var17.getMaterial() == Material.AIR
                                    || var17.getMaterial() == Material.FOLIAGE
                                    || var17.getMaterial() == Material.REPLACEABLE_PLANT) {
                                    this.setBlockStateWithoutUpdatingNeighbors(var1, var16, this.treeLeafState);
                                }
                            }
                        }
                    }
                }

                for (int var23 = 0; var23 < var4; var23++) {
                    Block var27 = var1.getBlockState(var3.up(var23)).getBlock();
                    if (var27.getMaterial() == Material.AIR || var27.getMaterial() == Material.FOLIAGE || var27.getMaterial() == Material.REPLACEABLE_PLANT) {
                        this.setBlockStateWithoutUpdatingNeighbors(var1, var3.up(var23), this.treeLogState);
                        if (this.generateFeatures && var23 > 0) {
                            if (var2.nextInt(3) > 0 && var1.isAir(var3.add(-1, var23, 0))) {
                                this.setVines(var1, var3.add(-1, var23, 0), VineBlock.EAST);
                            }

                            if (var2.nextInt(3) > 0 && var1.isAir(var3.add(1, var23, 0))) {
                                this.setVines(var1, var3.add(1, var23, 0), VineBlock.WEST);
                            }

                            if (var2.nextInt(3) > 0 && var1.isAir(var3.add(0, var23, -1))) {
                                this.setVines(var1, var3.add(0, var23, -1), VineBlock.SOUTH);
                            }

                            if (var2.nextInt(3) > 0 && var1.isAir(var3.add(0, var23, 1))) {
                                this.setVines(var1, var3.add(0, var23, 1), VineBlock.NORTH);
                            }
                        }
                    }
                }

                if (this.generateFeatures) {
                    for (int var24 = var3.getY() - 3 + var4; var24 <= var3.getY() + var4; var24++) {
                        int var28 = var24 - (var3.getY() + var4);
                        int var30 = 2 - var28 / 2;
                        class_2553 var32 = new class_2553();

                        for (int var34 = var3.getX() - var30; var34 <= var3.getX() + var30; var34++) {
                            for (int var35 = var3.getZ() - var30; var35 <= var3.getZ() + var30; var35++) {
                                var32.method_10512(var34, var24, var35);
                                if (var1.getBlockState(var32).getBlock().getMaterial() == Material.FOLIAGE) {
                                    BlockPos var36 = var32.west();
                                    BlockPos var37 = var32.east();
                                    BlockPos var38 = var32.north();
                                    BlockPos var18 = var32.south();
                                    if (var2.nextInt(4) == 0 && var1.getBlockState(var36).getBlock().getMaterial() == Material.AIR) {
                                        this.generateVines(var1, var36, VineBlock.EAST);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.getBlockState(var37).getBlock().getMaterial() == Material.AIR) {
                                        this.generateVines(var1, var37, VineBlock.WEST);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.getBlockState(var38).getBlock().getMaterial() == Material.AIR) {
                                        this.generateVines(var1, var38, VineBlock.SOUTH);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.getBlockState(var18).getBlock().getMaterial() == Material.AIR) {
                                        this.generateVines(var1, var18, VineBlock.NORTH);
                                    }
                                }
                            }
                        }
                    }

                    if (var2.nextInt(5) == 0 && var4 > 5) {
                        for (int var25 = 0; var25 < 2; var25++) {
                            for (Direction var31 : class_2560.HORIZONTAL) {
                                if (var2.nextInt(4 - var25) == 0) {
                                    Direction var33 = var31.getOpposite();
                                    this.setCocoaBeans(var1, var2.nextInt(3), var3.add(var33.getOffsetX(), var4 - 5 + var25, var33.getOffsetZ()), var31);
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

    private void setCocoaBeans(World var1, int var2, BlockPos var3, Direction var4) {
        this.setBlockStateWithoutUpdatingNeighbors(var1, var3, Blocks.COCOA.getDefaultState().with(CocoaBlock.AGE, var2).with(CocoaBlock.FACING, var4));
    }

    private void setVines(World var1, BlockPos var2, BooleanProperty var3) {
        this.setBlockStateWithoutUpdatingNeighbors(var1, var2, Blocks.VINE.getDefaultState().with(var3, true));
    }

    private void generateVines(World var1, BlockPos var2, BooleanProperty var3) {
        this.setVines(var1, var2, var3);
        int var4 = 4;

        for (BlockPos var5 = var2.down(); var1.getBlockState(var5).getBlock().getMaterial() == Material.AIR && var4 > 0; var4--) {
            this.setVines(var1, var5, var3);
            var5 = var5.down();
        }
    }
}

