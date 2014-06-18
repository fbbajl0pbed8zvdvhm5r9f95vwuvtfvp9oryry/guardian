package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.FlowerBlock__Type;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class FlowerFeature extends Feature {
    private FlowerBlock flower;
    private BlockState state;

    public FlowerFeature(FlowerBlock var1, FlowerBlock__Type var2) {
        this.set(var1, var2);
    }

    public void set(FlowerBlock var1, FlowerBlock__Type var2) {
        this.flower = var1;
        this.state = var1.defaultState().set(var1.getTypeProperty(), var2);
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        for (int var4 = 0; var4 < 64; var4++) {
            BlockPos var5 = var3.add(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
            if (var1.isAir(var5) && (!var1.dimension.hasNoSky() || var5.getY() < 255) && this.flower.canSurvive(var1, var5, this.state)) {
                var1.setBlockState(var5, this.state, 2);
            }
        }

        return true;
    }
}

