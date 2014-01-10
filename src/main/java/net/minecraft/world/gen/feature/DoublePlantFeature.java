package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DoublePlantFeature extends Feature {
    private int variant;

    public void setVariant(int var1) {
        this.variant = var1;
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        boolean var4 = false;

        for (int var5 = 0; var5 < 64; var5++) {
            int var6 = var3.getX() + var2.nextInt(8) - var2.nextInt(8);
            int var7 = var3.getY() + var2.nextInt(4) - var2.nextInt(4);
            int var8 = var3.getZ() + var2.nextInt(8) - var2.nextInt(8);
            if (var1.isAir(new BlockPos(var6, var7, var8))
                && (!var1.dimension.hasNoSky() || var7 < 254)
                && Blocks.DOUBLE_PLANT.canBePlaced(var1, new BlockPos(var6, var7, var8))) {
                Blocks.DOUBLE_PLANT.place(var1, new BlockPos(var6, var7, var8), this.variant, 2);
                var4 = true;
            }
        }

        return var4;
    }
}

