package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.PlantBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PlantFeature extends Feature {
    private final PlantBlock plant;

    public PlantFeature(PlantBlock plantBlock) {
        this.plant = plantBlock;
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        for (int i = 0; i < 64; i++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            if (world.isAir(blockPos2)
                && (!world.dimension.hasCeiling() || blockPos2.getY() < 255)
                && this.plant.canSurvive(world, blockPos2, this.plant.defaultState())) {
                world.setBlockState(blockPos2, this.plant.defaultState(), 2);
            }
        }

        return true;
    }
}

