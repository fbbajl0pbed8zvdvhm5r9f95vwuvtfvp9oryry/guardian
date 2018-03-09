package net.minecraft.world.gen.feature.decorator;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class TopSolidHeightMapNoiseBiasedDecorator extends FeatureDecorator<NoiseCountDecoratorConfiguration> {
    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        NoiseCountDecoratorConfiguration noiseCountDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        double d = Biome.FOLIAGE_NOISE
            .getValue((blockPos.getX() + 8) / noiseCountDecoratorConfiguration.noise, (blockPos.getZ() + 8) / noiseCountDecoratorConfiguration.noise);
        int i = (int)Math.ceil(d * noiseCountDecoratorConfiguration.ratio);

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(16) + 8;
            int l = random.nextInt(16) + 8;
            int m = worldAccess.getHeight(HeightMap.Type.SOLID, blockPos.getX() + k, blockPos.getZ() + l) + 1;
            feature.place(worldAccess, chunkGenerator, random, new BlockPos(blockPos.getX() + k, m, blockPos.getZ() + l), configuration);
        }

        return false;
    }
}

