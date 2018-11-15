package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class CountHeight64Decorator extends FeatureDecorator<CountDecoratorConfiguration> {
    public CountHeight64Decorator(Function<Dynamic<?>, ? extends CountDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        CountDecoratorConfiguration countDecoratorConfiguration,
        BlockPos blockPos
    ) {
        return IntStream.range(0, countDecoratorConfiguration.count).mapToObj(i -> {
            int j = random.nextInt(16);
            int k = 64;
            int l = random.nextInt(16);
            return blockPos.add(j, 64, l);
        });
    }
}

