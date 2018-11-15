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

public class CountExtraHeightMapDecorator extends FeatureDecorator<CountWithExtraChanceDecoratorConfiguration> {
    public CountExtraHeightMapDecorator(Function<Dynamic<?>, ? extends CountWithExtraChanceDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        CountWithExtraChanceDecoratorConfiguration countWithExtraChanceDecoratorConfiguration,
        BlockPos blockPos
    ) {
        int i = countWithExtraChanceDecoratorConfiguration.count;
        if (random.nextFloat() < countWithExtraChanceDecoratorConfiguration.extraChance) {
            i += countWithExtraChanceDecoratorConfiguration.extraCount;
        }

        return IntStream.range(0, i).mapToObj(ix -> {
            int j = random.nextInt(16);
            int k = random.nextInt(16);
            return worldAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos.add(j, 0, k));
        });
    }
}

