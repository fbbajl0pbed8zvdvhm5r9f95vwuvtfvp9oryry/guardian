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

public class WaterLakeDecorator extends FeatureDecorator<LakeChanceDecoratorConfiguration> {
    public WaterLakeDecorator(Function<Dynamic<?>, ? extends LakeChanceDecoratorConfiguration> function) {
        super(function);
    }

    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        LakeChanceDecoratorConfiguration lakeChanceDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        if (random.nextInt(lakeChanceDecoratorConfiguration.chance) == 0) {
            int i = random.nextInt(16);
            int j = random.nextInt(chunkGenerator.getGenerationDepth());
            int k = random.nextInt(16);
            feature.place(worldAccess, chunkGenerator, random, blockPos.add(i, j, k), configuration);
        }

        return true;
    }
}

