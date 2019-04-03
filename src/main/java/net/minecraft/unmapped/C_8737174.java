package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.Utils;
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
import net.minecraft.world.chunk.WorldChunkSection;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.noise.PerlinNoise;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.StructureFeature;
import net.minecraft.world.gen.structure.StructurePiece;
import net.minecraft.world.gen.structure.StructureStart;

public abstract class C_8737174<T extends BaseChunkGeneratorSettings> extends AbstractChunkGenerator<T> {
    private static final float[] f_4427011 = Utils.make(new float[13824], fs -> {
        for (int i = 0; i < 24; i++) {
            for (int j = 0; j < 24; j++) {
                for (int k = 0; k < 24; k++) {
                    fs[i * 24 * 24 + j * 24 + k] = (float)m_0371025(j - 12, k - 12, i - 12);
                }
            }
        }
    });
    private static final BlockState f_4519587 = Blocks.AIR.defaultState();
    private final int f_7241701;
    private final int f_7731267;
    private final int f_6397894;
    private final int f_4338904;
    private final int f_0713020;
    protected final WorldGenRandom f_4890978;
    private final PerlinNoise f_8626124;
    private final PerlinNoise f_9277384;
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
        this.f_8626124 = new PerlinNoise(this.f_4890978, 16);
        this.f_9277384 = new PerlinNoise(this.f_4890978, 16);
        this.f_5928913 = new PerlinNoise(this.f_4890978, 8);
        this.f_7104838 = bl ? new PerlinSimplexNoise(this.f_4890978, 4) : new PerlinNoise(this.f_4890978, 4);
    }

    private double m_7007807(int i, int j, int k, double d, double e, double f, double g) {
        double h = 0.0;
        double l = 0.0;
        double m = 0.0;
        double n = 1.0;

        for (int o = 0; o < 16; o++) {
            double p = PerlinNoise.m_4639895(i * d * n);
            double q = PerlinNoise.m_4639895(j * e * n);
            double r = PerlinNoise.m_4639895(k * d * n);
            double s = e * n;
            h += this.f_8626124.m_7770552(o).m_1370863(p, q, r, s, j * s) / n;
            l += this.f_9277384.m_7770552(o).m_1370863(p, q, r, s, j * s) / n;
            if (o < 8) {
                m += this.f_5928913
                        .m_7770552(o)
                        .m_1370863(PerlinNoise.m_4639895(i * f * n), PerlinNoise.m_4639895(j * g * n), PerlinNoise.m_4639895(k * f * n), g * n, j * g * n)
                    / n;
            }

            n /= 2.0;
        }

        return MathHelper.clampedLerp(h / 512.0, l / 512.0, (m / 10.0 + 1.0) / 2.0);
    }

    protected double[] m_0751039(int i, int j) {
        double[] ds = new double[this.f_4338904 + 1];
        this.m_0245893(ds, i, j);
        return ds;
    }

    protected void m_9321027(double[] ds, int i, int j, double d, double e, double f, double g, int k, int l) {
        double[] es = this.m_8210015(i, j);
        double h = es[0];
        double m = es[1];
        double n = this.m_5701211();
        double o = this.m_9377039();

        for (int p = 0; p < this.m_6373832(); p++) {
            double q = this.m_7007807(i, p, j, d, e, f, g);
            q -= this.m_7755795(h, m, p);
            if (p > n) {
                q = MathHelper.clampedLerp(q, l, (p - n) / k);
            } else if (p < o) {
                q = MathHelper.clampedLerp(q, -30.0, (o - p) / (o - 1.0));
            }

            ds[p] = q;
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

    @Override
    public int m_4186031(int i, int j, HeightMap.Type type) {
        int k = Math.floorDiv(i, this.f_7731267);
        int l = Math.floorDiv(j, this.f_7731267);
        int m = Math.floorMod(i, this.f_7731267);
        int n = Math.floorMod(j, this.f_7731267);
        double d = (double)m / this.f_7731267;
        double e = (double)n / this.f_7731267;
        double[][] ds = new double[][]{this.m_0751039(k, l), this.m_0751039(k, l + 1), this.m_0751039(k + 1, l), this.m_0751039(k + 1, l + 1)};
        int o = this.m_6907383();

        for (int p = this.f_4338904 - 1; p >= 0; p--) {
            double f = ds[0][p];
            double g = ds[1][p];
            double h = ds[2][p];
            double q = ds[3][p];
            double r = ds[0][p + 1];
            double s = ds[1][p + 1];
            double t = ds[2][p + 1];
            double u = ds[3][p + 1];

            for (int v = this.f_7241701 - 1; v >= 0; v--) {
                double w = (double)v / this.f_7241701;
                double x = MathHelper.m_7304439(w, d, e, f, r, h, t, g, s, q, u);
                int y = p * this.f_7241701 + v;
                if (x > 0.0 || y < o) {
                    BlockState blockState;
                    if (x > 0.0) {
                        blockState = this.f_7860996;
                    } else {
                        blockState = this.f_2634872;
                    }

                    if (type.m_0461588().test(blockState)) {
                        return y + 1;
                    }
                }
            }
        }

        return 0;
    }

    protected abstract void m_0245893(double[] ds, int i, int j);

    public int m_6373832() {
        return this.f_4338904 + 1;
    }

    @Override
    public void m_6667540(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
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
                        this.m_6907383(),
                        this.world.getSeed()
                    );
            }
        }

        this.m_7501177(chunkAccess, worldGenRandom);
    }

    protected void m_7501177(ChunkAccess chunkAccess, Random random) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int i = chunkAccess.getPos().getMinBlockPosX();
        int j = chunkAccess.getPos().getMinBlockPosZ();
        T baseChunkGeneratorSettings = this.m_0080754();
        int k = baseChunkGeneratorSettings.m_7421538();
        int l = baseChunkGeneratorSettings.m_3744952();

        for (BlockPos blockPos : BlockPos.iterateRegion(i, 0, j, i + 15, 0, j + 15)) {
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

    @Override
    public void m_6318238(WorldAccess worldAccess, ChunkAccess chunkAccess) {
        int i = this.m_6907383();
        ObjectList<C_5110042> objectList = new ObjectArrayList<>(10);
        ObjectList<C_6425454> objectList2 = new ObjectArrayList<>(32);
        ChunkPos chunkPos = chunkAccess.getPos();
        int j = chunkPos.x;
        int k = chunkPos.z;
        int l = j << 4;
        int m = k << 4;

        for (StructureFeature<?> structureFeature : Feature.f_8194079) {
            String string = structureFeature.getName();
            LongIterator longIterator = chunkAccess.getStructureReferences(string).iterator();

            while (longIterator.hasNext()) {
                long n = longIterator.nextLong();
                ChunkPos chunkPos2 = new ChunkPos(n);
                ChunkAccess chunkAccess2 = worldAccess.m_0668165(chunkPos2.x, chunkPos2.z);
                StructureStart structureStart = chunkAccess2.getStructureStart(string);
                if (structureStart != null && structureStart.m_7468581()) {
                    for (StructurePiece structurePiece : structureStart.getPieces()) {
                        if (structurePiece.m_3199050(chunkPos, 12) && structurePiece instanceof C_5110042) {
                            C_5110042 c_5110042 = (C_5110042)structurePiece;
                            C_6553606.C_2272876 c_2272876 = c_5110042.m_8508731().m_9779435();
                            if (c_2272876 == C_6553606.C_2272876.f_0822411) {
                                objectList.add(c_5110042);
                            }

                            for (C_6425454 c_6425454 : c_5110042.m_2092457()) {
                                int o = c_6425454.m_3638328();
                                int p = c_6425454.m_5018070();
                                if (o > l - 12 && p > m - 12 && o < l + 15 + 12 && p < m + 15 + 12) {
                                    objectList2.add(c_6425454);
                                }
                            }
                        }
                    }
                }
            }
        }

        double[][][] ds = new double[2][this.f_0713020 + 1][this.f_4338904 + 1];

        for (int q = 0; q < this.f_0713020 + 1; q++) {
            ds[0][q] = new double[this.f_4338904 + 1];
            this.m_0245893(ds[0][q], j * this.f_6397894, k * this.f_0713020 + q);
            ds[1][q] = new double[this.f_4338904 + 1];
        }

        ProtoChunk protoChunk = (ProtoChunk)chunkAccess;
        HeightMap heightMap = protoChunk.getHeightMap(HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
        HeightMap heightMap2 = protoChunk.getHeightMap(HeightMap.Type.WORLD_SURFACE_WORLDGEN);
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        ObjectListIterator<C_5110042> objectListIterator = objectList.iterator();
        ObjectListIterator<C_6425454> objectListIterator2 = objectList2.iterator();

        for (int r = 0; r < this.f_6397894; r++) {
            for (int s = 0; s < this.f_0713020 + 1; s++) {
                this.m_0245893(ds[1][s], j * this.f_6397894 + r + 1, k * this.f_0713020 + s);
            }

            for (int t = 0; t < this.f_0713020; t++) {
                WorldChunkSection worldChunkSection = protoChunk.m_8282101(15);
                worldChunkSection.m_4390917();

                for (int u = this.f_4338904 - 1; u >= 0; u--) {
                    double d = ds[0][t][u];
                    double e = ds[0][t + 1][u];
                    double f = ds[1][t][u];
                    double g = ds[1][t + 1][u];
                    double h = ds[0][t][u + 1];
                    double v = ds[0][t + 1][u + 1];
                    double w = ds[1][t][u + 1];
                    double x = ds[1][t + 1][u + 1];

                    for (int y = this.f_7241701 - 1; y >= 0; y--) {
                        int z = u * this.f_7241701 + y;
                        int ab = z & 15;
                        int bb = z >> 4;
                        if (worldChunkSection.getOffsetY() >> 4 != bb) {
                            worldChunkSection.m_2872366();
                            worldChunkSection = protoChunk.m_8282101(bb);
                            worldChunkSection.m_4390917();
                        }

                        double cb = (double)y / this.f_7241701;
                        double db = MathHelper.m_4848186(cb, d, h);
                        double eb = MathHelper.m_4848186(cb, f, w);
                        double fb = MathHelper.m_4848186(cb, e, v);
                        double gb = MathHelper.m_4848186(cb, g, x);

                        for (int hb = 0; hb < this.f_7731267; hb++) {
                            int ib = l + r * this.f_7731267 + hb;
                            int jb = ib & 15;
                            double kb = (double)hb / this.f_7731267;
                            double lb = MathHelper.m_4848186(kb, db, eb);
                            double mb = MathHelper.m_4848186(kb, fb, gb);

                            for (int nb = 0; nb < this.f_7731267; nb++) {
                                int ob = m + t * this.f_7731267 + nb;
                                int pb = ob & 15;
                                double qb = (double)nb / this.f_7731267;
                                double rb = MathHelper.m_4848186(qb, lb, mb);
                                double sb = MathHelper.clamp(rb / 200.0, -1.0, 1.0);
                                sb = sb / 2.0 - sb * sb * sb / 24.0;

                                while (objectListIterator.hasNext()) {
                                    C_5110042 c_51100422 = objectListIterator.next();
                                    StructureBox structureBox = c_51100422.getBounds();
                                    int tb = Math.max(0, Math.max(structureBox.minX - ib, ib - structureBox.maxX));
                                    int ub = z - (structureBox.minY + c_51100422.m_1922508());
                                    int vb = Math.max(0, Math.max(structureBox.minZ - ob, ob - structureBox.maxZ));
                                    sb += m_6517836(tb, ub, vb) * 0.8;
                                }

                                objectListIterator.back(objectList.size());

                                while (objectListIterator2.hasNext()) {
                                    C_6425454 c_64254542 = objectListIterator2.next();
                                    int wb = ib - c_64254542.m_3638328();
                                    int xb = z - c_64254542.m_2716753();
                                    int yb = ob - c_64254542.m_5018070();
                                    sb += m_6517836(wb, xb, yb) * 0.4;
                                }

                                objectListIterator2.back(objectList2.size());
                                BlockState blockState;
                                if (sb > 0.0) {
                                    blockState = this.f_7860996;
                                } else if (z < i) {
                                    blockState = this.f_2634872;
                                } else {
                                    blockState = f_4519587;
                                }

                                if (blockState != f_4519587) {
                                    if (blockState.getLight() != 0) {
                                        mutable.set(ib, z, ob);
                                        protoChunk.addLight(mutable);
                                    }

                                    worldChunkSection.setBlockState(jb, ab, pb, blockState, false);
                                    heightMap.update(jb, z, pb, blockState);
                                    heightMap2.update(jb, z, pb, blockState);
                                }
                            }
                        }
                    }
                }

                worldChunkSection.m_2872366();
            }

            double[][] es = ds[0];
            ds[0] = ds[1];
            ds[1] = es;
        }
    }

    private static double m_6517836(int i, int j, int k) {
        int l = i + 12;
        int m = j + 12;
        int n = k + 12;
        if (l < 0 || l >= 24) {
            return 0.0;
        } else if (m < 0 || m >= 24) {
            return 0.0;
        } else {
            return n >= 0 && n < 24 ? f_4427011[n * 24 * 24 + l * 24 + m] : 0.0;
        }
    }

    private static double m_0371025(int i, int j, int k) {
        double d = i * i + k * k;
        double e = j + 0.5;
        double f = e * e;
        double g = Math.pow(Math.E, -(f / 16.0 + d / 16.0));
        double h = -e * MathHelper.fastInvSqrt(f / 2.0 + d / 2.0) / 2.0;
        return h * g;
    }
}

