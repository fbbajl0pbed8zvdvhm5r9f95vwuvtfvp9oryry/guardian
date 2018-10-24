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

public class ChancePassthroughDecorator extends FeatureDecorator<ChanceDecoratorConfiguration> {
    public ChancePassthroughDecorator(Function<Dynamic<?>, ? extends ChanceDecoratorConfiguration> function) {
        super(function);
    }

    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        ChanceDecoratorConfiguration chanceDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        if (random.nextFloat() < 1.0F / chanceDecoratorConfiguration.chance) {
            feature.place(worldAccess, chunkGenerator, random, blockPos, configuration);
        }

        return true;
    }
}

