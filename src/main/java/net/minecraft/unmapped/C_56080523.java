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

public abstract class C_56080523<T extends BaseChunkGeneratorSettings> extends AbstractChunkGenerator<T> {
    private final int f_86610457;
    private final int f_63109795;
    private final int f_36349807;
    private final int f_98344979;
    private final int f_01144286;
    protected final WorldGenRandom f_57077007;
    private final PerlinNoise f_84154581;
    private final PerlinNoise f_91649629;
    private final PerlinNoise f_86205790;
    private final C_03642095 f_67765142;
    protected final BlockState f_32998530;
    protected final BlockState f_20712294;

    public C_56080523(WorldAccess worldAccess, BiomeSource biomeSource, int i, int j, int k, T baseChunkGeneratorSettings, boolean bl) {
        super(worldAccess, biomeSource, baseChunkGeneratorSettings);
        this.f_86610457 = j;
        this.f_63109795 = i;
        this.f_32998530 = baseChunkGeneratorSettings.getDefaultBlock();
        this.f_20712294 = baseChunkGeneratorSettings.getDefaultFluid();
        this.f_36349807 = 16 / this.f_63109795;
        this.f_98344979 = k / this.f_86610457;
        this.f_01144286 = 16 / this.f_63109795;
        this.f_57077007 = new WorldGenRandom(this.seed);
        this.f_84154581 = new PerlinNoise(this.f_57077007, 16);
        this.f_91649629 = new PerlinNoise(this.f_57077007, 16);
        this.f_86205790 = new PerlinNoise(this.f_57077007, 8);
        this.f_67765142 = bl ? new PerlinSimplexNoise(this.f_57077007, 4) : new PerlinNoise(this.f_57077007, 4);
    }

    private double m_16191179(int i, int j, int k, double d, double e, double f, double g) {
        double h = this.f_84154581.m_30672920(i * d, j * e, k * d, e, j * e, false);
        double l = this.f_91649629.m_30672920(i * d, j * e, k * d, e, j * e, false);
        double m = this.f_86205790.m_30672920(i * f, j * g, k * f, g, j * g, false);
        return MathHelper.clampedLerp(h / 512.0, l / 512.0, (m / 10.0 + 1.0) / 2.0);
    }

