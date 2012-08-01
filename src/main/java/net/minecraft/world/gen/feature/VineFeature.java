package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.Directions;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;

public class VineFeature extends Feature {
    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = var3;
        int var7 = var5;

        while (var4 < 128) {
            if (var1.isAir(var3, var4, var5)) {
                for (int var8 = 2; var8 <= 5; var8++) {
                    if (Block.VINE.canBePlaced(var1, var3, var4, var5, var8)) {
                        var1.setBlockWithMetadataQuietly(var3, var4, var5, Block.VINE.id, 1 << Facings.FROM_DIR[Directions.OPPOSITE[var8]]);
                        break;
                    }
                }
            } else {
                var3 = var6 + var2.nextInt(4) - var2.nextInt(4);
                var5 = var7 + var2.nextInt(4) - var2.nextInt(4);
            }

            var4++;
        }

        return true;
    }
}

