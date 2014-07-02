package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ClayPatchFeature extends Feature {
    private Block clay = Blocks.CLAY;
    private int size;

    public ClayPatchFeature(int var1) {
        this.size = var1;
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        if (var1.getBlockState(var3).getBlock().getMaterial() != Material.WATER) {
            return false;
        }

        int var4 = var2.nextInt(this.size - 2) + 2;
        byte var5 = 1;

        for (int var6 = var3.getX() - var4; var6 <= var3.getX() + var4; var6++) {
            for (int var7 = var3.getZ() - var4; var7 <= var3.getZ() + var4; var7++) {
                int var8 = var6 - var3.getX();
                int var9 = var7 - var3.getZ();
                if (var8 * var8 + var9 * var9 <= var4 * var4) {
                    for (int var10 = var3.getY() - var5; var10 <= var3.getY() + var5; var10++) {
                        BlockPos var11 = new BlockPos(var6, var10, var7);
                        Block var12 = var1.getBlockState(var11).getBlock();
                        if (var12 == Blocks.DIRT || var12 == Blocks.CLAY) {
                            var1.setBlockState(var11, this.clay.defaultState(), 2);
                        }
                    }
                }
            }
        }

        return true;
    }
}

