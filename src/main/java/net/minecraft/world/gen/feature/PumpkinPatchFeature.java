package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PumpkinPatchFeature extends Feature {
    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        BlockState blockState = Blocks.PUMPKIN.defaultState();

        for (int i = 0; i < 64; i++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            if (world.isAir(blockPos2) && world.getBlockState(blockPos2.down()).getBlock() == Blocks.GRASS_BLOCK) {
                world.setBlockState(blockPos2, blockState, 2);
            }
        }

        return true;
    }
}

