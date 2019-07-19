package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Iterator;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.ChunkGeneratorSettings;

public class RandomSelectorFeature extends Feature<RandomFeatureConfig> {
    public RandomSelectorFeature(Function<Dynamic<?>, ? extends RandomFeatureConfig> function) {
        super(function);
    }

    public boolean place(LevelAccessor levelAccessor, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, Random random, BlockPos blockPos, RandomFeatureConfig randomFeatureConfig) {
        Iterator var6 = randomFeatureConfig.features.iterator();

        WeightedConfiguredFeature weightedConfiguredFeature;
        do {
            if (!var6.hasNext()) {
                return randomFeatureConfig.defaultFeature.place(levelAccessor, chunkGenerator, random, blockPos);
            }

            weightedConfiguredFeature = (WeightedConfiguredFeature)var6.next();
        } while(!(random.nextFloat() < weightedConfiguredFeature.chance));

        return weightedConfiguredFeature.place(levelAccessor, chunkGenerator, random, blockPos);
    }
}

