package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class NoiseHeightMapDoubleDecorator extends FeatureDecorator<NoiseDecoratorConfiguration> {
    public NoiseHeightMapDoubleDecorator(Function<Dynamic<?>, ? extends NoiseDecoratorConfiguration> function) {
        super(function);
    }

    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        NoiseDecoratorConfiguration noiseDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        double d = Biome.FOLIAGE_NOISE.getValue(blockPos.getX() / 200.0, blockPos.getZ() / 200.0);
        int i = d < noiseDecoratorConfiguration.noise ? noiseDecoratorConfiguration.below : noiseDecoratorConfiguration.above;

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(16);
            int l = random.nextInt(16);
            int m = worldAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos.add(k, 0, l)).getY() * 2;
            if (m > 0) {
                int n = random.nextInt(m);
                feature.place(worldAccess, chunkGenerator, random, blockPos.add(k, n, l), configuration);
            }
        }

        return true;
    }
}

