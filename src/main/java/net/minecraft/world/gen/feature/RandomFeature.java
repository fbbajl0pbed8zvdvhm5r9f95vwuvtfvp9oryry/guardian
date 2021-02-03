package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.class_5821;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.chunk.ChunkGenerator;

public class RandomFeature extends Feature<RandomFeatureConfig> {
    public RandomFeature(Codec<RandomFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(class_5821<RandomFeatureConfig> lvt1) {
        RandomFeatureConfig randomFeatureConfig = lvt1.method_33656();
        Random random = lvt1.method_33654();
        StructureWorldAccess structureWorldAccess = lvt1.method_33652();
        ChunkGenerator chunkGenerator = lvt1.method_33653();
        BlockPos blockPos = lvt1.method_33655();

        for (RandomFeatureEntry randomFeatureEntry : randomFeatureConfig.features) {
            if (random.nextFloat() < randomFeatureEntry.chance) {
                return randomFeatureEntry.generate(structureWorldAccess, chunkGenerator, random, blockPos);
            }
        }

        return randomFeatureConfig.defaultFeature.get().generate(structureWorldAccess, chunkGenerator, random, blockPos);
    }
}

