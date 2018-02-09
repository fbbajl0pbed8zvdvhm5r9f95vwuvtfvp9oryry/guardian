package net.minecraft.world.gen.feature.decorator;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class SmallEndIslandDecorator extends FeatureDecorator<NoneDecoratorConfiguration> {
    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        NoneDecoratorConfiguration noneDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        boolean bl = false;
        if (random.nextInt(14) == 0) {
            bl |= feature.place(
                worldAccess, chunkGenerator, random, blockPos.add(random.nextInt(16) + 8, 55 + random.nextInt(16), random.nextInt(16) + 8), configuration
            );
            if (random.nextInt(4) == 0) {
                bl |= feature.place(
                    worldAccess, chunkGenerator, random, blockPos.add(random.nextInt(16) + 8, 55 + random.nextInt(16), random.nextInt(16) + 8), configuration
                );
            }
        }

        return bl;
    }
}

