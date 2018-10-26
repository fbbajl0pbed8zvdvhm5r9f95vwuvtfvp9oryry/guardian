package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_46943063;
import net.minecraft.util.math.BlockPos;

public class CountVeryBiasedRangeDecorator extends C_46943063<CountRangeDecoratorConfiguration> {
    public CountVeryBiasedRangeDecorator(Function<Dynamic<?>, ? extends CountRangeDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> m_62375275(Random random, CountRangeDecoratorConfiguration countRangeDecoratorConfiguration, BlockPos blockPos) {
        return IntStream.range(0, countRangeDecoratorConfiguration.count)
            .mapToObj(
                i -> {
                    int j = random.nextInt(16);
                    int k = random.nextInt(16);
                    int l = random.nextInt(
                        random.nextInt(
                                random.nextInt(countRangeDecoratorConfiguration.max - countRangeDecoratorConfiguration.topOffset)
                                    + countRangeDecoratorConfiguration.bottomOffset
                            )
                            + countRangeDecoratorConfiguration.bottomOffset
                    );
                    return blockPos.add(j, l, k);
                }
            );
    }
}

