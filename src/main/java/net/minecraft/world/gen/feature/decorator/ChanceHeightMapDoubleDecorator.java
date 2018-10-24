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

public class ChanceHeightMapDoubleDecorator extends FeatureDecorator<ChanceDecoratorConfiguration> {
    public ChanceHeightMapDoubleDecorator(Function<Dynamic<?>, ? extends ChanceDecoratorConfiguration> function) {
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
            int i = random.nextInt(16);
            int j = random.nextInt(16);
            int k = worldAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos.add(i, 0, j)).getY() * 2;
            if (k <= 0) {
                return false;
            }

            int l = random.nextInt(k);
            feature.place(worldAccess, chunkGenerator, random, blockPos.add(i, l, j), configuration);
        }

        return true;
    }
}

