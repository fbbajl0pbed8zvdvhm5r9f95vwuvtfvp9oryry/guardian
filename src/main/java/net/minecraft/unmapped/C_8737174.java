package net.minecraft.unmapped;

import java.util.BitSet;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.noise.PerlinNoise;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;

public abstract class C_8737174<T extends BaseChunkGeneratorSettings> extends AbstractChunkGenerator<T> {
    private final int f_7241701;
    private final int f_7731267;
    private final int f_6397894;
    private final int f_4338904;
    private final int f_0713020;
    protected final WorldGenRandom f_4890978;
    private final PerlinNoise f_9277384;
    private final PerlinNoise f_8626124;
    private final PerlinNoise f_5928913;
    private final C_6457187 f_7104838;
    protected final BlockState f_7860996;
    protected final BlockState f_2634872;

    public C_8737174(WorldAccess worldAccess, BiomeSource biomeSource, int i, int j, int k, T baseChunkGeneratorSettings, boolean bl) {
        super(worldAccess, biomeSource, baseChunkGeneratorSettings);
        this.f_7241701 = j;
        this.f_7731267 = i;
        this.f_7860996 = baseChunkGeneratorSettings.getDefaultBlock();
        this.f_2634872 = baseChunkGeneratorSettings.getDefaultFluid();
        this.f_6397894 = 16 / this.f_7731267;
        this.f_4338904 = k / this.f_7241701;
        this.f_0713020 = 16 / this.f_7731267;
        this.f_4890978 = new WorldGenRandom(this.seed);
        this.f_9277384 = new PerlinNoise(this.f_4890978, 16);
        this.f_8626124 = new PerlinNoise(this.f_4890978, 16);
        this.f_5928913 = new PerlinNoise(this.f_4890978, 8);
        this.f_7104838 = bl ? new PerlinSimplexNoise(this.f_4890978, 4) : new PerlinNoise(this.f_4890978, 4);
    }

    private double m_7007807(int i, int j, int k, double d, double e, double f, double g) {
        double h = this.f_9277384.m_1554066(i * d, j * e, k * d, e, j * e, false);
        double l = this.f_8626124.m_1554066(i * d, j * e, k * d, e, j * e, false);
        double m = this.f_5928913.m_1554066(i * f, j * g, k * f, g, j * g, false);
        return MathHelper.clampedLerp(h / 512.0, l / 512.0, (m / 10.0 + 1.0) / 2.0);
    }

