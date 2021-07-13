package net.minecraft.world.level.levelgen.surfacebuilders;

import com.mojang.serialization.Codec;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public abstract class NoiseMaterialSurfaceBuilder extends DefaultSurfaceBuilder {
    private long seed;
    protected NormalNoise surfaceNoise;

    public NoiseMaterialSurfaceBuilder(Codec<SurfaceBuilderBaseConfiguration> codec) {
        super(codec);
    }

    public void apply(Random random, ChunkAccess chunkAccess, Biome biome, int i, int j, int k, double d, BlockState blockState, BlockState blockState2, int l, int m, long n, SurfaceBuilderBaseConfiguration surfaceBuilderBaseConfiguration) {
        BlockState blockState5;
        BlockState blockState6;
        if (this.getSteepMaterial() != null && this.isSteepTerrain(chunkAccess, i, j, this.getSteepMaterial())) {
            blockState5 = this.getSteepMaterial().getState();
            blockState6 = this.getSteepMaterial().getState();
        } else {
            blockState5 = this.getTopMaterial(surfaceBuilderBaseConfiguration, i, j);
            blockState6 = this.getMidMaterial(surfaceBuilderBaseConfiguration, i, j);
        }

        apply(random, chunkAccess, biome, i, j, k, d, blockState, blockState2, blockState5, blockState6, surfaceBuilderBaseConfiguration.getUnderwaterMaterial(), m);
    }

    protected BlockState getMaterial(double d, int i, int j, BlockState blockState, BlockState blockState2, double e, double f) {
        double g = this.surfaceNoise.getValue((double)i * d, 100.0, (double)j * d);
        BlockState blockState4;
        if (g >= e && g <= f) {
            blockState4 = blockState2;
        } else {
            blockState4 = blockState;
        }

        return blockState4;
    }

    public void initNoise(long l) {
        if (this.seed != l) {
            WorldgenRandom worldgenRandom = new WorldgenRandom(l);
            this.surfaceNoise = NormalNoise.create(worldgenRandom, -3, (double[])(1.0, 1.0, 1.0, 1.0));
        }

        this.seed = l;
    }

    public boolean isSteepTerrain(ChunkAccess chunkAccess, int i, int j, SteepMaterial steepMaterial) {
        int k = true;
        int l = true;
        int m = i & 15;
        int n = j & 15;
        int t;
        int u;
        int v;
        int w;
        int x;
        if (steepMaterial.hasNorthSlopes() || steepMaterial.hasSouthSlopes()) {
            t = Math.max(n - 1, 0);
            u = Math.min(n + 1, 15);
            v = chunkAccess.getHeight(Heightmap.Types.WORLD_SURFACE_WG, m, t);
            w = chunkAccess.getHeight(Heightmap.Types.WORLD_SURFACE_WG, m, u);
            x = v - w;
            if (steepMaterial.hasSouthSlopes() && x > 3) {
                return true;
            }

            if (steepMaterial.hasNorthSlopes() && -x > 3) {
                return true;
            }
        }

        if (!steepMaterial.hasEastSlopes() && !steepMaterial.hasWestSlopes()) {
            return false;
        } else {
            t = Math.max(m - 1, 0);
            u = Math.min(m + 1, 15);
            v = chunkAccess.getHeight(Heightmap.Types.WORLD_SURFACE_WG, t, n);
            w = chunkAccess.getHeight(Heightmap.Types.WORLD_SURFACE_WG, u, n);
            x = v - w;
            if (steepMaterial.hasEastSlopes() && x > 3) {
                return true;
            } else {
                return steepMaterial.hasWestSlopes() && -x > 3;
            }
        }
    }

    @Nullable
    protected abstract SteepMaterial getSteepMaterial();

    protected abstract BlockState getTopMaterial(SurfaceBuilderBaseConfiguration var1, int var2, int var3);

    protected abstract BlockState getMidMaterial(SurfaceBuilderBaseConfiguration var1, int var2, int var3);

    public static class SteepMaterial {
        private final BlockState state;
        private final boolean northSlopes;
        private final boolean southSlopes;
        private final boolean westSlopes;
        private final boolean eastSlopes;

        public SteepMaterial(BlockState blockState, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
            this.state = blockState;
            this.northSlopes = bl;
            this.southSlopes = bl2;
            this.westSlopes = bl3;
            this.eastSlopes = bl4;
        }

        public BlockState getState() {
            return this.state;
        }

        public boolean hasNorthSlopes() {
            return this.northSlopes;
        }

        public boolean hasSouthSlopes() {
            return this.southSlopes;
        }

        public boolean hasWestSlopes() {
            return this.westSlopes;
        }

        public boolean hasEastSlopes() {
            return this.eastSlopes;
        }
    }
}

