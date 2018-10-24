package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.unmapped.C_3152949;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class RandomRandomSelectorFeature extends Feature<RandomRandomSelectorConfiguration> {
    public RandomRandomSelectorFeature(Function<Dynamic<?>, ? extends RandomRandomSelectorConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        RandomRandomSelectorConfiguration randomRandomSelectorConfiguration
    ) {
        int i = random.nextInt(5) - 3 + randomRandomSelectorConfiguration.count;

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(randomRandomSelectorConfiguration.features.size());
            C_3152949 c_3152949 = randomRandomSelectorConfiguration.features.get(k);
            this.place(c_3152949.f_9334621, c_3152949.f_2408151, worldAccess, chunkGenerator, random, blockPos);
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

