package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class UpsideDownGlowstoneClusterFeature extends Feature {
    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        if (!var1.isAir(var3)) {
            return false;
        }

        if (var1.getBlockState(var3.up()).getBlock() != Blocks.NETHERRACK) {
            return false;
        }

        var1.setBlockState(var3, Blocks.GLOWSTONE.defaultState(), 2);

        for (int var4 = 0; var4 < 1500; var4++) {
            BlockPos var5 = var3.add(var2.nextInt(8) - var2.nextInt(8), -var2.nextInt(12), var2.nextInt(8) - var2.nextInt(8));
            if (var1.getBlockState(var5).getBlock().getMaterial() == Material.AIR) {
                int var6 = 0;

                for (Direction var10 : Direction.values()) {
                    if (var1.getBlockState(var5.offset(var10)).getBlock() == Blocks.GLOWSTONE) {
                        var6++;
                    }

                    if (var6 > 1) {
                        break;
                    }
                }

                if (var6 == 1) {
                    var1.setBlockState(var5, Blocks.GLOWSTONE.defaultState(), 2);
                }
            }
        }

        return true;
    }
}

