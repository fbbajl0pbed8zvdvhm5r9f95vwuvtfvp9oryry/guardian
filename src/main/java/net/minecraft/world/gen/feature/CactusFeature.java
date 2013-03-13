package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class CactusFeature extends Feature {
    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        for (int var6 = 0; var6 < 10; var6++) {
            int var7 = var3 + var2.nextInt(8) - var2.nextInt(8);
            int var8 = var4 + var2.nextInt(4) - var2.nextInt(4);
            int var9 = var5 + var2.nextInt(8) - var2.nextInt(8);
            if (var1.isAir(var7, var8, var9)) {
                int var10 = 1 + var2.nextInt(var2.nextInt(3) + 1);

                for (int var11 = 0; var11 < var10; var11++) {
                    if (Block.CACTUS.canStayPlaced(var1, var7, var8 + var11, var9)) {
                        var1.method_4721(var7, var8 + var11, var9, Block.CACTUS.id, 0, 2);
                    }
                }
            }
        }

        return true;
    }
}

