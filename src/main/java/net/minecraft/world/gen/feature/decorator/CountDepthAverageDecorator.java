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

public class CountDepthAverageDecorator extends FeatureDecorator<CountDepthDecoratorConfiguration> {
    public CountDepthAverageDecorator(Function<Dynamic<?>, ? extends CountDepthDecoratorConfiguration> function) {
        super(function);
    }

    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        CountDepthDecoratorConfiguration countDepthDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        int i = countDepthDecoratorConfiguration.count;
        int j = countDepthDecoratorConfiguration.baseLine;
        int k = countDepthDecoratorConfiguration.spread;

        for (int l = 0; l < i; l++) {
            int m = random.nextInt(16);
            int n = random.nextInt(k) + random.nextInt(k) - k + j;
            int o = random.nextInt(16);
            BlockPos blockPos2 = blockPos.add(m, n, o);
            feature.place(worldAccess, chunkGenerator, random, blockPos2, configuration);
        }

        return true;
    }
}

