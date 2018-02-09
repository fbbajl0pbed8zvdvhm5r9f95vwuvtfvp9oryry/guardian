package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;

public class SwampFlowerFeature extends FlowerFeature {
    @Override
    public BlockState pickFlower(Random random, BlockPos blockPos) {
        return Blocks.BLUE_ORCHID.defaultState();
    }
}

