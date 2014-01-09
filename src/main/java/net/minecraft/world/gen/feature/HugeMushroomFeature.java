package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class HugeMushroomFeature extends Feature {
    private int variant = -1;

    public HugeMushroomFeature(int var1) {
        super(true);
        this.variant = var1;
    }

    public HugeMushroomFeature() {
        super(false);
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        int var4 = var2.nextInt(2);
        if (this.variant >= 0) {
            var4 = this.variant;
        }

        int var5 = var2.nextInt(3) + 4;
        boolean var6 = true;
        if (var3.getY() >= 1 && var3.getY() + var5 + 1 < 256) {
            for (int var7 = var3.getY(); var7 <= var3.getY() + 1 + var5; var7++) {
                byte var8 = 3;
                if (var7 <= var3.getY() + 3) {
                    var8 = 0;
                }

                for (int var9 = var3.getX() - var8; var9 <= var3.getX() + var8 && var6; var9++) {
                    for (int var10 = var3.getZ() - var8; var10 <= var3.getZ() + var8 && var6; var10++) {
                        if (var7 >= 0 && var7 < 256) {
                            Block var11 = var1.getBlock(new BlockPos(var9, var7, var10));
                            if (var11.getMaterial() != Material.AIR && var11.getMaterial() != Material.LEAVES) {
                                var6 = false;
                            }
                        } else {
                            var6 = false;
                        }
                    }
                }
            }

            if (!var6) {
                return false;
            }

            Block var14 = var1.getBlock(new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ()));
            if (var14 != Blocks.DIRT && var14 != Blocks.GRASS && var14 != Blocks.MYCELIUM) {
                return false;
            }

            int var15 = var3.getY() + var5;
            if (var4 == 1) {
                var15 = var3.getY() + var5 - 3;
            }

            for (int var16 = var15; var16 <= var3.getY() + var5; var16++) {
                int var18 = 1;
                if (var16 < var3.getY() + var5) {
                    var18++;
                }

                if (var4 == 0) {
                    var18 = 3;
                }

                for (int var20 = var3.getX() - var18; var20 <= var3.getX() + var18; var20++) {
                    for (int var12 = var3.getZ() - var18; var12 <= var3.getZ() + var18; var12++) {
                        int var13 = 5;
                        if (var20 == var3.getX() - var18) {
                            var13--;
                        }

                        if (var20 == var3.getX() + var18) {
                            var13++;
                        }

                        if (var12 == var3.getZ() - var18) {
                            var13 -= 3;
                        }

                        if (var12 == var3.getZ() + var18) {
                            var13 += 3;
                        }

                        if (var4 == 0 || var16 < var3.getY() + var5) {
                            if ((var20 == var3.getX() - var18 || var20 == var3.getX() + var18)
                                && (var12 == var3.getZ() - var18 || var12 == var3.getZ() + var18)) {
                                continue;
                            }

                            if (var20 == var3.getX() - (var18 - 1) && var12 == var3.getZ() - var18) {
                                var13 = 1;
                            }

                            if (var20 == var3.getX() - var18 && var12 == var3.getZ() - (var18 - 1)) {
                                var13 = 1;
                            }

                            if (var20 == var3.getX() + (var18 - 1) && var12 == var3.getZ() - var18) {
                                var13 = 3;
                            }

                            if (var20 == var3.getX() + var18 && var12 == var3.getZ() - (var18 - 1)) {
                                var13 = 3;
                            }

                            if (var20 == var3.getX() - (var18 - 1) && var12 == var3.getZ() + var18) {
                                var13 = 7;
                            }

                            if (var20 == var3.getX() - var18 && var12 == var3.getZ() + (var18 - 1)) {
                                var13 = 7;
                            }

                            if (var20 == var3.getX() + (var18 - 1) && var12 == var3.getZ() + var18) {
                                var13 = 9;
                            }

                            if (var20 == var3.getX() + var18 && var12 == var3.getZ() + (var18 - 1)) {
                                var13 = 9;
                            }
                        }

                        if (var13 == 5 && var16 < var3.getY() + var5) {
                            var13 = 0;
                        }

                        if ((var13 != 0 || var3.getY() >= var3.getY() + var5 - 1) && !var1.getBlock(new BlockPos(var20, var16, var12)).isOpaque()) {
                            this.setBlockWithMetadata(
                                var1, new BlockPos(var20, var16, var12), Block.byId(Block.getId(Blocks.BROWN_MUSHROOM_BLOCK) + var4), var13
                            );
                        }
                    }
                }
            }

            for (int var17 = 0; var17 < var5; var17++) {
                Block var19 = var1.getBlock(new BlockPos(var3.getX(), var3.getY() + var17, var3.getZ()));
                if (!var19.isOpaque()) {
                    this.setBlockWithMetadata(
                        var1, new BlockPos(var3.getX(), var3.getY() + var17, var3.getZ()), Block.byId(Block.getId(Blocks.BROWN_MUSHROOM_BLOCK) + var4), 10
                    );
                }
            }

            return true;
        } else {
            return false;
        }
    }
}

