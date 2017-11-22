package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PlantFeature extends Feature {
    private final BlockState plant;

    public PlantFeature(BlockState blockState) {
        this.plant = blockState;
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        for (int i = 0; i < 64; i++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            if (world.isAir(blockPos2) && (!world.dimension.hasCeiling() || blockPos2.getY() < 255) && this.plant.getOutlineShape(world, blockPos2)) {
                world.setBlockState(blockPos2, this.plant, 2);
            }
        }

        return true;
    }
}

