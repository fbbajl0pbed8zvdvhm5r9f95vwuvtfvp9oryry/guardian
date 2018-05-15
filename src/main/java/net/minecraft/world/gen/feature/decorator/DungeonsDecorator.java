package net.minecraft.world.gen.feature.decorator;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class DungeonsDecorator extends FeatureDecorator<DungeonsDecoratorConfiguration> {
    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        DungeonsDecoratorConfiguration dungeonsDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        int i = dungeonsDecoratorConfiguration.chance;

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(16);
            int l = random.nextInt(chunkGenerator.getGenerationDepth());
            int m = random.nextInt(16);
            feature.place(worldAccess, chunkGenerator, random, blockPos.add(k, l, m), configuration);
        }

        return true;
    }
}

