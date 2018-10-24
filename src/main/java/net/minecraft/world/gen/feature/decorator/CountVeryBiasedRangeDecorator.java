package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class CountVeryBiasedRangeDecorator extends FeatureDecorator<CountRangeDecoratorConfiguration> {
    public CountVeryBiasedRangeDecorator(Function<Dynamic<?>, ? extends CountRangeDecoratorConfiguration> function) {
        super(function);
    }

    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        CountRangeDecoratorConfiguration countRangeDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        for (int i = 0; i < countRangeDecoratorConfiguration.count; i++) {
            int j = random.nextInt(16);
            int k = random.nextInt(16);
            int l = random.nextInt(
                random.nextInt(
                        random.nextInt(countRangeDecoratorConfiguration.max - countRangeDecoratorConfiguration.topOffset)
                            + countRangeDecoratorConfiguration.bottomOffset
                    )
                    + countRangeDecoratorConfiguration.bottomOffset
            );
            BlockPos blockPos2 = blockPos.add(j, l, k);
            feature.place(worldAccess, chunkGenerator, random, blockPos2, configuration);
        }

        return true;
    }
}

