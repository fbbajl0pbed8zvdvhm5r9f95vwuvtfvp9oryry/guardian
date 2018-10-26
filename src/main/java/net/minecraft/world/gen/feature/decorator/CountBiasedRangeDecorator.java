package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_46943063;
import net.minecraft.util.math.BlockPos;

public class CountBiasedRangeDecorator extends C_46943063<CountRangeDecoratorConfiguration> {
    public CountBiasedRangeDecorator(Function<Dynamic<?>, ? extends CountRangeDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> m_89319330(Random random, CountRangeDecoratorConfiguration countRangeDecoratorConfiguration, BlockPos blockPos) {
        return IntStream.range(0, countRangeDecoratorConfiguration.count)
            .mapToObj(
                i -> {
                    int j = random.nextInt(16);
                    int k = random.nextInt(
                        random.nextInt(countRangeDecoratorConfiguration.max - countRangeDecoratorConfiguration.topOffset)
                            + countRangeDecoratorConfiguration.bottomOffset
                    );
                    int l = random.nextInt(16);
                    return blockPos.add(j, k, l);
                }
            );
    }
}

