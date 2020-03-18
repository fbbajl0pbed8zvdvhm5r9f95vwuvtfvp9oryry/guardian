package net.minecraft.world.level.levelgen;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.Iterator;
import java.util.Random;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.NoiseColumn;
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
        return this.iterateNoiseColumn(i, j, (BlockState[])null, types.isOpaque());
    }

    public BlockGetter getBaseColumn(int i, int j) {
        BlockState[] blockStates = new BlockState[this.chunkCountY * this.chunkHeight];
        this.iterateNoiseColumn(i, j, blockStates, (Predicate)null);
        return new NoiseColumn(blockStates);
    }

    private int iterateNoiseColumn(int i, int j, @Nullable BlockState[] blockStates, @Nullable Predicate<BlockState> predicate) {
        int k = Math.floorDiv(i, this.chunkWidth);
        int l = Math.floorDiv(j, this.chunkWidth);
        int m = Math.floorMod(i, this.chunkWidth);
        int n = Math.floorMod(j, this.chunkWidth);
        double d = (double)m / (double)this.chunkWidth;
        double e = (double)n / (double)this.chunkWidth;
        double[][] ds = new double[][]{this.makeAndFillNoiseColumn(k, l), this.makeAndFillNoiseColumn(k, l + 1), this.makeAndFillNoiseColumn(k + 1, l), this.makeAndFillNoiseColumn(k + 1, l + 1)};

        for(int o = this.chunkCountY - 1; o >= 0; --o) {
            double f = ds[0][o];
            double g = ds[1][o];
            double h = ds[2][o];
            double p = ds[3][o];
            double q = ds[0][o + 1];
            double r = ds[1][o + 1];
            double s = ds[2][o + 1];
            double t = ds[3][o + 1];

            for(int u = this.chunkHeight - 1; u >= 0; --u) {
                double v = (double)u / (double)this.chunkHeight;
                double w = Mth.lerp3(v, d, e, f, q, h, s, g, r, p, t);
                int x = o * this.chunkHeight + u;
                BlockState blockState = this.generateBaseState(w, x);
                if (blockStates != null) {
                    blockStates[x] = blockState;
                }

                if (predicate != null && predicate.test(blockState)) {
                    return x + 1;
                }
            }
        }

        return 0;
    }

    protected BlockState generateBaseState(double d, int i) {
        BlockState blockState3;
        if (d > 0.0) {
            blockState3 = this.defaultBlock;
        } else if (i < this.getSeaLevel()) {
            blockState3 = this.defaultFluid;
        } else {
            blockState3 = AIR;
        }

        return blockState3;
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
        ObjectList<StructurePiece> objectList = new ObjectArrayList(10);
        ObjectList<JigsawJunction> objectList2 = new ObjectArrayList(32);
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        int k = i << 4;
        int l = j << 4;
        Iterator var10 = Feature.NOISE_AFFECTING_FEATURES.iterator();

        label177:
        while(var10.hasNext()) {
            StructureFeature<?> structureFeature = (StructureFeature)var10.next();
            String string = structureFeature.getFeatureName();
            LongIterator longIterator = chunkAccess.getReferencesForFeature(string).iterator();

            label175:
            while(true) {
                StructureStart structureStart;
                do {
                    do {
                        if (!longIterator.hasNext()) {
                            continue label177;
                        }

                        long m = longIterator.nextLong();
                        ChunkPos chunkPos2 = new ChunkPos(m);
                        ChunkAccess chunkAccess2 = levelAccessor.getChunk(chunkPos2.x, chunkPos2.z);
                        structureStart = chunkAccess2.getStartForFeature(string);
                    } while(structureStart == null);
                } while(!structureStart.isValid());

                Iterator var19 = structureStart.getPieces().iterator();

                while(true) {
                    while(true) {
                        StructurePiece structurePiece;
                        do {
                            if (!var19.hasNext()) {
                                continue label175;
                            }

                            structurePiece = (StructurePiece)var19.next();
                        } while(!structurePiece.isCloseToChunk(chunkPos, 12));

                        if (structurePiece instanceof PoolElementStructurePiece) {
                            PoolElementStructurePiece poolElementStructurePiece = (PoolElementStructurePiece)structurePiece;
                            StructureTemplatePool.Projection projection = poolElementStructurePiece.getElement().getProjection();
                            if (projection == StructureTemplatePool.Projection.RIGID) {
                                objectList.add(poolElementStructurePiece);
                            }

                            Iterator var23 = poolElementStructurePiece.getJunctions().iterator();

                            while(var23.hasNext()) {
                                JigsawJunction jigsawJunction = (JigsawJunction)var23.next();
                                int n = jigsawJunction.getSourceX();
                                int o = jigsawJunction.getSourceZ();
                                if (n > k - 12 && o > l - 12 && n < k + 15 + 12 && o < l + 15 + 12) {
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

        for(int p = 0; p < this.chunkCountZ + 1; ++p) {
            ds[0][p] = new double[this.chunkCountY + 1];
            this.fillNoiseColumn(ds[0][p], i * this.chunkCountX, j * this.chunkCountZ + p);
            ds[1][p] = new double[this.chunkCountY + 1];
        }

        ProtoChunk protoChunk = (ProtoChunk)chunkAccess;
        Heightmap heightmap = protoChunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap heightmap2 = protoChunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        ObjectListIterator<StructurePiece> objectListIterator = objectList.iterator();
        ObjectListIterator<JigsawJunction> objectListIterator2 = objectList2.iterator();

        for(int q = 0; q < this.chunkCountX; ++q) {
            int s;
            for(s = 0; s < this.chunkCountZ + 1; ++s) {
                this.fillNoiseColumn(ds[1][s], i * this.chunkCountX + q + 1, j * this.chunkCountZ + s);
            }

            for(s = 0; s < this.chunkCountZ; ++s) {
                LevelChunkSection levelChunkSection = protoChunk.getOrCreateSection(15);
                levelChunkSection.acquire();

                for(int t = this.chunkCountY - 1; t >= 0; --t) {
                    double d = ds[0][s][t];
                    double e = ds[0][s + 1][t];
                    double f = ds[1][s][t];
                    double g = ds[1][s + 1][t];
                    double h = ds[0][s][t + 1];
                    double u = ds[0][s + 1][t + 1];
                    double v = ds[1][s][t + 1];
                    double w = ds[1][s + 1][t + 1];

                    for(int x = this.chunkHeight - 1; x >= 0; --x) {
                        int y = t * this.chunkHeight + x;
                        int z = y & 15;
                        int ab = y >> 4;
                        if (levelChunkSection.bottomBlockY() >> 4 != ab) {
                            levelChunkSection.release();
                            levelChunkSection = protoChunk.getOrCreateSection(ab);
                            levelChunkSection.acquire();
                        }

                        double bb = (double)x / (double)this.chunkHeight;
                        double cb = Mth.lerp(bb, d, h);
                        double db = Mth.lerp(bb, f, v);
                        double eb = Mth.lerp(bb, e, u);
                        double fb = Mth.lerp(bb, g, w);

                        for(int gb = 0; gb < this.chunkWidth; ++gb) {
                            int hb = k + q * this.chunkWidth + gb;
                            int ib = hb & 15;
                            double jb = (double)gb / (double)this.chunkWidth;
                            double kb = Mth.lerp(jb, cb, db);
                            double lb = Mth.lerp(jb, eb, fb);

                            for(int mb = 0; mb < this.chunkWidth; ++mb) {
                                int nb = l + s * this.chunkWidth + mb;
                                int ob = nb & 15;
                                double pb = (double)mb / (double)this.chunkWidth;
                                double qb = Mth.lerp(pb, kb, lb);
                                double rb = Mth.clamp(qb / 200.0, -1.0, 1.0);

                                int wb;
                                int xb;
                                int ub;
                                for(rb = rb / 2.0 - rb * rb * rb / 24.0; objectListIterator.hasNext(); rb += getContribution(wb, xb, ub) * 0.8) {
                                    StructurePiece structurePiece2 = (StructurePiece)objectListIterator.next();
                                    BoundingBox boundingBox = structurePiece2.getBoundingBox();
                                    wb = Math.max(0, Math.max(boundingBox.x0 - hb, hb - boundingBox.x1));
                                    xb = y - (boundingBox.y0 + (structurePiece2 instanceof PoolElementStructurePiece ? ((PoolElementStructurePiece)structurePiece2).getGroundLevelDelta() : 0));
                                    ub = Math.max(0, Math.max(boundingBox.z0 - nb, nb - boundingBox.z1));
                                }

                                objectListIterator.back(objectList.size());

                                while(objectListIterator2.hasNext()) {
                                    JigsawJunction jigsawJunction2 = (JigsawJunction)objectListIterator2.next();
                                    int vb = hb - jigsawJunction2.getSourceX();
                                    wb = y - jigsawJunction2.getSourceGroundY();
                                    xb = nb - jigsawJunction2.getSourceZ();
                                    rb += getContribution(vb, wb, xb) * 0.4;
                                }

                                objectListIterator2.back(objectList2.size());
                                BlockState blockState = this.generateBaseState(rb, y);
                                if (blockState != AIR) {
                                    if (blockState.getLightEmission() != 0) {
                                        mutableBlockPos.set(hb, y, nb);
                                        protoChunk.addLight(mutableBlockPos);
                                    }

                                    levelChunkSection.setBlockState(ib, z, ob, blockState, false);
                                    heightmap.update(ib, y, ob, blockState);
                                    heightmap2.update(ib, y, ob, blockState);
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

