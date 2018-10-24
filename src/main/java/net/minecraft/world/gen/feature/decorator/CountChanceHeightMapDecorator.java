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

public class CountChanceHeightMapDecorator extends FeatureDecorator<CountChanceDecoratorConfiguration> {
    public CountChanceHeightMapDecorator(Function<Dynamic<?>, ? extends CountChanceDecoratorConfiguration> function) {
        super(function);
    }

    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        CountChanceDecoratorConfiguration countChanceDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        for (int i = 0; i < countChanceDecoratorConfiguration.count; i++) {
            if (random.nextFloat() < countChanceDecoratorConfiguration.chance) {
                int j = random.nextInt(16);
                int k = random.nextInt(16);
                BlockPos blockPos2 = worldAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos.add(j, 0, k));
                feature.place(worldAccess, chunkGenerator, random, blockPos2, configuration);
            }
        }

        return true;
    }
}

