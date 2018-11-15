package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class CountHeightMapDecorator extends FeatureDecorator<CountDecoratorConfiguration> {
    public CountHeightMapDecorator(Function<Dynamic<?>, ? extends CountDecoratorConfiguration> function) {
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
            int k = random.nextInt(16);
            return worldAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos.add(j, 0, k));
        });
    }
}

