package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.feature.decorator.NoneDecoratorConfiguration;

public class EmeraldOreDecorator extends FeatureDecorator<NoneDecoratorConfiguration> {
    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        NoneDecoratorConfiguration noneDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        int i = 3 + random.nextInt(6);

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(16) + 8;
            int l = random.nextInt(28) + 4;
            int m = random.nextInt(16) + 8;
            feature.place(worldAccess, chunkGenerator, random, blockPos.add(k, l, m), configuration);
        }

        return true;
    }
}

