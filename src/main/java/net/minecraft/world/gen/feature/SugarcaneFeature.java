package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SugarcaneFeature extends Feature {
    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        for (int var4 = 0; var4 < 20; var4++) {
            int var5 = var3.getX() + var2.nextInt(4) - var2.nextInt(4);
            int var6 = var3.getY();
            int var7 = var3.getZ() + var2.nextInt(4) - var2.nextInt(4);
            if (var1.isAir(new BlockPos(var5, var6, var7))
                && (
                    var1.getBlock(new BlockPos(var5 - 1, var6 - 1, var7)).getMaterial() == Material.WATER
                        || var1.getBlock(new BlockPos(var5 + 1, var6 - 1, var7)).getMaterial() == Material.WATER
                        || var1.getBlock(new BlockPos(var5, var6 - 1, var7 - 1)).getMaterial() == Material.WATER
                        || var1.getBlock(new BlockPos(var5, var6 - 1, var7 + 1)).getMaterial() == Material.WATER
                )) {
                int var8 = 2 + var2.nextInt(var2.nextInt(3) + 1);

                for (int var9 = 0; var9 < var8; var9++) {
                    if (Blocks.REEDS.canSurvive(var1, new BlockPos(var5, var6, var7))) {
                        var1.setBlockWithMetadata(new BlockPos(var5, var6 + var9, var7), Blocks.REEDS, 0, 2);
                    }
                }
            }
        }

        return true;
    }
}

