package net.minecraft.world.gen.feature.decorator;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class RandomCountRangeDecorator extends FeatureDecorator<CountRangeDecoratorConfiguration> {
    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        CountRangeDecoratorConfiguration countRangeDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        int i = random.nextInt(Math.max(countRangeDecoratorConfiguration.count, 1));

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(16) + 8;
            int l = random.nextInt(countRangeDecoratorConfiguration.max - countRangeDecoratorConfiguration.topOffset)
                + countRangeDecoratorConfiguration.bottomOffset;
            int m = random.nextInt(16) + 8;
            feature.place(worldAccess, chunkGenerator, random, blockPos.add(k, l, m), configuration);
        }

        return true;
    }
}

