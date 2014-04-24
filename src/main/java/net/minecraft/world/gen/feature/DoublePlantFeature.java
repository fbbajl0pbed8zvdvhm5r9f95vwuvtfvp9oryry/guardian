package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoublePlantBlock__Variant;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DoublePlantFeature extends Feature {
    private DoublePlantBlock__Variant variant;

    public void setVariant(DoublePlantBlock__Variant var1) {
        this.variant = var1;
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        boolean var4 = false;

        for (int var5 = 0; var5 < 64; var5++) {
            BlockPos var6 = var3.add(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
            if (var1.isAir(var6) && (!var1.dimension.hasNoSky() || var6.getY() < 254) && Blocks.DOUBLE_PLANT.canBePlaced(var1, var6)) {
                Blocks.DOUBLE_PLANT.place(var1, var6, this.variant.getId(), 2);
                var4 = true;
            }
        }

        return var4;
    }
}

