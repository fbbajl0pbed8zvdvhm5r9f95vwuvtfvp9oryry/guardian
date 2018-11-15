package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Objects;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class NoiseHeightMapDoubleDecorator extends FeatureDecorator<NoiseDecoratorConfiguration> {
    public NoiseHeightMapDoubleDecorator(Function<Dynamic<?>, ? extends NoiseDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        NoiseDecoratorConfiguration noiseDecoratorConfiguration,
        BlockPos blockPos
    ) {
        double d = Biome.FOLIAGE_NOISE.getValue(blockPos.getX() / 200.0, blockPos.getZ() / 200.0);
        int i = d < noiseDecoratorConfiguration.noise ? noiseDecoratorConfiguration.below : noiseDecoratorConfiguration.above;
        return IntStream.range(0, i).mapToObj(ix -> {
            int j = random.nextInt(16);
            int k = random.nextInt(16);
            int l = worldAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos.add(j, 0, k)).getY() * 2;
            if (l <= 0) {
                return null;
            }

            int m = random.nextInt(l);
            return blockPos.add(j, m, k);
        }).filter(Objects::nonNull);
    }
}

