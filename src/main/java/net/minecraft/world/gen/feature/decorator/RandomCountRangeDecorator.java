package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_46943063;
import net.minecraft.util.math.BlockPos;

public class RandomCountRangeDecorator extends C_46943063<CountRangeDecoratorConfiguration> {
    public RandomCountRangeDecorator(Function<Dynamic<?>, ? extends CountRangeDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> m_39393850(Random random, CountRangeDecoratorConfiguration countRangeDecoratorConfiguration, BlockPos blockPos) {
        int i = random.nextInt(Math.max(countRangeDecoratorConfiguration.count, 1));
        return IntStream.range(0, i)
            .mapToObj(
                ix -> {
                    int j = random.nextInt(16);
                    int k = random.nextInt(countRangeDecoratorConfiguration.max - countRangeDecoratorConfiguration.topOffset)
                        + countRangeDecoratorConfiguration.bottomOffset;
                    int l = random.nextInt(16);
                    return blockPos.add(j, k, l);
                }
            );
    }
}

