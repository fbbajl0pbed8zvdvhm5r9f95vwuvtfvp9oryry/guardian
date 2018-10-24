package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class TopSolidHeightMapRangeDecorator extends FeatureDecorator<RangeDecoratorConfiguration> {
    public TopSolidHeightMapRangeDecorator(Function<Dynamic<?>, ? extends RangeDecoratorConfiguration> function) {
        super(function);
    }

    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        RangeDecoratorConfiguration rangeDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        int i = random.nextInt(rangeDecoratorConfiguration.max - rangeDecoratorConfiguration.min) + rangeDecoratorConfiguration.min;

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(16);
            int l = random.nextInt(16);
            int m = worldAccess.getHeight(HeightMap.Type.OCEAN_FLOOR_WORLDGEN, blockPos.getX() + k, blockPos.getZ() + l);
            feature.place(worldAccess, chunkGenerator, random, new BlockPos(blockPos.getX() + k, m, blockPos.getZ() + l), configuration);
        }

        return false;
    }
}

