package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class RandomBooleanSelectorFeature extends Feature<RandomBooleanSelectorConfiguration> {
    public RandomBooleanSelectorFeature(Function<Dynamic<?>, ? extends RandomBooleanSelectorConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        RandomBooleanSelectorConfiguration randomBooleanSelectorConfiguration
    ) {
        boolean bl = random.nextBoolean();
        return bl
            ? randomBooleanSelectorConfiguration.featureTrue.m_81244591(worldAccess, chunkGenerator, random, blockPos)
            : randomBooleanSelectorConfiguration.featureFalse.m_81244591(worldAccess, chunkGenerator, random, blockPos);
    }
}

