package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.RandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class RandomSelectorFeature extends Feature<RandomFeatureConfiguration> {
    public RandomSelectorFeature(Codec<RandomFeatureConfiguration> codec) {
        super(codec);
    }

    public boolean place(FeaturePlaceContext<RandomFeatureConfiguration> featurePlaceContext) {
        RandomFeatureConfiguration randomFeatureConfiguration = (RandomFeatureConfiguration)featurePlaceContext.config();
        RandomSource randomSource = featurePlaceContext.random();
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        ChunkGenerator chunkGenerator = featurePlaceContext.chunkGenerator();
        BlockPos blockPos = featurePlaceContext.origin();
        Iterator var7 = randomFeatureConfiguration.features.iterator();

        WeightedPlacedFeature weightedPlacedFeature;
        do {
            if (!var7.hasNext()) {
                return ((PlacedFeature)randomFeatureConfiguration.defaultFeature.value()).place(worldGenLevel, chunkGenerator, randomSource, blockPos);
            }

            weightedPlacedFeature = (WeightedPlacedFeature)var7.next();
        } while(!(randomSource.nextFloat() < weightedPlacedFeature.chance));

        return weightedPlacedFeature.place(worldGenLevel, chunkGenerator, randomSource, blockPos);
    }
}

