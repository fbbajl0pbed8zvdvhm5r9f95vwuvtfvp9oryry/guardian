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

public class MagmaDecorator extends FeatureDecorator<CountDecoratorConfiguration> {
    public MagmaDecorator(Function<Dynamic<?>, ? extends CountDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        CountDecoratorConfiguration countDecoratorConfiguration,
        BlockPos blockPos
    ) {
        int i = worldAccess.getSeaLevel() / 2 + 1;
        return IntStream.range(0, countDecoratorConfiguration.count).mapToObj(j -> {
            int k = random.nextInt(16);
            int l = i - 5 + random.nextInt(10);
            int m = random.nextInt(16);
            return blockPos.add(k, l, m);
        });
    }
}

