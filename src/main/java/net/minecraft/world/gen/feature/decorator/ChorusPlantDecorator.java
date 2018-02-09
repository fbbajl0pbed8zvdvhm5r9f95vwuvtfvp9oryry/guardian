package net.minecraft.world.gen.feature.decorator;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class ChorusPlantDecorator extends FeatureDecorator<NoneDecoratorConfiguration> {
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
        int i = random.nextInt(5);

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(16) + 8;
            int l = random.nextInt(16) + 8;
            int m = worldAccess.getHeight(blockPos.add(k, 0, l)).getY();
            if (m > 0) {
                int n = m - 1;
                bl |= feature.place(worldAccess, chunkGenerator, random, new BlockPos(blockPos.getX() + k, n, blockPos.getZ() + l), configuration);
            }
        }

        return bl;
    }
}

