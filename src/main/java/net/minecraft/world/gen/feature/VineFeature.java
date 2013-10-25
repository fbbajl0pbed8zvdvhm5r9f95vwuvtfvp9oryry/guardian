package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.class_830;
import net.minecraft.util.math.Axis;
import net.minecraft.world.World;

public class VineFeature extends Feature {
    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = var3;
        int var7 = var5;

        while (var4 < 128) {
            if (var1.isAir(var3, var4, var5)) {
                for (int var8 = 2; var8 <= 5; var8++) {
                    if (Blocks.VINE.method_428(var1, var3, var4, var5, var8)) {
                        var1.setBlock(var3, var4, var5, Blocks.VINE, 1 << Axis.DIRECTION_TO_AXIS[class_830.field_3061[var8]], 2);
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

