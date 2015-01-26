package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.PumpkinBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class PumpkinPatchFeature extends Feature {
    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        for (int i = 0; i < 64; i++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            if (world.isAir(blockPos2) && world.getBlockState(blockPos2.down()).getBlock() == Blocks.GRASS && Blocks.PUMPKIN.canBePlaced(world, blockPos2)) {
                world.setBlockState(blockPos2, Blocks.PUMPKIN.defaultState().set(PumpkinBlock.FACING, Direction.Plane.HORIZONTAL.pick(random)), 2);
            }
        }

        return true;
    }
}

