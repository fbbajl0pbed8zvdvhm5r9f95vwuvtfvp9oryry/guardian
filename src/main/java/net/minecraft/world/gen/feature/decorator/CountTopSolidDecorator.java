package net.minecraft.world.gen.feature.decorator;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class CountTopSolidDecorator extends FeatureDecorator<CountDecoratorConfiguration> {
    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        CountDecoratorConfiguration countDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        for (int i = 0; i < countDecoratorConfiguration.count; i++) {
            int j = random.nextInt(16) + 8 + blockPos.getX();
            int k = random.nextInt(16) + 8 + blockPos.getZ();
            feature.place(worldAccess, chunkGenerator, random, new BlockPos(j, worldAccess.getHeight(HeightMap.Type.SOLID, j, k) + 1, k), configuration);
        }

        return true;
    }
}

