package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class RandomBooleanSelectorFeature extends Feature<RandomBooleanSelectorConfiguration> {
    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        RandomBooleanSelectorConfiguration randomBooleanSelectorConfiguration
    ) {
        boolean bl = random.nextBoolean();
        return bl
            ? this.place(
                randomBooleanSelectorConfiguration.featureTrue, randomBooleanSelectorConfiguration.configTrue, worldAccess, chunkGenerator, random, blockPos
            )
            : this.place(
                randomBooleanSelectorConfiguration.featureFalse, randomBooleanSelectorConfiguration.configFalse, worldAccess, chunkGenerator, random, blockPos
            );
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

