package net.minecraft.world.gen.chunk;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.Random;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.structure.JigsawJunction;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureStart;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.noise.NoiseSampler;
import net.minecraft.util.math.noise.OctavePerlinNoiseSampler;
import net.minecraft.util.math.noise.OctaveSimplexNoiseSampler;
import net.minecraft.util.math.noise.PerlinNoiseSampler;
import net.minecraft.world.BlockView;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.Heightmap;
import net.minecraft.world.IWorld;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.gen.ChunkRandom;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.StructureFeature;

public abstract class SurfaceChunkGenerator<T extends ChunkGeneratorConfig> extends ChunkGenerator<T> {
    private static final float[] field_16649 = Util.make(new float[13824], fs -> {
        for (int i = 0; i < 24; i++) {
            for (int j = 0; j < 24; j++) {
                for (int k = 0; k < 24; k++) {
                    fs[i * 24 * 24 + j * 24 + k] = (float)method_16571(j - 12, k - 12, i - 12);
                }
            }
        }
    });
    private static final BlockState AIR = Blocks.AIR.getDefaultState();
    private final int verticalNoiseResolution;
    private final int horizontalNoiseResolution;
    private final int noiseSizeX;
    private final int noiseSizeY;
    private final int noiseSizeZ;
    protected final ChunkRandom random;
    private final OctavePerlinNoiseSampler field_16574;
    private final OctavePerlinNoiseSampler field_16581;
    private final OctavePerlinNoiseSampler field_16575;
    private final NoiseSampler surfaceDepthNoise;
    protected final BlockState defaultBlock;
    protected final BlockState defaultFluid;

    public SurfaceChunkGenerator(
        IWorld world, BiomeSource biomeSource, int verticalNoiseResolution, int horizontalNoiseResolution, int worldHeight, T config, boolean useSimplexNoise
    ) {
        super(world, biomeSource, config);
        this.verticalNoiseResolution = horizontalNoiseResolution;
        this.horizontalNoiseResolution = verticalNoiseResolution;
        this.defaultBlock = config.getDefaultBlock();
        this.defaultFluid = config.getDefaultFluid();
        this.noiseSizeX = 16 / this.horizontalNoiseResolution;
        this.noiseSizeY = worldHeight / this.verticalNoiseResolution;
        this.noiseSizeZ = 16 / this.horizontalNoiseResolution;
        this.random = new ChunkRandom(this.seed);
        this.field_16574 = new OctavePerlinNoiseSampler(this.random, IntStream.rangeClosed(-15, 0));
        this.field_16581 = new OctavePerlinNoiseSampler(this.random, IntStream.rangeClosed(-15, 0));
        this.field_16575 = new OctavePerlinNoiseSampler(this.random, IntStream.rangeClosed(-7, 0));
        this.surfaceDepthNoise = useSimplexNoise
            ? new OctaveSimplexNoiseSampler(this.random, IntStream.rangeClosed(-3, 0))
            : new OctavePerlinNoiseSampler(this.random, IntStream.rangeClosed(-3, 0));
    }

    private double sampleNoise(int x, int y, int z, double d, double e, double f, double g) {
        double h = 0.0;
        double i = 0.0;
        double j = 0.0;
        double k = 1.0;

        for (int l = 0; l < 16; l++) {
            double m = OctavePerlinNoiseSampler.maintainPrecision(x * d * k);
            double n = OctavePerlinNoiseSampler.maintainPrecision(y * e * k);
            double o = OctavePerlinNoiseSampler.maintainPrecision(z * d * k);
            double p = e * k;
            PerlinNoiseSampler perlinNoiseSampler = this.field_16574.getOctave(l);
            if (perlinNoiseSampler != null) {
                h += perlinNoiseSampler.sample(m, n, o, p, y * p) / k;
            }

            PerlinNoiseSampler perlinNoiseSampler2 = this.field_16581.getOctave(l);
            if (perlinNoiseSampler2 != null) {
                i += perlinNoiseSampler2.sample(m, n, o, p, y * p) / k;
            }

            if (l < 8) {
                PerlinNoiseSampler perlinNoiseSampler3 = this.field_16575.getOctave(l);
                if (perlinNoiseSampler3 != null) {
                    j += perlinNoiseSampler3.sample(
                            OctavePerlinNoiseSampler.maintainPrecision(x * f * k),
                            OctavePerlinNoiseSampler.maintainPrecision(y * g * k),
                            OctavePerlinNoiseSampler.maintainPrecision(z * f * k),
                            g * k,
                            y * g * k
                        )
                        / k;
                }
            }

            k /= 2.0;
        }

        return MathHelper.clampedLerp(h / 512.0, i / 512.0, (j / 10.0 + 1.0) / 2.0);
    }

