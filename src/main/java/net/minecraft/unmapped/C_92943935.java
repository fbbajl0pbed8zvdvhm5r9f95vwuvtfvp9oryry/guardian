package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.feature.FlowerConfiguration;
import net.minecraft.world.gen.feature.FlowerFeature;

public class C_92943935 extends FlowerFeature {
    public C_92943935(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    public BlockState pickFlower(Random random, BlockPos blockPos) {
        return Blocks.LILY_OF_THE_VALLEY.defaultState();
    }
}

