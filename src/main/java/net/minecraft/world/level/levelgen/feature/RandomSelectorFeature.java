package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.RandomFeatureConfiguration;

public class RandomSelectorFeature extends Feature<RandomFeatureConfiguration> {
    public RandomSelectorFeature(Codec<RandomFeatureConfiguration> codec) {
        super(codec);
    }

    public boolean place(WorldGenLevel worldGenLevel, StructureFeatureManager structureFeatureManager, ChunkGenerator chunkGenerator, Random random, BlockPos blockPos, RandomFeatureConfiguration randomFeatureConfiguration) {
        Iterator var7 = randomFeatureConfiguration.features.iterator();

        WeightedConfiguredFeature weightedConfiguredFeature;
        do {
            if (!var7.hasNext()) {
                return randomFeatureConfiguration.defaultFeature.place(worldGenLevel, structureFeatureManager, chunkGenerator, random, blockPos);
            }

            weightedConfiguredFeature = (WeightedConfiguredFeature)var7.next();
        } while(!(random.nextFloat() < weightedConfiguredFeature.chance));

        return weightedConfiguredFeature.place(worldGenLevel, structureFeatureManager, chunkGenerator, random, blockPos);
    }
}

