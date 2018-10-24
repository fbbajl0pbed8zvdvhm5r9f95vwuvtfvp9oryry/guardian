package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.unmapped.C_62232938;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class SimpleRandomSelectorFeature extends Feature<SimpleRandomSelectorConfiguration> {
    public SimpleRandomSelectorFeature(Function<Dynamic<?>, ? extends SimpleRandomSelectorConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        SimpleRandomSelectorConfiguration simpleRandomSelectorConfiguration
    ) {
        int i = random.nextInt(simpleRandomSelectorConfiguration.features.size());
        C_62232938 c_62232938 = simpleRandomSelectorConfiguration.features.get(i);
        return this.place(c_62232938.f_72759072, c_62232938.f_27609132, worldAccess, chunkGenerator, random, blockPos);
    }

    <FC extends Configuration> boolean place(
        Feature<FC> feature,
        Configuration configuration,
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos
    ) {
        return feature.place(worldAccess, chunkGenerator, random, blockPos, (FC)configuration);
    }
}

