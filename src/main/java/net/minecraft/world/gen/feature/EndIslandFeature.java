package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class EndIslandFeature extends Feature {
    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        int i = random.nextInt(3) + 4;
        float f = i;

        for (int j = 0; f > 0.5F; j--) {
            for (int k = MathHelper.floor(-f); k <= MathHelper.ceil(f); k++) {
                for (int l = MathHelper.floor(-f); l <= MathHelper.ceil(f); l++) {
                    if (k * k + l * l <= (f + 1.0F) * (f + 1.0F)) {
                        this.setBlockState(world, blockPos.add(k, j, l), Blocks.END_STONE.defaultState());
                    }
                }
            }

            f = (float)(f - (random.nextInt(2) + 0.5));
        }

        return true;
    }
}

