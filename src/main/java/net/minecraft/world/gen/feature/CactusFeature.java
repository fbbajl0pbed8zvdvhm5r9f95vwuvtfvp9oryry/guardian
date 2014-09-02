package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CactusFeature extends Feature {
    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
        for (int var4 = 0; var4 < 10; var4++) {
            BlockPos var5 = var3.add(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
            if (var1.isAir(var5)) {
                int var6 = 1 + var2.nextInt(var2.nextInt(3) + 1);

                for (int var7 = 0; var7 < var6; var7++) {
                    if (Blocks.CACTUS.canPlaceCactusAt(var1, var5)) {
                        var1.setBlockState(var5.up(var7), Blocks.CACTUS.getDefaultState(), 2);
                    }
                }
            }
        }

        return true;
    }
}

