package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class TallPlantFeature extends Feature {
    private int plant;
    private int variant;

    public TallPlantFeature(int var1, int var2) {
        this.plant = var1;
        this.variant = var2;
    }

    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = 0;

        while (((var6 = var1.getBlock(var3, var4, var5)) == 0 || var6 == Block.LEAVES.id) && var4 > 0) {
            var4--;
        }

        for (int var7 = 0; var7 < 128; var7++) {
            int var8 = var3 + var2.nextInt(8) - var2.nextInt(8);
            int var9 = var4 + var2.nextInt(4) - var2.nextInt(4);
            int var10 = var5 + var2.nextInt(8) - var2.nextInt(8);
            if (var1.isAir(var8, var9, var10) && Block.BY_ID[this.plant].canSurvive(var1, var8, var9, var10)) {
                var1.setBlockWithMetadataQuietly(var8, var9, var10, this.plant, this.variant);
            }
        }

        return true;
    }
}

