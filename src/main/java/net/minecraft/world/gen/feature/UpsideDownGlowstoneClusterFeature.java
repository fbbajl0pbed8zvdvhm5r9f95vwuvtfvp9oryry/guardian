package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class UpsideDownGlowstoneClusterFeature extends Feature {
    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        if (!var1.isAir(var3)) {
            return false;
        }

        if (var1.getBlock(new BlockPos(var3.getX(), var3.getY() + 1, var3.getZ())) != Blocks.NETHERRACK) {
            return false;
        }

        var1.setBlockWithMetadata(var3, Blocks.GLOWSTONE, 0, 2);

        for (int var4 = 0; var4 < 1500; var4++) {
            int var5 = var3.getX() + var2.nextInt(8) - var2.nextInt(8);
            int var6 = var3.getY() - var2.nextInt(12);
            int var7 = var3.getZ() + var2.nextInt(8) - var2.nextInt(8);
            if (var1.getBlock(new BlockPos(var5, var6, var7)).getMaterial() == Material.AIR) {
                int var8 = 0;

                for (int var9 = 0; var9 < 6; var9++) {
                    Block var10 = null;
                    if (var9 == 0) {
                        var10 = var1.getBlock(new BlockPos(var5 - 1, var6, var7));
                    }

                    if (var9 == 1) {
                        var10 = var1.getBlock(new BlockPos(var5 + 1, var6, var7));
                    }

                    if (var9 == 2) {
                        var10 = var1.getBlock(new BlockPos(var5, var6 - 1, var7));
                    }

                    if (var9 == 3) {
                        var10 = var1.getBlock(new BlockPos(var5, var6 + 1, var7));
                    }

                    if (var9 == 4) {
                        var10 = var1.getBlock(new BlockPos(var5, var6, var7 - 1));
                    }

                    if (var9 == 5) {
                        var10 = var1.getBlock(new BlockPos(var5, var6, var7 + 1));
                    }

                    if (var10 == Blocks.GLOWSTONE) {
                        var8++;
                    }
                }

                if (var8 == 1) {
                    var1.setBlockWithMetadata(new BlockPos(var5, var6, var7), Blocks.GLOWSTONE, 0, 2);
                }
            }
        }

        return true;
    }
}

