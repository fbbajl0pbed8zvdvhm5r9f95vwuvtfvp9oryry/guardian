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

public class LightGemChanceDecorator extends FeatureDecorator<CountDecoratorConfiguration> {
    public LightGemChanceDecorator(Function<Dynamic<?>, ? extends CountDecoratorConfiguration> function) {
        super(function);
    }

    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        CountDecoratorConfiguration countDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        for (int i = 0; i < random.nextInt(random.nextInt(countDecoratorConfiguration.count) + 1); i++) {
            int j = random.nextInt(16);
            int k = random.nextInt(120) + 4;
            int l = random.nextInt(16);
            feature.place(worldAccess, chunkGenerator, random, blockPos.add(j, k, l), configuration);
        }

        return true;
    }
}

