package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.unmapped.C_62232938;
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
        C_62232938<?> c_62232938 = simpleRandomSelectorConfiguration.features.get(i);
        return c_62232938.m_81244591(worldAccess, abstractChunkGenerator, random, blockPos);
    }
}

