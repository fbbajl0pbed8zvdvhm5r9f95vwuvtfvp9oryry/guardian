package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;

public class DefaultFlowerFeature extends FlowerFeature {
    @Override
    public BlockState pickFlower(Random random, BlockPos blockPos) {
        return random.nextFloat() > 0.6666667F ? Blocks.DANDELION.defaultState() : Blocks.POPPY.defaultState();
    }
}

