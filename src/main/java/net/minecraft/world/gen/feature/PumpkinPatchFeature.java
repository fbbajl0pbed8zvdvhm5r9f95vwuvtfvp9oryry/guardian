package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.PumpkinBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;

public class PumpkinPatchFeature extends Feature {
    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        for (int var4 = 0; var4 < 64; var4++) {
            BlockPos var5 = var3.add(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
            if (var1.isAir(var5) && var1.getBlockState(var5.down()).getBlock() == Blocks.GRASS && Blocks.PUMPKIN.canBePlaced(var1, var5)) {
                var1.setBlockState(var5, Blocks.PUMPKIN.defaultState().set(PumpkinBlock.FACING, Direction__Plane.HORIZONTAL.pick(var2)), 2);
            }
        }

        return true;
    }
}

