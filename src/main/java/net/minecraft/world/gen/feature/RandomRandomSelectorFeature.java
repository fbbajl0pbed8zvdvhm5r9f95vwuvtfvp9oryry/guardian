package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.unmapped.C_3152949;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class RandomRandomSelectorFeature extends Feature<RandomRandomSelectorConfiguration> {
    public RandomRandomSelectorFeature(Function<Dynamic<?>, ? extends RandomRandomSelectorConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        RandomRandomSelectorConfiguration randomRandomSelectorConfiguration
    ) {
        int i = random.nextInt(5) - 3 + randomRandomSelectorConfiguration.count;

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(randomRandomSelectorConfiguration.features.size());
            C_3152949<?> c_3152949 = randomRandomSelectorConfiguration.features.get(k);
            c_3152949.m_4136252(worldAccess, abstractChunkGenerator, random, blockPos);
        }

        return true;
    }
}

