package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.class_2184;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DoublePlantFeature extends Feature {
    private class_2184 field_10148;

    public void method_9207(class_2184 var1) {
        this.field_10148 = var1;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
        boolean var4 = false;

        for (int var5 = 0; var5 < 64; var5++) {
            BlockPos var6 = var3.add(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
            if (var1.isAir(var6) && (!var1.dimension.hasNoSkylight() || var6.getY() < 254) && Blocks.DOUBLE_PLANT.canBePlacedAtPos(var1, var6)) {
                Blocks.DOUBLE_PLANT.method_8752(var1, var6, this.field_10148, 2);
                var4 = true;
            }
        }

        return var4;
    }
}

