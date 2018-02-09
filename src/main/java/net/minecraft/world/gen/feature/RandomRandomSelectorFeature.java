package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class RandomRandomSelectorFeature extends Feature<RandomRandomSelectorConfiguration> {
    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        RandomRandomSelectorConfiguration randomRandomSelectorConfiguration
    ) {
        int i = random.nextInt(5) - 3 + randomRandomSelectorConfiguration.count;

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(randomRandomSelectorConfiguration.features.length);
            this.place(
                randomRandomSelectorConfiguration.features[k], randomRandomSelectorConfiguration.configs[k], worldAccess, chunkGenerator, random, blockPos
            );
        }

        return true;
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

