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

public class MagmaDecorator extends FeatureDecorator<CountDecoratorConfiguration> {
    public MagmaDecorator(Function<Dynamic<?>, ? extends CountDecoratorConfiguration> function) {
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
        int i = worldAccess.getSeaLevel() / 2 + 1;

        for (int j = 0; j < countDecoratorConfiguration.count; j++) {
            int k = random.nextInt(16);
            int l = i - 5 + random.nextInt(10);
            int m = random.nextInt(16);
            feature.place(worldAccess, chunkGenerator, random, blockPos.add(k, l, m), configuration);
        }

        return true;
    }
}

