package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_46943063;
import net.minecraft.util.math.BlockPos;

public class CountDepthAverageDecorator extends C_46943063<CountDepthDecoratorConfiguration> {
    public CountDepthAverageDecorator(Function<Dynamic<?>, ? extends CountDepthDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> m_59614141(Random random, CountDepthDecoratorConfiguration countDepthDecoratorConfiguration, BlockPos blockPos) {
        int i = countDepthDecoratorConfiguration.count;
        int j = countDepthDecoratorConfiguration.baseLine;
        int k = countDepthDecoratorConfiguration.spread;
        return IntStream.range(0, i).mapToObj(kx -> {
            int l = random.nextInt(16);
            int m = random.nextInt(k) + random.nextInt(k) - k + j;
            int n = random.nextInt(16);
            return blockPos.add(l, m, n);
        });
    }
}

