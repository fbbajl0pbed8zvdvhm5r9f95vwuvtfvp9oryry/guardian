package net.minecraft.world.gen.surface;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;

public class ShatteredSavannaSurfaceBuilder extends SurfaceBuilder<BaseSurfaceBuilderConfiguration> {
    public ShatteredSavannaSurfaceBuilder(Function<Dynamic<?>, ? extends BaseSurfaceBuilderConfiguration> function) {
        super(function);
    }

    public void build(
        Random random,
        ChunkAccess chunkAccess,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        BlockState blockState,
        BlockState blockState2,
        int l,
        long m,
        BaseSurfaceBuilderConfiguration baseSurfaceBuilderConfiguration
    ) {
        if (d > 1.75) {
            SurfaceBuilder.f_1836921.build(random, chunkAccess, biome, i, j, k, d, blockState, blockState2, l, m, SurfaceBuilder.f_1943709);
        } else if (d > -0.5) {
            SurfaceBuilder.f_1836921.build(random, chunkAccess, biome, i, j, k, d, blockState, blockState2, l, m, SurfaceBuilder.f_4666412);
        } else {
            SurfaceBuilder.f_1836921.build(random, chunkAccess, biome, i, j, k, d, blockState, blockState2, l, m, SurfaceBuilder.f_9995706);
        }
    }
}

