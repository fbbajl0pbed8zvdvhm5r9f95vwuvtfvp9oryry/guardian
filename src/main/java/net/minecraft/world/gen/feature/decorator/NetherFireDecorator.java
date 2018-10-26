package net.minecraft.world.gen.feature.decorator;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_46943063;
import net.minecraft.util.math.BlockPos;

public class NetherFireDecorator extends C_46943063<CountDecoratorConfiguration> {
    public NetherFireDecorator(Function<Dynamic<?>, ? extends CountDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> m_19812555(Random random, CountDecoratorConfiguration countDecoratorConfiguration, BlockPos blockPos) {
        List<BlockPos> list = Lists.newArrayList();

        for (int i = 0; i < random.nextInt(random.nextInt(countDecoratorConfiguration.count) + 1) + 1; i++) {
            int j = random.nextInt(16);
            int k = random.nextInt(120) + 4;
            int l = random.nextInt(16);
            list.add(blockPos.add(j, k, l));
        }

        return list.stream();
    }
}

