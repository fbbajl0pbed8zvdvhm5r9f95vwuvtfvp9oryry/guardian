package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.world.World;

public class DoublePlantFeature extends Feature {
    private int variant;

    public void setVariant(int var1) {
        this.variant = var1;
    }

    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        boolean var6 = false;

        for (int var7 = 0; var7 < 64; var7++) {
            int var8 = var3 + var2.nextInt(8) - var2.nextInt(8);
            int var9 = var4 + var2.nextInt(4) - var2.nextInt(4);
            int var10 = var5 + var2.nextInt(8) - var2.nextInt(8);
            if (var1.isAir(var8, var9, var10) && (!var1.dimension.noSky || var9 < 254) && Blocks.DOUBLE_PLANT.canBePlaced(var1, var8, var9, var10)) {
                Blocks.DOUBLE_PLANT.place(var1, var8, var9, var10, this.variant, 2);
                var6 = true;
            }
        }

        return var6;
    }
}

