package net.minecraft.unmapped;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.feature.decorator.NoneDecoratorConfiguration;

public class C_4371572 extends FeatureDecorator<NoneDecoratorConfiguration> {
    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        NoneDecoratorConfiguration noneDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        feature.place(worldAccess, chunkGenerator, random, blockPos.add(8, 0, 8), configuration);
        return true;
    }
}

