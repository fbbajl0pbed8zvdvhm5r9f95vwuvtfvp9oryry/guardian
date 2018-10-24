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

public class ForestRockDecorator extends FeatureDecorator<CountDecoratorConfiguration> {
    public ForestRockDecorator(Function<Dynamic<?>, ? extends CountDecoratorConfiguration> function) {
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
        int i = random.nextInt(countDecoratorConfiguration.count);

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(16);
            int l = random.nextInt(16);
            BlockPos blockPos2 = worldAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos.add(k, 0, l));
            feature.place(worldAccess, chunkGenerator, random, blockPos2, configuration);
        }

        return true;
    }
}

