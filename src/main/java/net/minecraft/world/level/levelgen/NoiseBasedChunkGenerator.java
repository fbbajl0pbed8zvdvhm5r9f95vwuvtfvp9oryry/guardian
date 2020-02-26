package net.minecraft.world.level.levelgen;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.Iterator;
import java.util.Random;
import java.util.stream.IntStream;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.structures.JigsawJunction;
import net.minecraft.world.level.levelgen.feature.structures.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.synth.ImprovedNoise;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;
import net.minecraft.world.level.levelgen.synth.PerlinSimplexNoise;
import net.minecraft.world.level.levelgen.synth.SurfaceNoise;

public abstract class NoiseBasedChunkGenerator<T extends ChunkGeneratorSettings> extends ChunkGenerator<T> {
    private static final float[] BEARD_KERNEL = (float[])Util.make(new float[13824], (fs) -> {
        for(int i = 0; i < 24; ++i) {
            for(int j = 0; j < 24; ++j) {
                for(int k = 0; k < 24; ++k) {
                    fs[i * 24 * 24 + j * 24 + k] = (float)computeContribution(j - 12, k - 12, i - 12);
                }
            }
        }

    });
    private static final BlockState AIR;
    private final int chunkHeight;
    private final int chunkWidth;
    private final int chunkCountX;
    private final int chunkCountY;
    private final int chunkCountZ;
    protected final WorldgenRandom random;
    private final PerlinNoise minLimitPerlinNoise;
    private final PerlinNoise maxLimitPerlinNoise;
    private final PerlinNoise mainPerlinNoise;
    private final SurfaceNoise surfaceNoise;
    protected final BlockState defaultBlock;
    protected final BlockState defaultFluid;

    public NoiseBasedChunkGenerator(LevelAccessor levelAccessor, BiomeSource biomeSource, int i, int j, int k, T chunkGeneratorSettings, boolean bl) {
        super(levelAccessor, biomeSource, chunkGeneratorSettings);
        this.chunkHeight = j;
        this.chunkWidth = i;
        this.defaultBlock = chunkGeneratorSettings.getDefaultBlock();
        this.defaultFluid = chunkGeneratorSettings.getDefaultFluid();
        this.chunkCountX = 16 / this.chunkWidth;
        this.chunkCountY = k / this.chunkHeight;
        this.chunkCountZ = 16 / this.chunkWidth;
        this.random = new WorldgenRandom(this.seed);
        this.minLimitPerlinNoise = new PerlinNoise(this.random, IntStream.rangeClosed(-15, 0));
        this.maxLimitPerlinNoise = new PerlinNoise(this.random, IntStream.rangeClosed(-15, 0));
        this.mainPerlinNoise = new PerlinNoise(this.random, IntStream.rangeClosed(-7, 0));
        this.surfaceNoise = (SurfaceNoise)(bl ? new PerlinSimplexNoise(this.random, IntStream.rangeClosed(-3, 0)) : new PerlinNoise(this.random, IntStream.rangeClosed(-3, 0)));
    }

    private double sampleAndClampNoise(int i, int j, int k, double d, double e, double f, double g) {
        double h = 0.0;
        double l = 0.0;
        double m = 0.0;
        double n = 1.0;

        for(int o = 0; o < 16; ++o) {
            double p = PerlinNoise.wrap((double)i * d * n);
            double q = PerlinNoise.wrap((double)j * e * n);
            double r = PerlinNoise.wrap((double)k * d * n);
            double s = e * n;
            ImprovedNoise improvedNoise = this.minLimitPerlinNoise.getOctaveNoise(o);
            if (improvedNoise != null) {
                h += improvedNoise.noise(p, q, r, s, (double)j * s) / n;
            }

            ImprovedNoise improvedNoise2 = this.maxLimitPerlinNoise.getOctaveNoise(o);
            if (improvedNoise2 != null) {
                l += improvedNoise2.noise(p, q, r, s, (double)j * s) / n;
            }

            if (o < 8) {
                ImprovedNoise improvedNoise3 = this.mainPerlinNoise.getOctaveNoise(o);
                if (improvedNoise3 != null) {
                    m += improvedNoise3.noise(PerlinNoise.wrap((double)i * f * n), PerlinNoise.wrap((double)j * g * n), PerlinNoise.wrap((double)k * f * n), g * n, (double)j * g * n) / n;
                }
            }

            n /= 2.0;
        }

        return Mth.clampedLerp(h / 512.0, l / 512.0, (m / 10.0 + 1.0) / 2.0);
    }

    protected double[] makeAndFillNoiseColumn(int i, int j) {
        double[] ds = new double[this.chunkCountY + 1];
        this.fillNoiseColumn(ds, i, j);
        return ds;
    }

