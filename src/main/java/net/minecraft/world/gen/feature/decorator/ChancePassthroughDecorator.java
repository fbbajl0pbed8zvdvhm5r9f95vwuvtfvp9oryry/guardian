package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_1898756;
import net.minecraft.util.math.BlockPos;

public class ChancePassthroughDecorator extends C_1898756<ChanceDecoratorConfiguration> {
    public ChancePassthroughDecorator(Function<Dynamic<?>, ? extends ChanceDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> m_0903937(Random random, ChanceDecoratorConfiguration chanceDecoratorConfiguration, BlockPos blockPos) {
        return random.nextFloat() < 1.0F / chanceDecoratorConfiguration.chance ? Stream.of(blockPos) : Stream.empty();
    }
}

