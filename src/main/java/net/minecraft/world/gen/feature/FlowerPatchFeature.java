package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.class_2185;
import net.minecraft.block.BlockState;
import net.minecraft.block.FlowerBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class FlowerPatchFeature extends Feature {
    private FlowerBlock block;
    private BlockState state;

    public FlowerPatchFeature(FlowerBlock var1, class_2185 var2) {
        this.method_9210(var1, var2);
    }

    public void method_9210(FlowerBlock var1, class_2185 var2) {
        this.block = var1;
        this.state = var1.getDefaultState().with(var1.getFlowerProperties(), var2);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
        for (int var4 = 0; var4 < 64; var4++) {
            BlockPos var5 = var3.add(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
            if (var1.isAir(var5) && (!var1.dimension.hasNoSkylight() || var5.getY() < 255) && this.block.canPlantAt(var1, var5, this.state)) {
                var1.setBlockState(var5, this.state, 2);
            }
        }

        return true;
    }
}