    protected void fillNoiseColumn(double[] ds, int i, int j, double d, double e, double f, double g, int k, int l) {
        double[] es = this.getDepthAndScale(i, j);
        double h = es[0];
        double m = es[1];
        double n = this.getTopSlideStart();
        double o = this.getBottomSlideStart();

        for(int p = 0; p < this.getNoiseSizeY(); ++p) {
            double q = this.sampleAndClampNoise(i, p, j, d, e, f, g);
            q -= this.getYOffset(h, m, p);
            if ((double)p > n) {
                q = Mth.clampedLerp(q, (double)l, ((double)p - n) / (double)k);
            } else if ((double)p < o) {
                q = Mth.clampedLerp(q, -30.0, (o - (double)p) / (o - 1.0));
            }

            ds[p] = q;
        }

    }

    protected abstract double[] getDepthAndScale(int var1, int var2);

    protected abstract double getYOffset(double var1, double var3, int var5);

    protected double getTopSlideStart() {
        return (double)(this.getNoiseSizeY() - 4);
    }

    protected double getBottomSlideStart() {
        return 0.0;
    }

    public int getBaseHeight(int i, int j, Heightmap.Types types) {
        int k = Math.floorDiv(i, this.chunkWidth);
        int l = Math.floorDiv(j, this.chunkWidth);
        int m = Math.floorMod(i, this.chunkWidth);
        int n = Math.floorMod(j, this.chunkWidth);
        double d = (double)m / (double)this.chunkWidth;
        double e = (double)n / (double)this.chunkWidth;
        double[][] ds = new double[][]{this.makeAndFillNoiseColumn(k, l), this.makeAndFillNoiseColumn(k, l + 1), this.makeAndFillNoiseColumn(k + 1, l), this.makeAndFillNoiseColumn(k + 1, l + 1)};
        int o = this.getSeaLevel();

        for(int p = this.chunkCountY - 1; p >= 0; --p) {
            double f = ds[0][p];
            double g = ds[1][p];
            double h = ds[2][p];
            double q = ds[3][p];
            double r = ds[0][p + 1];
            double s = ds[1][p + 1];
            double t = ds[2][p + 1];
            double u = ds[3][p + 1];

            for(int v = this.chunkHeight - 1; v >= 0; --v) {
                double w = (double)v / (double)this.chunkHeight;
                double x = Mth.lerp3(w, d, e, f, r, h, t, g, s, q, u);
                int y = p * this.chunkHeight + v;
                if (x > 0.0 || y < o) {
                    BlockState blockState2;
                    if (x > 0.0) {
                        blockState2 = this.defaultBlock;
                    } else {
                        blockState2 = this.defaultFluid;
                    }

                    if (types.isOpaque().test(blockState2)) {
                        return y + 1;
                    }
                }
            }
        }

        return 0;
    }

    protected abstract void fillNoiseColumn(double[] var1, int var2, int var3);

    public int getNoiseSizeY() {
        return this.chunkCountY + 1;
    }

    public void buildSurfaceAndBedrock(WorldGenRegion worldGenRegion, ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        WorldgenRandom worldgenRandom = new WorldgenRandom();
        worldgenRandom.setBaseChunkSeed(i, j);
        ChunkPos chunkPos2 = chunkAccess.getPos();
        int k = chunkPos2.getMinBlockX();
        int l = chunkPos2.getMinBlockZ();
        double d = 0.0625;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for(int m = 0; m < 16; ++m) {
            for(int n = 0; n < 16; ++n) {
                int o = k + m;
                int p = l + n;
                int q = chunkAccess.getHeight(Heightmap.Types.WORLD_SURFACE_WG, m, n) + 1;
                double e = this.surfaceNoise.getSurfaceNoiseValue((double)o * 0.0625, (double)p * 0.0625, 0.0625, (double)m * 0.0625) * 15.0;
                worldGenRegion.getBiome(mutableBlockPos.set(k + m, q, l + n)).buildSurfaceAt(worldgenRandom, chunkAccess, o, p, q, e, this.getSettings().getDefaultBlock(), this.getSettings().getDefaultFluid(), this.getSeaLevel(), this.level.getSeed());
            }
        }

        this.setBedrock(chunkAccess, worldgenRandom);
    }

    protected void setBedrock(ChunkAccess chunkAccess, Random random) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int i = chunkAccess.getPos().getMinBlockX();
        int j = chunkAccess.getPos().getMinBlockZ();
        T chunkGeneratorSettings = this.getSettings();
        int k = chunkGeneratorSettings.getBedrockFloorPosition();
        int l = chunkGeneratorSettings.getBedrockRoofPosition();
        Iterator var9 = BlockPos.betweenClosed(i, 0, j, i + 15, 0, j + 15).iterator();

