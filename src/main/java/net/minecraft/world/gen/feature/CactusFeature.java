package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CactusFeature extends Feature {
    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        for (int var4 = 0; var4 < 10; var4++) {
            int var5 = var3.getX() + var2.nextInt(8) - var2.nextInt(8);
            int var6 = var3.getY() + var2.nextInt(4) - var2.nextInt(4);
            int var7 = var3.getZ() + var2.nextInt(8) - var2.nextInt(8);
            if (var1.isAir(new BlockPos(var5, var6, var7))) {
                int var8 = 1 + var2.nextInt(var2.nextInt(3) + 1);

                for (int var9 = 0; var9 < var8; var9++) {
                    if (Blocks.CACTUS.canSurvive(var1, new BlockPos(var5, var6, var7))) {
                        var1.setBlockWithMetadata(new BlockPos(var5, var6 + var9, var7), Blocks.CACTUS, 0, 2);
                    }
                }
            }
        }

        return true;
    }
}

