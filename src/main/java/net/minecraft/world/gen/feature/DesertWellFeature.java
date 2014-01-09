package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DesertWellFeature extends Feature {
    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        while (var1.isAir(var3) && var3.getY() > 2) {
            var3 = var3.down();
        }

        if (var1.getBlock(var3) != Blocks.SAND) {
            return false;
        }

        for (int var4 = -2; var4 <= 2; var4++) {
            for (int var5 = -2; var5 <= 2; var5++) {
                if (var1.isAir(new BlockPos(var3.getX() + var4, var3.getY() - 1, var3.getZ() + var5))
                    && var1.isAir(new BlockPos(var3.getX() + var4, var3.getY() - 2, var3.getZ() + var5))) {
                    return false;
                }
            }
        }

        for (int var7 = -1; var7 <= 0; var7++) {
            for (int var11 = -2; var11 <= 2; var11++) {
                for (int var6 = -2; var6 <= 2; var6++) {
                    var1.setBlockWithMetadata(new BlockPos(var3.getX() + var11, var3.getY() + var7, var3.getZ() + var6), Blocks.SANDSTONE, 0, 2);
                }
            }
        }

        var1.setBlockWithMetadata(var3, Blocks.FLOWING_WATER, 0, 2);
        var1.setBlockWithMetadata(new BlockPos(var3.getX() - 1, var3.getY(), var3.getZ()), Blocks.FLOWING_WATER, 0, 2);
        var1.setBlockWithMetadata(new BlockPos(var3.getX() + 1, var3.getY(), var3.getZ()), Blocks.FLOWING_WATER, 0, 2);
        var1.setBlockWithMetadata(new BlockPos(var3.getX(), var3.getY(), var3.getZ() - 1), Blocks.FLOWING_WATER, 0, 2);
        var1.setBlockWithMetadata(new BlockPos(var3.getX(), var3.getY(), var3.getZ() + 1), Blocks.FLOWING_WATER, 0, 2);

        for (int var8 = -2; var8 <= 2; var8++) {
            for (int var12 = -2; var12 <= 2; var12++) {
                if (var8 == -2 || var8 == 2 || var12 == -2 || var12 == 2) {
                    var1.setBlockWithMetadata(new BlockPos(var3.getX() + var8, var3.getY() + 1, var3.getZ() + var12), Blocks.SANDSTONE, 0, 2);
                }
            }
        }

        var1.setBlockWithMetadata(new BlockPos(var3.getX() + 2, var3.getY() + 1, var3.getZ()), Blocks.STONE_SLAB, 1, 2);
        var1.setBlockWithMetadata(new BlockPos(var3.getX() - 2, var3.getY() + 1, var3.getZ()), Blocks.STONE_SLAB, 1, 2);
        var1.setBlockWithMetadata(new BlockPos(var3.getX(), var3.getY() + 1, var3.getZ() + 2), Blocks.STONE_SLAB, 1, 2);
        var1.setBlockWithMetadata(new BlockPos(var3.getX(), var3.getY() + 1, var3.getZ() - 2), Blocks.STONE_SLAB, 1, 2);

        for (int var9 = -1; var9 <= 1; var9++) {
            for (int var13 = -1; var13 <= 1; var13++) {
                if (var9 == 0 && var13 == 0) {
                    var1.setBlockWithMetadata(new BlockPos(var3.getX() + var9, var3.getY() + 4, var3.getZ() + var13), Blocks.SANDSTONE, 0, 2);
                } else {
                    var1.setBlockWithMetadata(new BlockPos(var3.getX() + var9, var3.getY() + 4, var3.getZ() + var13), Blocks.STONE_SLAB, 1, 2);
                }
            }
        }

        for (int var10 = 1; var10 <= 3; var10++) {
            var1.setBlockWithMetadata(new BlockPos(var3.getX() - 1, var3.getY() + var10, var3.getZ() - 1), Blocks.SANDSTONE, 0, 2);
            var1.setBlockWithMetadata(new BlockPos(var3.getX() - 1, var3.getY() + var10, var3.getZ() + 1), Blocks.SANDSTONE, 0, 2);
            var1.setBlockWithMetadata(new BlockPos(var3.getX() + 1, var3.getY() + var10, var3.getZ() - 1), Blocks.SANDSTONE, 0, 2);
            var1.setBlockWithMetadata(new BlockPos(var3.getX() + 1, var3.getY() + var10, var3.getZ() + 1), Blocks.SANDSTONE, 0, 2);
        }

        return true;
    }
}

