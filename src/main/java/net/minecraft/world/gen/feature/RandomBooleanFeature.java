package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.class_5821;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.chunk.ChunkGenerator;

public class RandomBooleanFeature extends Feature<RandomBooleanFeatureConfig> {
    public RandomBooleanFeature(Codec<RandomBooleanFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(class_5821<RandomBooleanFeatureConfig> lvt1) {
        Random random = lvt1.method_33654();
        RandomBooleanFeatureConfig randomBooleanFeatureConfig = lvt1.method_33656();
        StructureWorldAccess structureWorldAccess = lvt1.method_33652();
        ChunkGenerator chunkGenerator = lvt1.method_33653();
        BlockPos blockPos = lvt1.method_33655();
        boolean bl = random.nextBoolean();
        return bl
            ? randomBooleanFeatureConfig.featureTrue.get().generate(structureWorldAccess, chunkGenerator, random, blockPos)
            : randomBooleanFeatureConfig.featureFalse.get().generate(structureWorldAccess, chunkGenerator, random, blockPos);
    }
}

