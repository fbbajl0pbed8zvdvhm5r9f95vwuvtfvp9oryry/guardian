package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;

public class SwampFlowerFeature extends FlowerFeature {
    public SwampFlowerFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    public BlockState pickFlower(Random random, BlockPos blockPos) {
        return Blocks.BLUE_ORCHID.defaultState();
    }
}

