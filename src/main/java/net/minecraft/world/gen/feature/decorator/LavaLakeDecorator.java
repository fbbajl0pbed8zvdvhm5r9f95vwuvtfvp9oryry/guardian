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

public class LavaLakeDecorator extends FeatureDecorator<LakeChanceDecoratorConfiguration> {
    public LavaLakeDecorator(Function<Dynamic<?>, ? extends LakeChanceDecoratorConfiguration> function) {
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
        if (random.nextInt(lakeChanceDecoratorConfiguration.chance / 10) == 0) {
            int i = random.nextInt(16);
            int j = random.nextInt(random.nextInt(chunkGenerator.getGenerationDepth() - 8) + 8);
            int k = random.nextInt(16);
            if (j < worldAccess.getSeaLevel() || random.nextInt(lakeChanceDecoratorConfiguration.chance / 8) == 0) {
                feature.place(worldAccess, chunkGenerator, random, blockPos.add(i, j, k), configuration);
            }
        }

        return true;
    }
}

