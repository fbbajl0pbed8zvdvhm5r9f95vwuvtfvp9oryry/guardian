package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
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
    public boolean place(World var1, Random var2, BlockPos var3) {
        for (int var4 = 0; var4 < 64; var4++) {
            BlockPos var5 = var3.add(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
            if (var1.isAir(var5) && (!var1.dimension.hasNoSky() || var5.getY() < 255) && this.flower.canSurvive(var1, var5)) {
                var1.setBlockWithMetadata(var5, this.flower, this.variant, 2);
            }
        }

        return true;
    }
}

