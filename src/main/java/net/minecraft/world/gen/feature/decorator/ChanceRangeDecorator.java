package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class ChanceRangeDecorator extends FeatureDecorator<ChanceRangeDecoratorConfiguration> {
    public ChanceRangeDecorator(Function<Dynamic<?>, ? extends ChanceRangeDecoratorConfiguration> function) {
        super(function);
    }

    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        ChanceRangeDecoratorConfiguration chanceRangeDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        if (random.nextFloat() < chanceRangeDecoratorConfiguration.chance) {
            int i = random.nextInt(16);
            int j = random.nextInt(chanceRangeDecoratorConfiguration.top - chanceRangeDecoratorConfiguration.bottomOffset)
                + chanceRangeDecoratorConfiguration.topOffset;
            int k = random.nextInt(16);
            feature.place(worldAccess, chunkGenerator, random, blockPos.add(i, j, k), configuration);
        }

        return true;
    }
}