    protected double[] sampleNoiseColumn(int x, int z) {
        double[] ds = new double[this.noiseSizeY + 1];
        this.sampleNoiseColumn(ds, x, z);
        return ds;
    }

    protected void sampleNoiseColumn(double[] buffer, int x, int z, double d, double e, double f, double g, int i, int j) {
        double[] ds = this.computeNoiseRange(x, z);
        double h = ds[0];
        double k = ds[1];
        double l = this.method_16409();
        double m = this.method_16410();

        for (int n = 0; n < this.getNoiseSizeY(); n++) {
            double o = this.sampleNoise(x, n, z, d, e, f, g);
            o -= this.computeNoiseFalloff(h, k, n);
            if (n > l) {
                o = MathHelper.clampedLerp(o, j, (n - l) / i);
            } else if (n < m) {
                o = MathHelper.clampedLerp(o, -30.0, (m - n) / (m - 1.0));
            }

            buffer[n] = o;
        }
    }

    protected abstract double[] computeNoiseRange(int x, int z);

    protected abstract double computeNoiseFalloff(double depth, double scale, int y);

    protected double method_16409() {
        return this.getNoiseSizeY() - 4;
    }

    protected double method_16410() {
        return 0.0;
    }

    @Override
    public int getHeight(int x, int z, Heightmap.Type heightmapType) {
        return this.method_26263(x, z, null, heightmapType.getBlockPredicate());
    }

    @Override
    public BlockView getColumnSample(int x, int z) {
        BlockState[] blockStates = new BlockState[this.noiseSizeY * this.verticalNoiseResolution];
        this.method_26263(x, z, blockStates, null);
        return new VerticalBlockSample(blockStates);
    }

