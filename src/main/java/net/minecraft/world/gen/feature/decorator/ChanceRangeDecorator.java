package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_1898756;
import net.minecraft.util.math.BlockPos;

public class ChanceRangeDecorator extends C_1898756<ChanceRangeDecoratorConfiguration> {
    public ChanceRangeDecorator(Function<Dynamic<?>, ? extends ChanceRangeDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> m_0903937(Random random, ChanceRangeDecoratorConfiguration chanceRangeDecoratorConfiguration, BlockPos blockPos) {
        if (random.nextFloat() < chanceRangeDecoratorConfiguration.chance) {
            int i = random.nextInt(16);
            int j = random.nextInt(chanceRangeDecoratorConfiguration.top - chanceRangeDecoratorConfiguration.bottomOffset)
                + chanceRangeDecoratorConfiguration.topOffset;
            int k = random.nextInt(16);
            return Stream.of(blockPos.add(i, j, k));
        } else {
            return Stream.empty();
        }
    }
}