    @Override
    protected void generate(int i, int j, ChunkAccess chunkAccess) {
        BitSet bitSet = chunkAccess.getNoiseMask();
        int[] is = new int[256];
        this.m_85893703(i, j, bitSet, is);
        HeightMap heightMap = ((ProtoChunk)chunkAccess).addHeightMap(HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
        HeightMap heightMap2 = ((ProtoChunk)chunkAccess).addHeightMap(HeightMap.Type.WORLD_SURFACE_WORLDGEN);
        int k = this.m_11324881(this.world);

        for (int l = 0; l < 16; l++) {
            for (int m = 0; m < 16; m++) {
                int n = is[m + l * 16];
                heightMap.update(l, n, m, this.f_32998530);
                if (n < k) {
                    heightMap2.update(l, k - 1, m, this.f_20712294);
                } else {
                    heightMap2.update(l, n, m, this.f_32998530);
                }
            }
        }
    }

    protected double[] m_11929466(int i, int j) {
        double[] ds = new double[this.f_98344979 + 1];
        this.m_05656948(ds, 0, i, j);
        return ds;
    }

    protected void m_78706107(double[] ds, int i, int j, int k, double d, double e, double f, double g, int l, int m) {
        double[] es = this.m_00697703(j, k);
        double h = es[0];
        double n = es[1];
        double o = this.m_68227288();
        double p = this.m_02827030();

        for (int q = 0; q < this.m_87865331(); q++) {
            double r = this.m_16191179(j, q, k, d, e, f, g);
            r -= this.m_00229075(h, n, q);
            if (q > o) {
                r = MathHelper.clampedLerp(r, m, (q - o) / l);
            } else if (q < p) {
                r = MathHelper.clampedLerp(r, -30.0, (p - q) / (p - 1.0));
            }

            ds[i + q] = r;
        }
    }

    protected abstract double[] m_00697703(int i, int j);

    protected abstract double m_00229075(double d, double e, int i);

    protected double m_68227288() {
        return this.m_87865331() - 4;
    }

    protected double m_02827030() {
        return 0.0;
    }

    private void m_85893703(int i, int j, BitSet bitSet, int[] is) {
        double[][][] ds = new double[2][this.f_01144286 + 1][this.f_98344979 + 1];

        for (int k = 0; k < this.f_01144286 + 1; k++) {
            ds[0][k] = this.m_11929466(i * this.f_36349807, j * this.f_01144286 + k);
            ds[1][k] = new double[this.f_98344979 + 1];
        }

        for (int l = 0; l < this.f_36349807; l++) {
            for (int m = 0; m < this.f_01144286 + 1; m++) {
                this.m_05656948(ds[1][m], 0, i * this.f_36349807 + l + 1, j * this.f_01144286 + m);
            }

            for (int n = 0; n < this.f_01144286; n++) {
                for (int o = 0; o < this.f_98344979; o++) {
                    double d = ds[0][n][o];
                    double e = ds[0][n + 1][o];
                    double f = ds[1][n][o];
                    double g = ds[1][n + 1][o];
                    double h = ds[0][n][o + 1];
                    double p = ds[0][n + 1][o + 1];
                    double q = ds[1][n][o + 1];
                    double r = ds[1][n + 1][o + 1];

                    for (int s = 0; s < this.f_86610457; s++) {
                        double t = (double)s / this.f_86610457;
                        double u = MathHelper.m_23874002(t, d, h);
                        double v = MathHelper.m_23874002(t, f, q);
                        double w = MathHelper.m_23874002(t, e, p);
                        double x = MathHelper.m_23874002(t, g, r);

                        for (int y = 0; y < this.f_63109795; y++) {
                            double z = (double)y / this.f_63109795;
                            double ab = MathHelper.m_23874002(z, u, v);
                            double bb = MathHelper.m_23874002(z, w, x);

                            for (int cb = 0; cb < this.f_63109795; cb++) {
                                double db = (double)cb / this.f_63109795;
                                double eb = MathHelper.m_23874002(db, ab, bb);
                                if (eb > 0.0) {
                                    int fb = l * this.f_63109795 + y;
                                    int gb = o * this.f_86610457 + s;
                                    int hb = n * this.f_63109795 + cb;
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
    public int m_07203520(int i, int j, HeightMap.Type type) {
        int k = Math.floorDiv(i, this.f_63109795);
        int l = Math.floorDiv(j, this.f_63109795);
        int m = Math.floorMod(i, this.f_63109795);
        int n = Math.floorMod(j, this.f_63109795);
        double d = (double)m / this.f_63109795;
        double e = (double)n / this.f_63109795;
        double[][] ds = new double[][]{this.m_11929466(k, l), this.m_11929466(k, l + 1), this.m_11929466(k + 1, l), this.m_11929466(k + 1, l + 1)};
        int o = -1;

        for (int p = 0; p < this.f_98344979; p++) {
            double f = ds[0][p];
            double g = ds[1][p];
            double h = ds[2][p];
            double q = ds[3][p];
            double r = ds[0][p + 1];
            double s = ds[1][p + 1];
            double t = ds[2][p + 1];
            double u = ds[3][p + 1];

            for (int v = 0; v < this.f_86610457; v++) {
                double w = (double)v / this.f_86610457;
                double x = MathHelper.m_68862827(w, d, e, f, r, h, t, g, s, q, u);
                if (x > 0.0) {
                    int y = p * this.f_86610457 + v;
                    if (type.m_55058504()
                        .test(type == HeightMap.Type.WORLD_SURFACE_WORLDGEN ? this.f_32998530 : this.f_20712294, C_84658683.INSTANCE, BlockPos.ORIGIN)) {
                        o = Math.max(o, y);
                    }
                }
            }
        }

        return o + 1;
    }

    protected abstract void m_05656948(double[] ds, int i, int j, int k);

    public int m_87865331() {
        return this.f_98344979 + 1;
    }

    @Override
    public void m_64016995(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        this.m_77550574(chunkAccess);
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
                double e = this.f_67765142.m_57173269(o * 0.0625, p * 0.0625, 0.0625, m * 0.0625);
                biomes[n * 16 + m]
                    .buildSurfaces(
                        worldGenRandom,
                        chunkAccess,
                        o,
                        p,
                        q,
                        e,
                        this.m_85794930().getDefaultBlock(),
                        this.m_85794930().getDefaultFluid(),
                        63,
                        this.world.getSeed()
                    );
            }
        }

        this.m_92782359(chunkAccess, worldGenRandom);
        chunkAccess.addHeightMaps(HeightMap.Type.WORLD_SURFACE_WORLDGEN, HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
    }

    protected void m_92782359(ChunkAccess chunkAccess, Random random) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int i = chunkAccess.getPos().getMinBlockPosX();
        int j = chunkAccess.getPos().getMinBlockPosZ();
        T baseChunkGeneratorSettings = this.m_85794930();
        int k = baseChunkGeneratorSettings.m_60442598();
        int l = baseChunkGeneratorSettings.m_69170476();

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

