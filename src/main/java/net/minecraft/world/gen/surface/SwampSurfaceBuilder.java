package net.minecraft.world.gen.surface;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;

public class SwampSurfaceBuilder extends SurfaceBuilder<BaseSurfaceBuilderConfiguration> {
    public SwampSurfaceBuilder(Function<Dynamic<?>, ? extends BaseSurfaceBuilderConfiguration> function) {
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
        double e = Biome.FOLIAGE_NOISE.getValue(i * 0.25, j * 0.25);
        if (e > 0.0) {
            int n = i & 15;
            int o = j & 15;
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int p = k; p >= 0; p--) {
                mutable.set(n, p, o);
                if (!chunkAccess.getBlockState(mutable).isAir()) {
                    if (p == 62 && chunkAccess.getBlockState(mutable).getBlock() != blockState2.getBlock()) {
                        chunkAccess.setBlockState(mutable, blockState2, false);
                        if (e < 0.12) {
                            chunkAccess.setBlockState(mutable.move(0, 1, 0), Blocks.LILY_PAD.defaultState(), false);
                        }
                    }
                    break;
                }
            }
        }

        SurfaceBuilder.f_1836921.build(random, chunkAccess, biome, i, j, k, d, blockState, blockState2, l, m, baseSurfaceBuilderConfiguration);
    }
}

