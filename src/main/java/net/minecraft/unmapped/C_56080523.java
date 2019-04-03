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

public abstract class C_56080523<T extends BaseChunkGeneratorSettings> extends AbstractChunkGenerator<T> {
    private static final float[] f_04255284 = Utils.make(new float[13824], fs -> {
        for (int i = 0; i < 24; i++) {
            for (int j = 0; j < 24; j++) {
                for (int k = 0; k < 24; k++) {
                    fs[i * 24 * 24 + j * 24 + k] = (float)m_22289035(j - 12, k - 12, i - 12);
                }
            }
        }
    });
    private static final BlockState f_90637483 = Blocks.AIR.defaultState();
    private final int f_86610457;
    private final int f_63109795;
    private final int f_36349807;
    private final int f_98344979;
    private final int f_01144286;
    protected final WorldGenRandom f_57077007;
    private final PerlinNoise f_91649629;
    private final PerlinNoise f_84154581;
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
        this.f_91649629 = new PerlinNoise(this.f_57077007, 16);
        this.f_84154581 = new PerlinNoise(this.f_57077007, 16);
        this.f_86205790 = new PerlinNoise(this.f_57077007, 8);
        this.f_67765142 = bl ? new PerlinSimplexNoise(this.f_57077007, 4) : new PerlinNoise(this.f_57077007, 4);
    }

    private double m_16191179(int i, int j, int k, double d, double e, double f, double g) {
        double h = 0.0;
        double l = 0.0;
        double m = 0.0;
        double n = 1.0;

        for (int o = 0; o < 16; o++) {
            double p = PerlinNoise.m_56636088(i * d * n);
            double q = PerlinNoise.m_56636088(j * e * n);
            double r = PerlinNoise.m_56636088(k * d * n);
            double s = e * n;
            h += this.f_91649629.m_72972050(o).m_68123058(p, q, r, s, j * s) / n;
            l += this.f_84154581.m_72972050(o).m_68123058(p, q, r, s, j * s) / n;
            if (o < 8) {
                m += this.f_86205790
                        .m_72972050(o)
                        .m_68123058(PerlinNoise.m_56636088(i * f * n), PerlinNoise.m_56636088(j * g * n), PerlinNoise.m_56636088(k * f * n), g * n, j * g * n)
                    / n;
            }

            n /= 2.0;
        }

        return MathHelper.clampedLerp(h / 512.0, l / 512.0, (m / 10.0 + 1.0) / 2.0);
    }

    protected double[] m_11929466(int i, int j) {
        double[] ds = new double[this.f_98344979 + 1];
        this.m_05656948(ds, i, j);
        return ds;
    }

    protected void m_78706107(double[] ds, int i, int j, double d, double e, double f, double g, int k, int l) {
        double[] es = this.m_00697703(i, j);
        double h = es[0];
        double m = es[1];
        double n = this.m_68227288();
        double o = this.m_02827030();

        for (int p = 0; p < this.m_87865331(); p++) {
            double q = this.m_16191179(i, p, j, d, e, f, g);
            q -= this.m_00229075(h, m, p);
            if (p > n) {
                q = MathHelper.clampedLerp(q, l, (p - n) / k);
            } else if (p < o) {
                q = MathHelper.clampedLerp(q, -30.0, (o - p) / (o - 1.0));
            }

            ds[p] = q;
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

    @Override
    public int m_07203520(int i, int j, HeightMap.Type type) {
        int k = Math.floorDiv(i, this.f_63109795);
        int l = Math.floorDiv(j, this.f_63109795);
        int m = Math.floorMod(i, this.f_63109795);
        int n = Math.floorMod(j, this.f_63109795);
        double d = (double)m / this.f_63109795;
        double e = (double)n / this.f_63109795;
        double[][] ds = new double[][]{this.m_11929466(k, l), this.m_11929466(k, l + 1), this.m_11929466(k + 1, l), this.m_11929466(k + 1, l + 1)};
        int o = this.m_11324881();

        for (int p = this.f_98344979 - 1; p >= 0; p--) {
            double f = ds[0][p];
            double g = ds[1][p];
            double h = ds[2][p];
            double q = ds[3][p];
            double r = ds[0][p + 1];
            double s = ds[1][p + 1];
            double t = ds[2][p + 1];
            double u = ds[3][p + 1];

            for (int v = this.f_86610457 - 1; v >= 0; v--) {
                double w = (double)v / this.f_86610457;
                double x = MathHelper.m_68862827(w, d, e, f, r, h, t, g, s, q, u);
                int y = p * this.f_86610457 + v;
                if (x > 0.0 || y < o) {
                    BlockState blockState;
                    if (x > 0.0) {
                        blockState = this.f_32998530;
                    } else {
                        blockState = this.f_20712294;
                    }

                    if (type.m_55058504().test(blockState)) {
                        return y + 1;
                    }
                }
            }
        }

        return 0;
    }

    protected abstract void m_05656948(double[] ds, int i, int j);

    public int m_87865331() {
        return this.f_98344979 + 1;
    }

    @Override
    public void m_64016995(ChunkAccess chunkAccess) {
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
                        this.m_11324881(),
                        this.world.getSeed()
                    );
            }
        }

        this.m_92782359(chunkAccess, worldGenRandom);
    }

    protected void m_92782359(ChunkAccess chunkAccess, Random random) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int i = chunkAccess.getPos().getMinBlockPosX();
        int j = chunkAccess.getPos().getMinBlockPosZ();
        T baseChunkGeneratorSettings = this.m_85794930();
        int k = baseChunkGeneratorSettings.m_60442598();
        int l = baseChunkGeneratorSettings.m_69170476();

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
    public void m_77550574(WorldAccess worldAccess, ChunkAccess chunkAccess) {
        int i = this.m_11324881();
        ObjectList<C_11783614> objectList = new ObjectArrayList<>(10);
        ObjectList<C_68695494> objectList2 = new ObjectArrayList<>(32);
        ChunkPos chunkPos = chunkAccess.getPos();
        int j = chunkPos.x;
        int k = chunkPos.z;
        int l = j << 4;
        int m = k << 4;

        for (StructureFeature<?> structureFeature : Feature.f_79740750) {
            String string = structureFeature.getName();
            LongIterator longIterator = chunkAccess.getStructureReferences(string).iterator();

            while (longIterator.hasNext()) {
                long n = longIterator.nextLong();
                ChunkPos chunkPos2 = new ChunkPos(n);
                ChunkAccess chunkAccess2 = worldAccess.m_94964779(chunkPos2.x, chunkPos2.z);
                StructureStart structureStart = chunkAccess2.getStructureStart(string);
                if (structureStart != null && structureStart.m_42672907()) {
                    for (StructurePiece structurePiece : structureStart.getPieces()) {
                        if (structurePiece.m_05144376(chunkPos, 12) && structurePiece instanceof C_11783614) {
                            C_11783614 c_11783614 = (C_11783614)structurePiece;
                            C_79288707.C_47227365 c_47227365 = c_11783614.m_21767219().m_16441734();
                            if (c_47227365 == C_79288707.C_47227365.RIGID) {
                                objectList.add(c_11783614);
                            }

                            for (C_68695494 c_68695494 : c_11783614.m_83775841()) {
                                int o = c_68695494.m_76371300();
                                int p = c_68695494.m_51404117();
                                if (o > l - 12 && p > m - 12 && o < l + 15 + 12 && p < m + 15 + 12) {
                                    objectList2.add(c_68695494);
                                }
                            }
                        }
                    }
                }
            }
        }

        double[][][] ds = new double[2][this.f_01144286 + 1][this.f_98344979 + 1];

        for (int q = 0; q < this.f_01144286 + 1; q++) {
            ds[0][q] = new double[this.f_98344979 + 1];
            this.m_05656948(ds[0][q], j * this.f_36349807, k * this.f_01144286 + q);
            ds[1][q] = new double[this.f_98344979 + 1];
        }

        ProtoChunk protoChunk = (ProtoChunk)chunkAccess;
        HeightMap heightMap = protoChunk.getHeightMap(HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
        HeightMap heightMap2 = protoChunk.getHeightMap(HeightMap.Type.WORLD_SURFACE_WORLDGEN);
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        ObjectListIterator<C_11783614> objectListIterator = objectList.iterator();
        ObjectListIterator<C_68695494> objectListIterator2 = objectList2.iterator();

        for (int r = 0; r < this.f_36349807; r++) {
            for (int s = 0; s < this.f_01144286 + 1; s++) {
                this.m_05656948(ds[1][s], j * this.f_36349807 + r + 1, k * this.f_01144286 + s);
            }

            for (int t = 0; t < this.f_01144286; t++) {
                WorldChunkSection worldChunkSection = protoChunk.m_45008824(15);
                worldChunkSection.m_16509431();

                for (int u = this.f_98344979 - 1; u >= 0; u--) {
                    double d = ds[0][t][u];
                    double e = ds[0][t + 1][u];
                    double f = ds[1][t][u];
                    double g = ds[1][t + 1][u];
                    double h = ds[0][t][u + 1];
                    double v = ds[0][t + 1][u + 1];
                    double w = ds[1][t][u + 1];
                    double x = ds[1][t + 1][u + 1];

                    for (int y = this.f_86610457 - 1; y >= 0; y--) {
                        int z = u * this.f_86610457 + y;
                        int ab = z & 15;
                        int bb = z >> 4;
                        if (worldChunkSection.getOffsetY() >> 4 != bb) {
                            worldChunkSection.m_74073473();
                            worldChunkSection = protoChunk.m_45008824(bb);
                            worldChunkSection.m_16509431();
                        }

                        double cb = (double)y / this.f_86610457;
                        double db = MathHelper.m_23874002(cb, d, h);
                        double eb = MathHelper.m_23874002(cb, f, w);
                        double fb = MathHelper.m_23874002(cb, e, v);
                        double gb = MathHelper.m_23874002(cb, g, x);

                        for (int hb = 0; hb < this.f_63109795; hb++) {
                            int ib = l + r * this.f_63109795 + hb;
                            int jb = ib & 15;
                            double kb = (double)hb / this.f_63109795;
                            double lb = MathHelper.m_23874002(kb, db, eb);
                            double mb = MathHelper.m_23874002(kb, fb, gb);

                            for (int nb = 0; nb < this.f_63109795; nb++) {
                                int ob = m + t * this.f_63109795 + nb;
                                int pb = ob & 15;
                                double qb = (double)nb / this.f_63109795;
                                double rb = MathHelper.m_23874002(qb, lb, mb);
                                double sb = MathHelper.clamp(rb / 200.0, -1.0, 1.0);
                                sb = sb / 2.0 - sb * sb * sb / 24.0;

                                while (objectListIterator.hasNext()) {
                                    C_11783614 c_117836142 = objectListIterator.next();
                                    StructureBox structureBox = c_117836142.getBounds();
                                    int tb = Math.max(0, Math.max(structureBox.minX - ib, ib - structureBox.maxX));
                                    int ub = z - (structureBox.minY + c_117836142.m_30064379());
                                    int vb = Math.max(0, Math.max(structureBox.minZ - ob, ob - structureBox.maxZ));
                                    sb += m_90567444(tb, ub, vb) * 0.8;
                                }

                                objectListIterator.back(objectList.size());

                                while (objectListIterator2.hasNext()) {
                                    C_68695494 c_686954942 = objectListIterator2.next();
                                    int wb = ib - c_686954942.m_76371300();
                                    int xb = z - c_686954942.m_63194268();
                                    int yb = ob - c_686954942.m_51404117();
                                    sb += m_90567444(wb, xb, yb) * 0.4;
                                }

                                objectListIterator2.back(objectList2.size());
                                BlockState blockState;
                                if (sb > 0.0) {
                                    blockState = this.f_32998530;
                                } else if (z < i) {
                                    blockState = this.f_20712294;
                                } else {
                                    blockState = f_90637483;
                                }

                                if (blockState != f_90637483) {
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

                worldChunkSection.m_74073473();
            }

            double[][] es = ds[0];
            ds[0] = ds[1];
            ds[1] = es;
        }
    }

    private static double m_90567444(int i, int j, int k) {
        int l = i + 12;
        int m = j + 12;
        int n = k + 12;
        if (l < 0 || l >= 24) {
            return 0.0;
        } else if (m < 0 || m >= 24) {
            return 0.0;
        } else {
            return n >= 0 && n < 24 ? f_04255284[n * 24 * 24 + l * 24 + m] : 0.0;
        }
    }

    private static double m_22289035(int i, int j, int k) {
        double d = i * i + k * k;
        double e = j + 0.5;
        double f = e * e;
        double g = Math.pow(Math.E, -(f / 16.0 + d / 16.0));
        double h = -e * MathHelper.fastInvSqrt(f / 2.0 + d / 2.0) / 2.0;
        return h * g;
    }
}

