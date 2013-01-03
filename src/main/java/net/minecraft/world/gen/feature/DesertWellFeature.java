package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class DesertWellFeature extends Feature {
    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        while (var1.isAir(var3, var4, var5) && var4 > 2) {
            var4--;
        }

        int var6 = var1.getBlock(var3, var4, var5);
        if (var6 != Block.SAND.id) {
            return false;
        }

        for (int var7 = -2; var7 <= 2; var7++) {
            for (int var8 = -2; var8 <= 2; var8++) {
                if (var1.isAir(var3 + var7, var4 - 1, var5 + var8) && var1.isAir(var3 + var7, var4 - 2, var5 + var8)) {
                    return false;
                }
            }
        }

        for (int var10 = -1; var10 <= 0; var10++) {
            for (int var14 = -2; var14 <= 2; var14++) {
                for (int var9 = -2; var9 <= 2; var9++) {
                    var1.setBlockWithMetadata(var3 + var14, var4 + var10, var5 + var9, Block.SANDSTONE.id, 0, 4);
                }
            }
        }

        var1.setBlockWithMetadata(var3, var4, var5, Block.FLOWING_WATER.id, 0, 4);
        var1.setBlockWithMetadata(var3 - 1, var4, var5, Block.FLOWING_WATER.id, 0, 4);
        var1.setBlockWithMetadata(var3 + 1, var4, var5, Block.FLOWING_WATER.id, 0, 4);
        var1.setBlockWithMetadata(var3, var4, var5 - 1, Block.FLOWING_WATER.id, 0, 4);
        var1.setBlockWithMetadata(var3, var4, var5 + 1, Block.FLOWING_WATER.id, 0, 4);

        for (int var11 = -2; var11 <= 2; var11++) {
            for (int var15 = -2; var15 <= 2; var15++) {
                if (var11 == -2 || var11 == 2 || var15 == -2 || var15 == 2) {
                    var1.setBlockWithMetadata(var3 + var11, var4 + 1, var5 + var15, Block.SANDSTONE.id, 0, 4);
                }
            }
        }

        var1.setBlockWithMetadata(var3 + 2, var4 + 1, var5, Block.STONE_SLAB.id, 1, 4);
        var1.setBlockWithMetadata(var3 - 2, var4 + 1, var5, Block.STONE_SLAB.id, 1, 4);
        var1.setBlockWithMetadata(var3, var4 + 1, var5 + 2, Block.STONE_SLAB.id, 1, 4);
        var1.setBlockWithMetadata(var3, var4 + 1, var5 - 2, Block.STONE_SLAB.id, 1, 4);

        for (int var12 = -1; var12 <= 1; var12++) {
            for (int var16 = -1; var16 <= 1; var16++) {
                if (var12 == 0 && var16 == 0) {
                    var1.setBlockWithMetadata(var3 + var12, var4 + 4, var5 + var16, Block.SANDSTONE.id, 0, 4);
                } else {
                    var1.setBlockWithMetadata(var3 + var12, var4 + 4, var5 + var16, Block.STONE_SLAB.id, 1, 4);
                }
            }
        }

        for (int var13 = 1; var13 <= 3; var13++) {
            var1.setBlockWithMetadata(var3 - 1, var4 + var13, var5 - 1, Block.SANDSTONE.id, 0, 4);
            var1.setBlockWithMetadata(var3 - 1, var4 + var13, var5 + 1, Block.SANDSTONE.id, 0, 4);
            var1.setBlockWithMetadata(var3 + 1, var4 + var13, var5 - 1, Block.SANDSTONE.id, 0, 4);
            var1.setBlockWithMetadata(var3 + 1, var4 + var13, var5 + 1, Block.SANDSTONE.id, 0, 4);
        }

        return true;
    }
}

