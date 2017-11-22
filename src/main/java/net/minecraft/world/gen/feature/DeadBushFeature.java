package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.DeadBushBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DeadBushFeature extends Feature {
    private static final DeadBushBlock DEAD_BUSH = (DeadBushBlock)Blocks.DEADBUSH;

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        for (BlockState blockState = world.getBlockState(blockPos);
            (blockState.isAir() || blockState.getMaterial() == Material.LEAVES) && blockPos.getY() > 0;
            blockState = world.getBlockState(blockPos)
        ) {
            blockPos = blockPos.down();
        }

        BlockState blockState2 = DEAD_BUSH.defaultState();

        for (int i = 0; i < 4; i++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            if (world.isAir(blockPos2) && blockState2.getOutlineShape(world, blockPos2)) {
                world.setBlockState(blockPos2, blockState2, 2);
            }
        }

        return true;
    }
}

