package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class RandomSelectorFeature extends Feature<RandomSelectorConfiguration> {
    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        RandomSelectorConfiguration randomSelectorConfiguration
    ) {
        for (int i = 0; i < randomSelectorConfiguration.features.length; i++) {
            if (random.nextFloat() < randomSelectorConfiguration.weights[i]) {
                return this.place(
                    randomSelectorConfiguration.features[i], randomSelectorConfiguration.configs[i], worldAccess, chunkGenerator, random, blockPos
                );
            }
        }

        return this.place(randomSelectorConfiguration.defaultFeature, randomSelectorConfiguration.defaultConfig, worldAccess, chunkGenerator, random, blockPos);
    }

    <FC extends Configuration> boolean place(
        Feature<FC> feature,
        Configuration configuration,
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos
    ) {
        return feature.place(worldAccess, chunkGenerator, random, blockPos, (FC)configuration);
    }
}

