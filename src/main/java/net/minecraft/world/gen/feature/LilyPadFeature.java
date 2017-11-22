package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class LilyPadFeature extends Feature {
    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        BlockState blockState = Blocks.LILY_PAD.defaultState();

        for (int i = 0; i < 10; i++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            if (world.isAir(blockPos2) && blockState.getOutlineShape(world, blockPos2)) {
                world.setBlockState(blockPos2, blockState, 2);
            }
        }

        return true;
    }
}

