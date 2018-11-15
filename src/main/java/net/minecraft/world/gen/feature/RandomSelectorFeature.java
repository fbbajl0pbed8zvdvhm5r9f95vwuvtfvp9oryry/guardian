package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.unmapped.C_06260678;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class RandomSelectorFeature extends Feature<RandomSelectorConfiguration> {
    public RandomSelectorFeature(Function<Dynamic<?>, ? extends RandomSelectorConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        RandomSelectorConfiguration randomSelectorConfiguration
    ) {
        for (C_06260678<?> c_06260678 : randomSelectorConfiguration.features) {
            if (random.nextFloat() < c_06260678.f_87016933) {
                return c_06260678.m_21455127(worldAccess, abstractChunkGenerator, random, blockPos);
            }
        }

        return randomSelectorConfiguration.defaultFeature.m_81244591(worldAccess, abstractChunkGenerator, random, blockPos);
    }
}