        while(true) {
            BlockPos blockPos;
            int n;
            do {
                if (!var9.hasNext()) {
                    return;
                }

                blockPos = (BlockPos)var9.next();
                if (l > 0) {
                    for(n = l; n >= l - 4; --n) {
                        if (n >= l - random.nextInt(5)) {
                            chunkAccess.setBlockState(mutableBlockPos.set(blockPos.getX(), n, blockPos.getZ()), Blocks.BEDROCK.defaultBlockState(), false);
                        }
                    }
                }
            } while(k >= 256);

            for(n = k + 4; n >= k; --n) {
                if (n <= k + random.nextInt(5)) {
                    chunkAccess.setBlockState(mutableBlockPos.set(blockPos.getX(), n, blockPos.getZ()), Blocks.BEDROCK.defaultBlockState(), false);
                }
            }
        }
    }

    public void fillFromNoise(LevelAccessor levelAccessor, ChunkAccess chunkAccess) {
        int i = this.getSeaLevel();
        ObjectList<StructurePiece> objectList = new ObjectArrayList(10);
        ObjectList<JigsawJunction> objectList2 = new ObjectArrayList(32);
        ChunkPos chunkPos = chunkAccess.getPos();
        int j = chunkPos.x;
        int k = chunkPos.z;
        int l = j << 4;
        int m = k << 4;
        Iterator var11 = Feature.NOISE_AFFECTING_FEATURES.iterator();

        label185:
        while(var11.hasNext()) {
            StructureFeature<?> structureFeature = (StructureFeature)var11.next();
            String string = structureFeature.getFeatureName();
            LongIterator longIterator = chunkAccess.getReferencesForFeature(string).iterator();

            label183:
            while(true) {
                StructureStart structureStart;
                do {
                    do {
                        if (!longIterator.hasNext()) {
                            continue label185;
                        }

                        long n = longIterator.nextLong();
                        ChunkPos chunkPos2 = new ChunkPos(n);
                        ChunkAccess chunkAccess2 = levelAccessor.getChunk(chunkPos2.x, chunkPos2.z);
                        structureStart = chunkAccess2.getStartForFeature(string);
                    } while(structureStart == null);
                } while(!structureStart.isValid());

                Iterator var20 = structureStart.getPieces().iterator();

                while(true) {
                    while(true) {
                        StructurePiece structurePiece;
                        do {
                            if (!var20.hasNext()) {
                                continue label183;
                            }

                            structurePiece = (StructurePiece)var20.next();
                        } while(!structurePiece.isCloseToChunk(chunkPos, 12));

                        if (structurePiece instanceof PoolElementStructurePiece) {
                            PoolElementStructurePiece poolElementStructurePiece = (PoolElementStructurePiece)structurePiece;
                            StructureTemplatePool.Projection projection = poolElementStructurePiece.getElement().getProjection();
                            if (projection == StructureTemplatePool.Projection.RIGID) {
                                objectList.add(poolElementStructurePiece);
                            }

                            Iterator var24 = poolElementStructurePiece.getJunctions().iterator();

                            while(var24.hasNext()) {
                                JigsawJunction jigsawJunction = (JigsawJunction)var24.next();
                                int o = jigsawJunction.getSourceX();
                                int p = jigsawJunction.getSourceZ();
                                if (o > l - 12 && p > m - 12 && o < l + 15 + 12 && p < m + 15 + 12) {
                                    objectList2.add(jigsawJunction);
                                }
                            }
                        } else {
                            objectList.add(structurePiece);
                        }
                    }
                }
            }
        }

        double[][][] ds = new double[2][this.chunkCountZ + 1][this.chunkCountY + 1];

        for(int q = 0; q < this.chunkCountZ + 1; ++q) {
            ds[0][q] = new double[this.chunkCountY + 1];
            this.fillNoiseColumn(ds[0][q], j * this.chunkCountX, k * this.chunkCountZ + q);
            ds[1][q] = new double[this.chunkCountY + 1];
        }

        ProtoChunk protoChunk = (ProtoChunk)chunkAccess;
        Heightmap heightmap = protoChunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap heightmap2 = protoChunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        ObjectListIterator<StructurePiece> objectListIterator = objectList.iterator();
        ObjectListIterator<JigsawJunction> objectListIterator2 = objectList2.iterator();

        for(int r = 0; r < this.chunkCountX; ++r) {
            int t;
            for(t = 0; t < this.chunkCountZ + 1; ++t) {
                this.fillNoiseColumn(ds[1][t], j * this.chunkCountX + r + 1, k * this.chunkCountZ + t);
            }

            for(t = 0; t < this.chunkCountZ; ++t) {
                LevelChunkSection levelChunkSection = protoChunk.getOrCreateSection(15);
                levelChunkSection.acquire();

                for(int u = this.chunkCountY - 1; u >= 0; --u) {
                    double d = ds[0][t][u];
                    double e = ds[0][t + 1][u];
                    double f = ds[1][t][u];
                    double g = ds[1][t + 1][u];
                    double h = ds[0][t][u + 1];
                    double v = ds[0][t + 1][u + 1];
                    double w = ds[1][t][u + 1];
                    double x = ds[1][t + 1][u + 1];

                    for(int y = this.chunkHeight - 1; y >= 0; --y) {
                        int z = u * this.chunkHeight + y;
                        int ab = z & 15;
                        int bb = z >> 4;
                        if (levelChunkSection.bottomBlockY() >> 4 != bb) {
                            levelChunkSection.release();
                            levelChunkSection = protoChunk.getOrCreateSection(bb);
                            levelChunkSection.acquire();
                        }

                        double cb = (double)y / (double)this.chunkHeight;
                        double db = Mth.lerp(cb, d, h);
                        double eb = Mth.lerp(cb, f, w);
                        double fb = Mth.lerp(cb, e, v);
                        double gb = Mth.lerp(cb, g, x);

                        for(int hb = 0; hb < this.chunkWidth; ++hb) {
                            int ib = l + r * this.chunkWidth + hb;
                            int jb = ib & 15;
                            double kb = (double)hb / (double)this.chunkWidth;
                            double lb = Mth.lerp(kb, db, eb);
                            double mb = Mth.lerp(kb, fb, gb);

                            for(int nb = 0; nb < this.chunkWidth; ++nb) {
                                int ob = m + t * this.chunkWidth + nb;
                                int pb = ob & 15;
                                double qb = (double)nb / (double)this.chunkWidth;
                                double rb = Mth.lerp(qb, lb, mb);
                                double sb = Mth.clamp(rb / 200.0, -1.0, 1.0);

                                int xb;
                                int yb;
                                int vb;
                                for(sb = sb / 2.0 - sb * sb * sb / 24.0; objectListIterator.hasNext(); sb += getContribution(xb, yb, vb) * 0.8) {
                                    StructurePiece structurePiece2 = (StructurePiece)objectListIterator.next();
                                    BoundingBox boundingBox = structurePiece2.getBoundingBox();
                                    xb = Math.max(0, Math.max(boundingBox.x0 - ib, ib - boundingBox.x1));
                                    yb = z - (boundingBox.y0 + (structurePiece2 instanceof PoolElementStructurePiece ? ((PoolElementStructurePiece)structurePiece2).getGroundLevelDelta() : 0));
                                    vb = Math.max(0, Math.max(boundingBox.z0 - ob, ob - boundingBox.z1));
                                }

                                objectListIterator.back(objectList.size());

                                while(objectListIterator2.hasNext()) {
                                    JigsawJunction jigsawJunction2 = (JigsawJunction)objectListIterator2.next();
                                    int wb = ib - jigsawJunction2.getSourceX();
                                    xb = z - jigsawJunction2.getSourceGroundY();
                                    yb = ob - jigsawJunction2.getSourceZ();
                                    sb += getContribution(wb, xb, yb) * 0.4;
                                }

                                objectListIterator2.back(objectList2.size());
                                BlockState blockState3;
                                if (sb > 0.0) {
                                    blockState3 = this.defaultBlock;
                                } else if (z < i) {
                                    blockState3 = this.defaultFluid;
                                } else {
                                    blockState3 = AIR;
                                }

                                if (blockState3 != AIR) {
                                    if (blockState3.getLightEmission() != 0) {
                                        mutableBlockPos.set(ib, z, ob);
                                        protoChunk.addLight(mutableBlockPos);
                                    }

                                    levelChunkSection.setBlockState(jb, ab, pb, blockState3, false);
                                    heightmap.update(jb, z, pb, blockState3);
                                    heightmap2.update(jb, z, pb, blockState3);
                                }
                            }
                        }
                    }
                }

                levelChunkSection.release();
            }

            double[][] es = ds[0];
            ds[0] = ds[1];
            ds[1] = es;
        }

    }

    private static double getContribution(int i, int j, int k) {
        int l = i + 12;
        int m = j + 12;
        int n = k + 12;
        if (l >= 0 && l < 24) {
            if (m >= 0 && m < 24) {
                return n >= 0 && n < 24 ? (double)BEARD_KERNEL[n * 24 * 24 + l * 24 + m] : 0.0;
            } else {
                return 0.0;
            }
        } else {
            return 0.0;
        }
    }

    private static double computeContribution(int i, int j, int k) {
        double d = (double)(i * i + k * k);
        double e = (double)j + 0.5;
        double f = e * e;
        double g = Math.pow(Math.E, -(f / 16.0 + d / 16.0));
        double h = -e * Mth.fastInvSqrt(f / 2.0 + d / 2.0) / 2.0;
        return h * g;
    }

    static {
        AIR = Blocks.AIR.defaultBlockState();
    }
}

