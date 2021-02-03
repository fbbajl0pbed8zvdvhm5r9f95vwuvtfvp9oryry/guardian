package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.class_5821;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.chunk.ChunkGenerator;

public class SimpleRandomFeature extends Feature<SimpleRandomFeatureConfig> {
    public SimpleRandomFeature(Codec<SimpleRandomFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(class_5821<SimpleRandomFeatureConfig> lvt1) {
        Random random = lvt1.method_33654();
        SimpleRandomFeatureConfig simpleRandomFeatureConfig = lvt1.method_33656();
        StructureWorldAccess structureWorldAccess = lvt1.method_33652();
        BlockPos blockPos = lvt1.method_33655();
        ChunkGenerator chunkGenerator = lvt1.method_33653();
        int i = random.nextInt(simpleRandomFeatureConfig.features.size());
        ConfiguredFeature<?, ?> configuredFeature = simpleRandomFeatureConfig.features.get(i).get();
        return configuredFeature.generate(structureWorldAccess, chunkGenerator, random, blockPos);
    }
}

