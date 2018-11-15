package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.unmapped.C_4152082;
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
        for (C_4152082<?> c_4152082 : randomSelectorConfiguration.features) {
            if (random.nextFloat() < c_4152082.f_6252719) {
                return c_4152082.m_6123812(worldAccess, abstractChunkGenerator, random, blockPos);
            }
        }

        return randomSelectorConfiguration.defaultFeature.m_4136252(worldAccess, abstractChunkGenerator, random, blockPos);
    }
}