    private int method_26263(int i, int j, @Nullable BlockState[] blockStates, @Nullable Predicate<BlockState> predicate) {
        int k = Math.floorDiv(i, this.horizontalNoiseResolution);
        int l = Math.floorDiv(j, this.horizontalNoiseResolution);
        int m = Math.floorMod(i, this.horizontalNoiseResolution);
        int n = Math.floorMod(j, this.horizontalNoiseResolution);
        double d = (double)m / this.horizontalNoiseResolution;
        double e = (double)n / this.horizontalNoiseResolution;
        double[][] ds = new double[][]{
            this.sampleNoiseColumn(k, l), this.sampleNoiseColumn(k, l + 1), this.sampleNoiseColumn(k + 1, l), this.sampleNoiseColumn(k + 1, l + 1)
        };

        for (int o = this.noiseSizeY - 1; o >= 0; o--) {
            double f = ds[0][o];
            double g = ds[1][o];
            double h = ds[2][o];
            double p = ds[3][o];
            double q = ds[0][o + 1];
            double r = ds[1][o + 1];
            double s = ds[2][o + 1];
            double t = ds[3][o + 1];

            for (int u = this.verticalNoiseResolution - 1; u >= 0; u--) {
                double v = (double)u / this.verticalNoiseResolution;
                double w = MathHelper.lerp3(v, d, e, f, q, h, s, g, r, p, t);
                int x = o * this.verticalNoiseResolution + u;
                BlockState blockState = this.method_26262(w, x);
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

    protected BlockState method_26262(double d, int i) {
        BlockState blockState;
        if (d > 0.0) {
            blockState = this.defaultBlock;
        } else if (i < this.getSeaLevel()) {
            blockState = this.defaultFluid;
        } else {
            blockState = AIR;
        }

        return blockState;
    }

    protected abstract void sampleNoiseColumn(double[] buffer, int x, int z);

    public int getNoiseSizeY() {
        return this.noiseSizeY + 1;
    }

    @Override
    public void buildSurface(ChunkRegion region, Chunk chunk) {
        ChunkPos chunkPos = chunk.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        ChunkRandom chunkRandom = new ChunkRandom();
        chunkRandom.setTerrainSeed(i, j);
        ChunkPos chunkPos2 = chunk.getPos();
        int k = chunkPos2.getStartX();
        int l = chunkPos2.getStartZ();
        double d = 0.0625;
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int m = 0; m < 16; m++) {
            for (int n = 0; n < 16; n++) {
                int o = k + m;
                int p = l + n;
                int q = chunk.sampleHeightmap(Heightmap.Type.WORLD_SURFACE_WG, m, n) + 1;
                double e = this.surfaceDepthNoise.sample(o * 0.0625, p * 0.0625, 0.0625, m * 0.0625) * 15.0;
                region.getBiome(mutable.set(k + m, q, l + n))
                    .buildSurface(
                        chunkRandom,
                        chunk,
                        o,
                        p,
                        q,
                        e,
                        this.getConfig().getDefaultBlock(),
                        this.getConfig().getDefaultFluid(),
                        this.getSeaLevel(),
                        this.world.getSeed()
                    );
            }
        }

        this.buildBedrock(chunk, chunkRandom);
    }

    protected void buildBedrock(Chunk chunk, Random random) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int i = chunk.getPos().getStartX();
        int j = chunk.getPos().getStartZ();
        T chunkGeneratorConfig = this.getConfig();
        int k = chunkGeneratorConfig.getBedrockFloorY();
        int l = chunkGeneratorConfig.getBedrockCeilingY();

        for (BlockPos blockPos : BlockPos.iterate(i, 0, j, i + 15, 0, j + 15)) {
            if (l > 0) {
                for (int m = l; m >= l - 4; m--) {
                    if (m >= l - random.nextInt(5)) {
                        chunk.setBlockState(mutable.set(blockPos.getX(), m, blockPos.getZ()), Blocks.BEDROCK.getDefaultState(), false);
                    }
                }
            }

            if (k < 256) {
                for (int n = k + 4; n >= k; n--) {
                    if (n <= k + random.nextInt(5)) {
                        chunk.setBlockState(mutable.set(blockPos.getX(), n, blockPos.getZ()), Blocks.BEDROCK.getDefaultState(), false);
                    }
                }
            }
        }
    }

    @Override
    public void populateNoise(IWorld world, Chunk chunk) {
        ObjectList<StructurePiece> objectList = new ObjectArrayList<>(10);
        ObjectList<JigsawJunction> objectList2 = new ObjectArrayList<>(32);
        ChunkPos chunkPos = chunk.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        int k = i << 4;
        int l = j << 4;

        for (StructureFeature<?> structureFeature : Feature.JIGSAW_STRUCTURES) {
            String string = structureFeature.getName();
            LongIterator longIterator = chunk.getStructureReferences(string).iterator();

            while (longIterator.hasNext()) {
                long m = longIterator.nextLong();
                ChunkPos chunkPos2 = new ChunkPos(m);
                Chunk chunk2 = world.getChunk(chunkPos2.x, chunkPos2.z);
                StructureStart structureStart = chunk2.getStructureStart(string);
                if (structureStart != null && structureStart.hasChildren()) {
                    for (StructurePiece structurePiece : structureStart.getChildren()) {
                        if (structurePiece.intersectsChunk(chunkPos, 12)) {
                            if (structurePiece instanceof PoolStructurePiece) {
                                PoolStructurePiece poolStructurePiece = (PoolStructurePiece)structurePiece;
                                StructurePool.Projection projection = poolStructurePiece.getPoolElement().getProjection();
                                if (projection == StructurePool.Projection.RIGID) {
                                    objectList.add(poolStructurePiece);
                                }

                                for (JigsawJunction jigsawJunction : poolStructurePiece.getJunctions()) {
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
        }

        double[][][] ds = new double[2][this.noiseSizeZ + 1][this.noiseSizeY + 1];

        for (int p = 0; p < this.noiseSizeZ + 1; p++) {
            ds[0][p] = new double[this.noiseSizeY + 1];
            this.sampleNoiseColumn(ds[0][p], i * this.noiseSizeX, j * this.noiseSizeZ + p);
            ds[1][p] = new double[this.noiseSizeY + 1];
        }

        ProtoChunk protoChunk = (ProtoChunk)chunk;
        Heightmap heightmap = protoChunk.getHeightmap(Heightmap.Type.OCEAN_FLOOR_WG);
        Heightmap heightmap2 = protoChunk.getHeightmap(Heightmap.Type.WORLD_SURFACE_WG);
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        ObjectListIterator<StructurePiece> objectListIterator = objectList.iterator();
        ObjectListIterator<JigsawJunction> objectListIterator2 = objectList2.iterator();

        for (int q = 0; q < this.noiseSizeX; q++) {
            for (int r = 0; r < this.noiseSizeZ + 1; r++) {
                this.sampleNoiseColumn(ds[1][r], i * this.noiseSizeX + q + 1, j * this.noiseSizeZ + r);
            }

            for (int s = 0; s < this.noiseSizeZ; s++) {
                ChunkSection chunkSection = protoChunk.getSection(15);
                chunkSection.lock();

                for (int t = this.noiseSizeY - 1; t >= 0; t--) {
                    double d = ds[0][s][t];
                    double e = ds[0][s + 1][t];
                    double f = ds[1][s][t];
                    double g = ds[1][s + 1][t];
                    double h = ds[0][s][t + 1];
                    double u = ds[0][s + 1][t + 1];
                    double v = ds[1][s][t + 1];
                    double w = ds[1][s + 1][t + 1];

                    for (int x = this.verticalNoiseResolution - 1; x >= 0; x--) {
                        int y = t * this.verticalNoiseResolution + x;
                        int z = y & 15;
                        int ab = y >> 4;
                        if (chunkSection.getYOffset() >> 4 != ab) {
                            chunkSection.unlock();
                            chunkSection = protoChunk.getSection(ab);
                            chunkSection.lock();
                        }

                        double bb = (double)x / this.verticalNoiseResolution;
                        double cb = MathHelper.lerp(bb, d, h);
                        double db = MathHelper.lerp(bb, f, v);
                        double eb = MathHelper.lerp(bb, e, u);
                        double fb = MathHelper.lerp(bb, g, w);

                        for (int gb = 0; gb < this.horizontalNoiseResolution; gb++) {
                            int hb = k + q * this.horizontalNoiseResolution + gb;
                            int ib = hb & 15;
                            double jb = (double)gb / this.horizontalNoiseResolution;
                            double kb = MathHelper.lerp(jb, cb, db);
                            double lb = MathHelper.lerp(jb, eb, fb);

                            for (int mb = 0; mb < this.horizontalNoiseResolution; mb++) {
                                int nb = l + s * this.horizontalNoiseResolution + mb;
                                int ob = nb & 15;
                                double pb = (double)mb / this.horizontalNoiseResolution;
                                double qb = MathHelper.lerp(pb, kb, lb);
                                double rb = MathHelper.clamp(qb / 200.0, -1.0, 1.0);
                                rb = rb / 2.0 - rb * rb * rb / 24.0;

                                while (objectListIterator.hasNext()) {
                                    StructurePiece structurePiece2 = objectListIterator.next();
                                    BlockBox blockBox = structurePiece2.getBoundingBox();
                                    int sb = Math.max(0, Math.max(blockBox.minX - hb, hb - blockBox.maxX));
                                    int tb = y
                                        - (
                                            blockBox.minY
                                                + (
                                                    structurePiece2 instanceof PoolStructurePiece
                                                        ? ((PoolStructurePiece)structurePiece2).getGroundLevelDelta()
                                                        : 0
                                                )
                                        );
                                    int ub = Math.max(0, Math.max(blockBox.minZ - nb, nb - blockBox.maxZ));
                                    rb += method_16572(sb, tb, ub) * 0.8;
                                }

                                objectListIterator.back(objectList.size());

                                while (objectListIterator2.hasNext()) {
                                    JigsawJunction jigsawJunction2 = objectListIterator2.next();
                                    int vb = hb - jigsawJunction2.getSourceX();
                                    int wb = y - jigsawJunction2.getSourceGroundY();
                                    int xb = nb - jigsawJunction2.getSourceZ();
                                    rb += method_16572(vb, wb, xb) * 0.4;
                                }

                                objectListIterator2.back(objectList2.size());
                                BlockState blockState = this.method_26262(rb, y);
                                if (blockState != AIR) {
                                    if (blockState.getLuminance() != 0) {
                                        mutable.set(hb, y, nb);
                                        protoChunk.addLightSource(mutable);
                                    }

                                    chunkSection.setBlockState(ib, z, ob, blockState, false);
                                    heightmap.trackUpdate(ib, y, ob, blockState);
                                    heightmap2.trackUpdate(ib, y, ob, blockState);
                                }
                            }
                        }
                    }
                }

                chunkSection.unlock();
            }

            double[][] es = ds[0];
            ds[0] = ds[1];
            ds[1] = es;
        }
    }

    private static double method_16572(int i, int j, int k) {
        int l = i + 12;
        int m = j + 12;
        int n = k + 12;
        if (l < 0 || l >= 24) {
            return 0.0;
        } else if (m < 0 || m >= 24) {
            return 0.0;
        } else {
            return n >= 0 && n < 24 ? field_16649[n * 24 * 24 + l * 24 + m] : 0.0;
        }
    }

    private static double method_16571(int i, int j, int k) {
        double d = i * i + k * k;
        double e = j + 0.5;
        double f = e * e;
        double g = Math.pow(Math.E, -(f / 16.0 + d / 16.0));
        double h = -e * MathHelper.fastInverseSqrt(f / 2.0 + d / 2.0) / 2.0;
        return h * g;
    }
}

