package net.minecraft.world.gen.surfacebuilder;

import com.mojang.serialization.Codec;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.class_6473$class_6474;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.noise.DoublePerlinNoiseSampler;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkRandom;

public abstract class NewMountainSurfaceBuilder extends DefaultSurfaceBuilder {
    private long seed;
    protected DoublePerlinNoiseSampler noiseSampler;

    public NewMountainSurfaceBuilder(Codec<TernarySurfaceConfig> codec) {
        super(codec);
    }

    @Override
    public void generate(
        Random random,
        Chunk chunk,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        BlockState blockState,
        BlockState blockState2,
        int l,
        int m,
        long n,
        TernarySurfaceConfig ternarySurfaceConfig
    ) {
        BlockState blockState3;
        BlockState blockState4;
        if (this.method_37775() != null && this.method_37779(chunk, i, j, this.method_37775())) {
            blockState3 = this.method_37775().method_37780();
            blockState4 = this.method_37775().method_37780();
        } else {
            blockState3 = this.getTopMaterial(ternarySurfaceConfig, i, j);
            blockState4 = this.getUnderMaterial(ternarySurfaceConfig, i, j);
        }

        generate(random, chunk, biome, i, j, k, d, blockState, blockState2, blockState3, blockState4, ternarySurfaceConfig.getUnderwaterMaterial(), m);
    }

    protected BlockState method_37778(double d, int i, int j, BlockState blockState, BlockState blockState2, double e, double f) {
        double g = this.noiseSampler.sample(i * d, 100.0, j * d);
        BlockState blockState3;
        if (g >= e && g <= f) {
            blockState3 = blockState2;
        } else {
            blockState3 = blockState;
        }

        return blockState3;
    }

    @Override
    public void initSeed(long seed) {
        if (this.seed != seed) {
            ChunkRandom chunkRandom = new ChunkRandom(seed);
            this.noiseSampler = DoublePerlinNoiseSampler.create(chunkRandom, -3, 1.0, 1.0, 1.0, 1.0);
        }

        this.seed = seed;
    }

    public boolean method_37779(Chunk chunk, int i, int j, class_6473$class_6474 lvt4) {
        int k = 1;
        int l = 3;
        int m = i & 15;
        int n = j & 15;
        if (lvt4.method_37781() || lvt4.method_37782()) {
            int o = Math.max(n - 1, 0);
            int p = Math.min(n + 1, 15);
            int q = chunk.sampleHeightmap(Heightmap.Type.WORLD_SURFACE_WG, m, o);
            int r = chunk.sampleHeightmap(Heightmap.Type.WORLD_SURFACE_WG, m, p);
            int s = q - r;
            if (lvt4.method_37782() && s > 3) {
                return true;
            }

            if (lvt4.method_37781() && -s > 3) {
                return true;
            }
        }

        if (!lvt4.method_37784() && !lvt4.method_37783()) {
            return false;
        }

        int t = Math.max(m - 1, 0);
        int u = Math.min(m + 1, 15);
        int v = chunk.sampleHeightmap(Heightmap.Type.WORLD_SURFACE_WG, t, n);
        int w = chunk.sampleHeightmap(Heightmap.Type.WORLD_SURFACE_WG, u, n);
        int x = v - w;
        return lvt4.method_37784() && x > 3 ? true : lvt4.method_37783() && -x > 3;
    }

    @Nullable
    protected abstract class_6473$class_6474 method_37775();

    protected abstract BlockState getTopMaterial(TernarySurfaceConfig config, int x, int z);

    protected abstract BlockState getUnderMaterial(TernarySurfaceConfig config, int x, int z);
}

