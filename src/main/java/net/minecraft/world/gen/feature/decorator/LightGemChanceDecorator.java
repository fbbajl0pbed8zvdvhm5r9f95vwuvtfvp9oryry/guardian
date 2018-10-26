package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_46943063;
import net.minecraft.util.math.BlockPos;

public class LightGemChanceDecorator extends C_46943063<CountDecoratorConfiguration> {
    public LightGemChanceDecorator(Function<Dynamic<?>, ? extends CountDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> m_14415980(Random random, CountDecoratorConfiguration countDecoratorConfiguration, BlockPos blockPos) {
        return IntStream.range(0, random.nextInt(random.nextInt(countDecoratorConfiguration.count) + 1)).mapToObj(i -> {
            int j = random.nextInt(16);
            int k = random.nextInt(120) + 4;
            int l = random.nextInt(16);
            return blockPos.add(j, k, l);
        });
    }
}

