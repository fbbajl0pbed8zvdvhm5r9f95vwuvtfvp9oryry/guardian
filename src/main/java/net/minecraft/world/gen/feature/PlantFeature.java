package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class PlantFeature extends Feature {
    private Block flower;
    private int variant;

    public PlantFeature(Block var1) {
        this.flower = var1;
    }

    public void set(Block var1, int var2) {
        this.flower = var1;
        this.variant = var2;
    }

    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        for (int var6 = 0; var6 < 64; var6++) {
            int var7 = var3 + var2.nextInt(8) - var2.nextInt(8);
            int var8 = var4 + var2.nextInt(4) - var2.nextInt(4);
            int var9 = var5 + var2.nextInt(8) - var2.nextInt(8);
            if (var1.isAir(var7, var8, var9) && (!var1.dimension.noSky || var8 < 255) && this.flower.canSurvive(var1, var7, var8, var9)) {
                var1.setBlockWithMetadata(var7, var8, var9, this.flower, this.variant, 2);
            }
        }

        return true;
    }
}

