package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.unmapped.C_3152949;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class SimpleRandomSelectorFeature extends Feature<SimpleRandomSelectorConfiguration> {
    public SimpleRandomSelectorFeature(Function<Dynamic<?>, ? extends SimpleRandomSelectorConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        SimpleRandomSelectorConfiguration simpleRandomSelectorConfiguration
    ) {
        int i = random.nextInt(simpleRandomSelectorConfiguration.features.size());
        C_3152949<?> c_3152949 = simpleRandomSelectorConfiguration.features.get(i);
        return c_3152949.m_4136252(worldAccess, abstractChunkGenerator, random, blockPos);
    }
}

