package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class GiantTreeFeature extends AbstractTreeFeature {
    protected final int baseHeight;
    protected final int logVariant;
    protected final int leavesVariant;
    protected int bonusHeight;

    public GiantTreeFeature(boolean var1, int var2, int var3, int var4, int var5) {
        super(var1);
        this.baseHeight = var2;
        this.bonusHeight = var3;
        this.logVariant = var4;
        this.leavesVariant = var5;
    }

    protected int getRandomHeight(Random var1) {
        int var2 = var1.nextInt(3) + this.baseHeight;
        if (this.bonusHeight > 1) {
            var2 += var1.nextInt(this.bonusHeight);
        }

        return var2;
    }

    private boolean canGrow(World var1, BlockPos var2, int var3) {
        boolean var4 = true;
        if (var2.getY() >= 1 && var2.getY() + var3 + 1 <= 256) {
            for (int var5 = 0; var5 <= 1 + var3; var5++) {
                byte var6 = 2;
                if (var5 == 0) {
                    var6 = 1;
                } else if (var5 >= 1 + var3 - 2) {
                    var6 = 2;
                }

                for (int var7 = -var6; var7 <= var6 && var4; var7++) {
                    for (int var8 = -var6; var8 <= var6 && var4; var8++) {
                        if (var2.getY() + var5 < 0 || var2.getY() + var5 >= 256 || !this.canReplace(var1.getBlockState(var2.add(var7, var5, var8)).getBlock())) {
                            var4 = false;
                        }
                    }
                }
            }

            return var4;
        } else {
            return false;
        }
    }

    private boolean checkAndPlaceDirtUnderneath(BlockPos var1, World var2) {
        BlockPos var3 = var1.down();
        Block var4 = var2.getBlockState(var3).getBlock();
        if ((var4 == Blocks.GRASS || var4 == Blocks.DIRT) && var1.getY() >= 2) {
            var2.setBlockState(var3, Blocks.DIRT.defaultState(), 2);
            var2.setBlockState(var3.east(), Blocks.DIRT.defaultState(), 2);
            var2.setBlockState(var3.south(), Blocks.DIRT.defaultState(), 2);
            var2.setBlockState(var3.south().east(), Blocks.DIRT.defaultState(), 2);
            return true;
        } else {
            return false;
        }
    }

    protected boolean canGrow(World var1, Random var2, BlockPos var3, int var4) {
        return this.canGrow(var1, var3, var4) && this.checkAndPlaceDirtUnderneath(var3, var1);
    }

    protected void placeLeavesRingStrict(World var1, BlockPos var2, int var3) {
        int var4 = var3 * var3;

        for (int var5 = -var3; var5 <= var3 + 1; var5++) {
            for (int var6 = -var3; var6 <= var3 + 1; var6++) {
                int var7 = var5 - 1;
                int var8 = var6 - 1;
                if (var5 * var5 + var6 * var6 <= var4
                    || var7 * var7 + var8 * var8 <= var4
                    || var5 * var5 + var8 * var8 <= var4
                    || var7 * var7 + var6 * var6 <= var4) {
                    BlockPos var9 = var2.add(var5, 0, var6);
                    Material var10 = var1.getBlockState(var9).getBlock().getMaterial();
                    if (var10 == Material.AIR || var10 == Material.LEAVES) {
                        this.setBlockWithMetadata(var1, var9, Blocks.LEAVES, this.leavesVariant);
                    }
                }
            }
        }
    }

    protected void placeLeavesRing(World var1, BlockPos var2, int var3) {
        int var4 = var3 * var3;

        for (int var5 = -var3; var5 <= var3; var5++) {
            for (int var6 = -var3; var6 <= var3; var6++) {
                if (var5 * var5 + var6 * var6 <= var4) {
                    BlockPos var7 = var2.add(var5, 0, var6);
                    Material var8 = var1.getBlockState(var7).getBlock().getMaterial();
                    if (var8 == Material.AIR || var8 == Material.LEAVES) {
                        this.setBlockWithMetadata(var1, var7, Blocks.LEAVES, this.leavesVariant);
                    }
                }
            }
        }
    }
}

