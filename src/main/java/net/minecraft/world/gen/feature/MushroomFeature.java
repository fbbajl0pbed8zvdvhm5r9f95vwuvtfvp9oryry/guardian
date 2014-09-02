package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.PlantBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MushroomFeature extends Feature {
    private PlantBlock block;

    public MushroomFeature(PlantBlock var1) {
        this.block = var1;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
        for (int var4 = 0; var4 < 64; var4++) {
            BlockPos var5 = var3.add(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
            if (var1.isAir(var5) && (!var1.dimension.hasNoSkylight() || var5.getY() < 255) && this.block.canPlantAt(var1, var5, this.block.getDefaultState())) {
                var1.setBlockState(var5, this.block.getDefaultState(), 2);
            }
        }

        return true;
    }
}

