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

public class CountExtraHeightMapDecorator extends FeatureDecorator<CountWithExtraChanceDecoratorConfiguration> {
    public CountExtraHeightMapDecorator(Function<Dynamic<?>, ? extends CountWithExtraChanceDecoratorConfiguration> function) {
        super(function);
    }

    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        CountWithExtraChanceDecoratorConfiguration countWithExtraChanceDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        int i = countWithExtraChanceDecoratorConfiguration.count;
        if (random.nextFloat() < countWithExtraChanceDecoratorConfiguration.extraChance) {
            i += countWithExtraChanceDecoratorConfiguration.extraCount;
        }

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(16);
            int l = random.nextInt(16);
            feature.place(worldAccess, chunkGenerator, random, worldAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos.add(k, 0, l)), configuration);
        }

        return true;
    }
}