    @Override
    protected void generate(int i, int j, ChunkAccess chunkAccess) {
        BitSet bitSet = chunkAccess.getNoiseMask();
        int[] is = new int[256];
        this.m_6715694(i, j, bitSet, is);
        HeightMap heightMap = ((ProtoChunk)chunkAccess).addHeightMap(HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
        HeightMap heightMap2 = ((ProtoChunk)chunkAccess).addHeightMap(HeightMap.Type.WORLD_SURFACE_WORLDGEN);
        int k = this.m_6907383(this.world);

        for (int l = 0; l < 16; l++) {
            for (int m = 0; m < 16; m++) {
                int n = is[m + l * 16];
                heightMap.update(l, n, m, this.f_7860996);
                if (n < k) {
                    heightMap2.update(l, k - 1, m, this.f_2634872);
                } else {
                    heightMap2.update(l, n, m, this.f_7860996);
                }
            }
        }
    }

    protected double[] m_0751039(int i, int j) {
        double[] ds = new double[this.f_4338904 + 1];
        this.m_0245893(ds, 0, i, j);
        return ds;
    }

    protected void m_9321027(double[] ds, int i, int j, int k, double d, double e, double f, double g, int l, int m) {
        double[] es = this.m_8210015(j, k);
        double h = es[0];
        double n = es[1];
        double o = this.m_5701211();
        double p = this.m_9377039();

        for (int q = 0; q < this.m_6373832(); q++) {
            double r = this.m_7007807(j, q, k, d, e, f, g);
            r -= this.m_7755795(h, n, q);
            if (q > o) {
                r = MathHelper.clampedLerp(r, m, (q - o) / l);
            } else if (q < p) {
                r = MathHelper.clampedLerp(r, -30.0, (p - q) / (p - 1.0));
            }

            ds[i + q] = r;
        }
    }

    protected abstract double[] m_8210015(int i, int j);

    protected abstract double m_7755795(double d, double e, int i);

    protected double m_5701211() {
        return this.m_6373832() - 4;
    }

    protected double m_9377039() {
        return 0.0;
    }

    private void m_6715694(int i, int j, BitSet bitSet, int[] is) {
        double[][][] ds = new double[2][this.f_0713020 + 1][this.f_4338904 + 1];

        for (int k = 0; k < this.f_0713020 + 1; k++) {
            ds[0][k] = this.m_0751039(i * this.f_6397894, j * this.f_0713020 + k);
            ds[1][k] = new double[this.f_4338904 + 1];
        }

        for (int l = 0; l < this.f_6397894; l++) {
            for (int m = 0; m < this.f_0713020 + 1; m++) {
                this.m_0245893(ds[1][m], 0, i * this.f_6397894 + l + 1, j * this.f_0713020 + m);
            }

            for (int n = 0; n < this.f_0713020; n++) {
                for (int o = 0; o < this.f_4338904; o++) {
                    double d = ds[0][n][o];
                    double e = ds[0][n + 1][o];
                    double f = ds[1][n][o];
                    double g = ds[1][n + 1][o];
                    double h = ds[0][n][o + 1];
                    double p = ds[0][n + 1][o + 1];
                    double q = ds[1][n][o + 1];
                    double r = ds[1][n + 1][o + 1];

                    for (int s = 0; s < this.f_7241701; s++) {
                        double t = (double)s / this.f_7241701;
                        double u = MathHelper.m_4848186(t, d, h);
                        double v = MathHelper.m_4848186(t, f, q);
                        double w = MathHelper.m_4848186(t, e, p);
                        double x = MathHelper.m_4848186(t, g, r);

                        for (int y = 0; y < this.f_7731267; y++) {
                            double z = (double)y / this.f_7731267;
                            double ab = MathHelper.m_4848186(z, u, v);
                            double bb = MathHelper.m_4848186(z, w, x);

                            for (int cb = 0; cb < this.f_7731267; cb++) {
                                double db = (double)cb / this.f_7731267;
                                double eb = MathHelper.m_4848186(db, ab, bb);
                                if (eb > 0.0) {
                                    int fb = l * this.f_7731267 + y;
                                    int gb = o * this.f_7241701 + s;
                                    int hb = n * this.f_7731267 + cb;
                                    bitSet.set(fb | hb << 4 | gb << 8);
                                    is[hb + fb * 16] = gb;
                                }
                            }
                        }
                    }
                }
            }

            double[][] es = ds[0];
            ds[0] = ds[1];
            ds[1] = es;
        }
    }

    @Override
    public int m_4186031(int i, int j, HeightMap.Type type) {
        int k = Math.floorDiv(i, this.f_7731267);
        int l = Math.floorDiv(j, this.f_7731267);
        int m = Math.floorMod(i, this.f_7731267);
        int n = Math.floorMod(j, this.f_7731267);
        double d = (double)m / this.f_7731267;
        double e = (double)n / this.f_7731267;
        double[][] ds = new double[][]{this.m_0751039(k, l), this.m_0751039(k, l + 1), this.m_0751039(k + 1, l), this.m_0751039(k + 1, l + 1)};
        int o = -1;

        for (int p = 0; p < this.f_4338904; p++) {
            double f = ds[0][p];
            double g = ds[1][p];
            double h = ds[2][p];
            double q = ds[3][p];
            double r = ds[0][p + 1];
            double s = ds[1][p + 1];
            double t = ds[2][p + 1];
            double u = ds[3][p + 1];

            for (int v = 0; v < this.f_7241701; v++) {
                double w = (double)v / this.f_7241701;
                double x = MathHelper.m_7304439(w, d, e, f, r, h, t, g, s, q, u);
                if (x > 0.0) {
                    int y = p * this.f_7241701 + v;
                    if (type.m_0461588()
                        .test(type == HeightMap.Type.WORLD_SURFACE_WORLDGEN ? this.f_7860996 : this.f_2634872, C_1379403.f_4875439, BlockPos.ORIGIN)) {
                        o = Math.max(o, y);
                    }
                }
            }
        }

        return o + 1;
    }

    protected abstract void m_0245893(double[] ds, int i, int j, int k);

    public int m_6373832() {
        return this.f_4338904 + 1;
    }

    @Override
    public void m_6667540(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        this.m_6318238(chunkAccess);
        chunkAccess.removeNoiseMask();
        WorldGenRandom worldGenRandom = new WorldGenRandom();
        worldGenRandom.setBaseChunkSeed(i, j);
        ChunkPos chunkPos2 = chunkAccess.getPos();
        int k = chunkPos2.getMinBlockPosX();
        int l = chunkPos2.getMinBlockPosZ();
        double d = 0.0625;
        Biome[] biomes = chunkAccess.getBiomes();

        for (int m = 0; m < 16; m++) {
            for (int n = 0; n < 16; n++) {
                int o = k + m;
                int p = l + n;
                int q = chunkAccess.getHeight(HeightMap.Type.WORLD_SURFACE_WORLDGEN, m, n) + 1;
                double e = this.f_7104838.m_3601754(o * 0.0625, p * 0.0625, 0.0625, m * 0.0625);
                biomes[n * 16 + m]
                    .buildSurfaces(
                        worldGenRandom,
                        chunkAccess,
                        o,
                        p,
                        q,
                        e,
                        this.m_0080754().getDefaultBlock(),
                        this.m_0080754().getDefaultFluid(),
                        63,
                        this.world.getSeed()
                    );
            }
        }

        this.m_7501177(chunkAccess, worldGenRandom);
        chunkAccess.addHeightMaps(HeightMap.Type.WORLD_SURFACE_WORLDGEN, HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
    }

    protected void m_7501177(ChunkAccess chunkAccess, Random random) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int i = chunkAccess.getPos().getMinBlockPosX();
        int j = chunkAccess.getPos().getMinBlockPosZ();
        T baseChunkGeneratorSettings = this.m_0080754();
        int k = baseChunkGeneratorSettings.m_7421538();
        int l = baseChunkGeneratorSettings.m_3744952();

        for (BlockPos blockPos : BlockPos.iterateRegion(i, 0, j, i + 16, 0, j + 16)) {
            if (l > 0) {
                for (int m = l; m >= l - 4; m--) {
                    if (m >= l - random.nextInt(5)) {
                        chunkAccess.setBlockState(mutable.set(blockPos.getX(), m, blockPos.getZ()), Blocks.BEDROCK.defaultState(), false);
                    }
                }
            }

            if (k < 256) {
                for (int n = k + 4; n >= k; n--) {
                    if (n <= k + random.nextInt(5)) {
                        chunkAccess.setBlockState(mutable.set(blockPos.getX(), n, blockPos.getZ()), Blocks.BEDROCK.defaultState(), false);
                    }
                }
            }
        }
    }
}

