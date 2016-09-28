package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class FlowerFeature extends Feature {
    private FlowerBlock flower;
    private BlockState state;

    public FlowerFeature(FlowerBlock flowerBlock, FlowerBlock.Type type) {
        this.set(flowerBlock, type);
    }

    public void set(FlowerBlock flowerBlock, FlowerBlock.Type type) {
        this.flower = flowerBlock;
        this.state = flowerBlock.defaultState().set(flowerBlock.getTypeProperty(), type);
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        for (int i = 0; i < 64; i++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            if (world.isAir(blockPos2) && (!world.dimension.hasCeiling() || blockPos2.getY() < 255) && this.flower.canSurvive(world, blockPos2, this.state)) {
                world.setBlockState(blockPos2, this.state, 2);
            }
        }

        return true;
    }
}

