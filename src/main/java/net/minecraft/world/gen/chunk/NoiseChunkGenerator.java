package net.minecraft.world.gen.chunk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.structure.JigsawJunction;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.noise.NoiseSampler;
import net.minecraft.util.math.noise.OctavePerlinNoiseSampler;
import net.minecraft.util.math.noise.OctaveSimplexNoiseSampler;
import net.minecraft.util.math.noise.PerlinNoiseSampler;
import net.minecraft.util.math.noise.SimplexNoiseSampler;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.Heightmap;
import net.minecraft.world.SpawnHelper;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.SpawnSettings;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.biome.source.TheEndBiomeSource;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.gen.ChunkRandom;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.feature.StructureFeature;

public final class NoiseChunkGenerator extends ChunkGenerator {
    public static final Codec<NoiseChunkGenerator> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                BiomeSource.CODEC.fieldOf("biome_source").forGetter(noiseChunkGenerator -> noiseChunkGenerator.populationSource),
                Codec.LONG.fieldOf("seed").stable().forGetter(noiseChunkGenerator -> noiseChunkGenerator.seed),
                ChunkGeneratorSettings.REGISTRY_CODEC.fieldOf("settings").forGetter(noiseChunkGenerator -> noiseChunkGenerator.settings)
            )
            .apply(instance, instance.stable(NoiseChunkGenerator::new))
    );
    private static final float[] NOISE_WEIGHT_TABLE = Util.make(new float[13824], array -> {
        for (int i = 0; i < 24; i++) {
            for (int j = 0; j < 24; j++) {
                for (int k = 0; k < 24; k++) {
                    array[i * 24 * 24 + j * 24 + k] = (float)calculateNoiseWeight(j - 12, k - 12, i - 12);
                }
            }
        }
    });
    private static final float[] BIOME_WEIGHT_TABLE = Util.make(new float[25], array -> {
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                float f = 10.0F / MathHelper.sqrt(i * i + j * j + 0.2F);
                array[i + 2 + (j + 2) * 5] = f;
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
    private final OctavePerlinNoiseSampler lowerInterpolatedNoise;
    private final OctavePerlinNoiseSampler upperInterpolatedNoise;
    private final OctavePerlinNoiseSampler interpolationNoise;
    private final NoiseSampler surfaceDepthNoise;
    private final OctavePerlinNoiseSampler densityNoise;
    @Nullable
    private final SimplexNoiseSampler islandNoise;
    protected final BlockState defaultBlock;
    protected final BlockState defaultFluid;
    private final long seed;
    protected final Supplier<ChunkGeneratorSettings> settings;
    private final int worldHeight;

    public NoiseChunkGenerator(BiomeSource biomeSource, long seed, Supplier<ChunkGeneratorSettings> settings) {
        this(biomeSource, biomeSource, seed, settings);
    }

    private NoiseChunkGenerator(BiomeSource populationSource, BiomeSource biomeSource, long seed, Supplier<ChunkGeneratorSettings> settings) {
        super(populationSource, biomeSource, settings.get().getStructuresConfig(), seed);
        this.seed = seed;
        ChunkGeneratorSettings chunkGeneratorSettings = settings.get();
        this.settings = settings;
        GenerationShapeConfig generationShapeConfig = chunkGeneratorSettings.getGenerationShapeConfig();
        this.worldHeight = generationShapeConfig.getHeight();
        this.verticalNoiseResolution = generationShapeConfig.getSizeVertical() * 4;
        this.horizontalNoiseResolution = generationShapeConfig.getSizeHorizontal() * 4;
        this.defaultBlock = chunkGeneratorSettings.getDefaultBlock();
        this.defaultFluid = chunkGeneratorSettings.getDefaultFluid();
        this.noiseSizeX = 16 / this.horizontalNoiseResolution;
        this.noiseSizeY = generationShapeConfig.getHeight() / this.verticalNoiseResolution;
        this.noiseSizeZ = 16 / this.horizontalNoiseResolution;
        this.random = new ChunkRandom(seed);
        this.lowerInterpolatedNoise = new OctavePerlinNoiseSampler(this.random, IntStream.rangeClosed(-15, 0));
        this.upperInterpolatedNoise = new OctavePerlinNoiseSampler(this.random, IntStream.rangeClosed(-15, 0));
        this.interpolationNoise = new OctavePerlinNoiseSampler(this.random, IntStream.rangeClosed(-7, 0));
        this.surfaceDepthNoise = generationShapeConfig.hasSimplexSurfaceNoise()
            ? new OctaveSimplexNoiseSampler(this.random, IntStream.rangeClosed(-3, 0))
            : new OctavePerlinNoiseSampler(this.random, IntStream.rangeClosed(-3, 0));
        this.random.consume(2620);
        this.densityNoise = new OctavePerlinNoiseSampler(this.random, IntStream.rangeClosed(-15, 0));
        if (generationShapeConfig.hasIslandNoiseOverride()) {
            ChunkRandom chunkRandom = new ChunkRandom(seed);
            chunkRandom.consume(17292);
            this.islandNoise = new SimplexNoiseSampler(chunkRandom);
        } else {
            this.islandNoise = null;
        }
    }

    @Override
    protected Codec<? extends ChunkGenerator> getCodec() {
        return CODEC;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ChunkGenerator withSeed(long seed) {
        return new NoiseChunkGenerator(this.populationSource.withSeed(seed), seed, this.settings);
    }

    public boolean matchesSettings(long seed, RegistryKey<ChunkGeneratorSettings> settingsKey) {
        return this.seed == seed && this.settings.get().equals(settingsKey);
    }

    private double sampleNoise(int x, int y, int z, double horizontalScale, double verticalScale, double horizontalStretch, double verticalStretch) {
        double d = 0.0;
        double e = 0.0;
        double f = 0.0;
        boolean bl = true;
        double g = 1.0;

        for (int i = 0; i < 16; i++) {
            double h = OctavePerlinNoiseSampler.maintainPrecision(x * horizontalScale * g);
            double j = OctavePerlinNoiseSampler.maintainPrecision(y * verticalScale * g);
            double k = OctavePerlinNoiseSampler.maintainPrecision(z * horizontalScale * g);
            double l = verticalScale * g;
            PerlinNoiseSampler perlinNoiseSampler = this.lowerInterpolatedNoise.getOctave(i);
            if (perlinNoiseSampler != null) {
                d += perlinNoiseSampler.sample(h, j, k, l, y * l) / g;
            }

            PerlinNoiseSampler perlinNoiseSampler2 = this.upperInterpolatedNoise.getOctave(i);
            if (perlinNoiseSampler2 != null) {
                e += perlinNoiseSampler2.sample(h, j, k, l, y * l) / g;
            }

            if (i < 8) {
                PerlinNoiseSampler perlinNoiseSampler3 = this.interpolationNoise.getOctave(i);
                if (perlinNoiseSampler3 != null) {
                    f += perlinNoiseSampler3.sample(
                            OctavePerlinNoiseSampler.maintainPrecision(x * horizontalStretch * g),
                            OctavePerlinNoiseSampler.maintainPrecision(y * verticalStretch * g),
                            OctavePerlinNoiseSampler.maintainPrecision(z * horizontalStretch * g),
                            verticalStretch * g,
                            y * verticalStretch * g
                        )
                        / g;
                }
            }

            g /= 2.0;
        }

        return MathHelper.clampedLerp(d / 512.0, e / 512.0, (f / 10.0 + 1.0) / 2.0);
    }

    private double[] sampleNoiseColumn(int x, int z) {
        double[] ds = new double[this.noiseSizeY + 1];
        this.sampleNoiseColumn(ds, x, z);
        return ds;
    }

    private void sampleNoiseColumn(double[] buffer, int x, int z) {
        GenerationShapeConfig generationShapeConfig = this.settings.get().getGenerationShapeConfig();
        double d;
        double e;
        if (this.islandNoise != null) {
            d = TheEndBiomeSource.getNoiseAt(this.islandNoise, x, z) - 8.0F;
            if (d > 0.0) {
                e = 0.25;
            } else {
                e = 1.0;
            }
        } else {
            float g = 0.0F;
            float h = 0.0F;
            float i = 0.0F;
            int j = 2;
            int k = this.getSeaLevel();
            float l = this.populationSource.getBiomeForNoiseGen(x, k, z).getDepth();

            for (int m = -2; m <= 2; m++) {
                for (int n = -2; n <= 2; n++) {
                    Biome biome = this.populationSource.getBiomeForNoiseGen(x + m, k, z + n);
                    float o = biome.getDepth();
                    float p = biome.getScale();
                    float q;
                    float r;
                    if (generationShapeConfig.isAmplified() && o > 0.0F) {
                        q = 1.0F + o * 2.0F;
                        r = 1.0F + p * 4.0F;
                    } else {
                        q = o;
                        r = p;
                    }

                    float u = o > l ? 0.5F : 1.0F;
                    float v = u * BIOME_WEIGHT_TABLE[m + 2 + (n + 2) * 5] / (q + 2.0F);
                    g += r * v;
                    h += q * v;
                    i += v;
                }
            }

            float w = h / i;
            float y = g / i;
            double ab = w * 0.5F - 0.125F;
            double bb = y * 0.9F + 0.1F;
            d = ab * 0.265625;
            e = 96.0 / bb;
        }

        double eb = 684.412 * generationShapeConfig.getSampling().getXZScale();
        double fb = 684.412 * generationShapeConfig.getSampling().getYScale();
        double gb = eb / generationShapeConfig.getSampling().getXZFactor();
        double hb = fb / generationShapeConfig.getSampling().getYFactor();
        double ib = generationShapeConfig.getTopSlide().getTarget();
        double jb = generationShapeConfig.getTopSlide().getSize();
        double kb = generationShapeConfig.getTopSlide().getOffset();
        double lb = generationShapeConfig.getBottomSlide().getTarget();
        double mb = generationShapeConfig.getBottomSlide().getSize();
        double nb = generationShapeConfig.getBottomSlide().getOffset();
        double ob = generationShapeConfig.hasRandomDensityOffset() ? this.getRandomDensityAt(x, z) : 0.0;
        double pb = generationShapeConfig.getDensityFactor();
        double qb = generationShapeConfig.getDensityOffset();
        int rb = MathHelper.floorDiv(generationShapeConfig.getMinimumY(), this.verticalNoiseResolution);

        for (int sb = 0; sb <= this.noiseSizeY; sb++) {
            int tb = sb + rb;
            double ub = this.sampleNoise(x, tb, z, eb, fb, gb, hb);
            double vb = 1.0 - tb * 2.0 / this.noiseSizeY + ob;
            double wb = vb * pb + qb;
            double xb = (wb + d) * e;
            if (xb > 0.0) {
                ub += xb * 4.0;
            } else {
                ub += xb;
            }

            if (jb > 0.0) {
                double yb = (this.noiseSizeY - sb - kb) / jb;
                ub = MathHelper.clampedLerp(ib, ub, yb);
            }

            if (mb > 0.0) {
                double zb = (sb - nb) / mb;
                ub = MathHelper.clampedLerp(lb, ub, zb);
            }

            buffer[sb] = ub;
        }
    }

    private double getRandomDensityAt(int x, int z) {
        double d = this.densityNoise.sample(x * 200, 10.0, z * 200, 1.0, 0.0, true);
        double e;
        if (d < 0.0) {
            e = -d * 0.3;
        } else {
            e = d;
        }

        double g = e * 24.575625 - 2.0;
        return g < 0.0 ? g * 0.009486607142857142 : Math.min(g, 1.0) * 0.006640625;
    }

    @Override
    public int getHeight(int x, int z, Heightmap.Type heightmapType) {
        return this.sampleHeightmap(x, z, null, heightmapType.getBlockPredicate());
    }

    @Override
    public VerticalBlockSample getColumnSample(int x, int z) {
        BlockState[] blockStates = new BlockState[this.noiseSizeY * this.verticalNoiseResolution];
        this.sampleHeightmap(x, z, blockStates, null);
        return new VerticalBlockSample(this.settings.get().getGenerationShapeConfig().getMinimumY(), blockStates);
    }

    private int sampleHeightmap(int x, int z, @Nullable BlockState[] states, @Nullable Predicate<BlockState> predicate) {
        int i = Math.floorDiv(x, this.horizontalNoiseResolution);
        int j = Math.floorDiv(z, this.horizontalNoiseResolution);
        int k = Math.floorMod(x, this.horizontalNoiseResolution);
        int l = Math.floorMod(z, this.horizontalNoiseResolution);
        double d = (double)k / this.horizontalNoiseResolution;
        double e = (double)l / this.horizontalNoiseResolution;
        double[][] ds = new double[][]{
            this.sampleNoiseColumn(i, j), this.sampleNoiseColumn(i, j + 1), this.sampleNoiseColumn(i + 1, j), this.sampleNoiseColumn(i + 1, j + 1)
        };

        for (int m = this.noiseSizeY - 1; m >= 0; m--) {
            double f = ds[0][m];
            double g = ds[1][m];
            double h = ds[2][m];
            double n = ds[3][m];
            double o = ds[0][m + 1];
            double p = ds[1][m + 1];
            double q = ds[2][m + 1];
            double r = ds[3][m + 1];

            for (int s = this.verticalNoiseResolution - 1; s >= 0; s--) {
                double t = (double)s / this.verticalNoiseResolution;
                double u = MathHelper.lerp3(t, d, e, f, o, h, q, g, p, n, r);
                int v = m * this.verticalNoiseResolution + s;
                int w = v + this.settings.get().getGenerationShapeConfig().getMinimumY();
                BlockState blockState = this.getBlockState(u, w);
                if (states != null) {
                    states[v] = blockState;
                }

                if (predicate != null && predicate.test(blockState)) {
                    return w + 1;
                }
            }
        }

        return 0;
    }

    protected BlockState getBlockState(double density, int y) {
        BlockState blockState;
        if (density > 0.0) {
            blockState = this.defaultBlock;
        } else if (y < this.getSeaLevel()) {
            blockState = this.defaultFluid;
        } else {
            blockState = AIR;
        }

        return blockState;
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
                    .buildSurface(chunkRandom, chunk, o, p, q, e, this.defaultBlock, this.defaultFluid, this.getSeaLevel(), region.getSeed());
            }
        }

        this.buildBedrock(chunk, chunkRandom);
    }

    private void buildBedrock(Chunk chunk, Random random) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int i = chunk.getPos().getStartX();
        int j = chunk.getPos().getStartZ();
        ChunkGeneratorSettings chunkGeneratorSettings = this.settings.get();
        int k = chunkGeneratorSettings.getBedrockFloorY();
        int l = this.worldHeight - 1 - chunkGeneratorSettings.getBedrockCeilingY();
        int m = 5;
        boolean bl = l + 5 - 1 >= chunk.getBottomSectionLimit() && l < chunk.getTopHeightLimit();
        boolean bl2 = k + 5 - 1 >= chunk.getBottomSectionLimit() && k < chunk.getTopHeightLimit();
        if (bl || bl2) {
            for (BlockPos blockPos : BlockPos.iterate(i, 0, j, i + 15, 0, j + 15)) {
                if (bl) {
                    for (int n = 0; n < 5; n++) {
                        if (n <= random.nextInt(5)) {
                            chunk.setBlockState(mutable.set(blockPos.getX(), l - n, blockPos.getZ()), Blocks.BEDROCK.getDefaultState(), false);
                        }
                    }
                }

                if (bl2) {
                    for (int o = 4; o >= 0; o--) {
                        if (o <= random.nextInt(5)) {
                            chunk.setBlockState(mutable.set(blockPos.getX(), k + o, blockPos.getZ()), Blocks.BEDROCK.getDefaultState(), false);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void populateNoise(WorldAccess world, StructureAccessor accessor, Chunk chunk) {
        ObjectList<StructurePiece> objectList = new ObjectArrayList<>(10);
        ObjectList<JigsawJunction> objectList2 = new ObjectArrayList<>(32);
        ChunkPos chunkPos = chunk.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        int k = ChunkSectionPos.getBlockCoord(i);
        int l = ChunkSectionPos.getBlockCoord(j);

        for (StructureFeature<?> structureFeature : StructureFeature.JIGSAW_STRUCTURES) {
            accessor.getStructuresWithChildren(ChunkSectionPos.from(chunkPos, 0), structureFeature).forEach(start -> {
                for (StructurePiece structurePiece : start.getChildren()) {
                    if (structurePiece.intersectsChunk(chunkPos, 12)) {
                        if (structurePiece instanceof PoolStructurePiece) {
                            PoolStructurePiece poolStructurePiece = (PoolStructurePiece)structurePiece;
                            StructurePool.Projection projection = poolStructurePiece.getPoolElement().getProjection();
                            if (projection == StructurePool.Projection.RIGID) {
                                objectList.add(poolStructurePiece);
                            }

                            for (JigsawJunction jigsawJunction : poolStructurePiece.getJunctions()) {
                                int kx = jigsawJunction.getSourceX();
                                int lx = jigsawJunction.getSourceZ();
                                if (kx > k - 12 && lx > l - 12 && kx < k + 15 + 12 && lx < l + 15 + 12) {
                                    objectList2.add(jigsawJunction);
                                }
                            }
                        } else {
                            objectList.add(structurePiece);
                        }
                    }
                }
            });
        }

        double[][][] ds = new double[2][this.noiseSizeZ + 1][this.noiseSizeY + 1];

        for (int m = 0; m < this.noiseSizeZ + 1; m++) {
            ds[0][m] = new double[this.noiseSizeY + 1];
            this.sampleNoiseColumn(ds[0][m], i * this.noiseSizeX, j * this.noiseSizeZ + m);
            ds[1][m] = new double[this.noiseSizeY + 1];
        }

        ProtoChunk protoChunk = (ProtoChunk)chunk;
        Heightmap heightmap = protoChunk.getHeightmap(Heightmap.Type.OCEAN_FLOOR_WG);
        Heightmap heightmap2 = protoChunk.getHeightmap(Heightmap.Type.WORLD_SURFACE_WG);
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        ObjectListIterator<StructurePiece> objectListIterator = objectList.iterator();
        ObjectListIterator<JigsawJunction> objectListIterator2 = objectList2.iterator();

        for (int n = 0; n < this.noiseSizeX; n++) {
            for (int o = 0; o < this.noiseSizeZ + 1; o++) {
                this.sampleNoiseColumn(ds[1][o], i * this.noiseSizeX + n + 1, j * this.noiseSizeZ + o);
            }

            for (int p = 0; p < this.noiseSizeZ; p++) {
                ChunkSection chunkSection = protoChunk.getSection(protoChunk.getSections() - 1);
                chunkSection.lock();

                for (int q = this.noiseSizeY - 1; q >= 0; q--) {
                    double d = ds[0][p][q];
                    double e = ds[0][p + 1][q];
                    double f = ds[1][p][q];
                    double g = ds[1][p + 1][q];
                    double h = ds[0][p][q + 1];
                    double r = ds[0][p + 1][q + 1];
                    double s = ds[1][p][q + 1];
                    double t = ds[1][p + 1][q + 1];

                    for (int u = this.verticalNoiseResolution - 1; u >= 0; u--) {
                        int v = q * this.verticalNoiseResolution + u + this.settings.get().getGenerationShapeConfig().getMinimumY();
                        int w = v & 15;
                        int x = protoChunk.getSectionIndex(v);
                        if (protoChunk.getSectionIndex(chunkSection.getYOffset()) != x) {
                            chunkSection.unlock();
                            chunkSection = protoChunk.getSection(x);
                            chunkSection.lock();
                        }

                        double y = (double)u / this.verticalNoiseResolution;
                        double z = MathHelper.lerp(y, d, h);
                        double ab = MathHelper.lerp(y, f, s);
                        double bb = MathHelper.lerp(y, e, r);
                        double cb = MathHelper.lerp(y, g, t);

                        for (int db = 0; db < this.horizontalNoiseResolution; db++) {
                            int eb = k + n * this.horizontalNoiseResolution + db;
                            int fb = eb & 15;
                            double gb = (double)db / this.horizontalNoiseResolution;
                            double hb = MathHelper.lerp(gb, z, ab);
                            double ib = MathHelper.lerp(gb, bb, cb);

                            for (int jb = 0; jb < this.horizontalNoiseResolution; jb++) {
                                int kb = l + p * this.horizontalNoiseResolution + jb;
                                int lb = kb & 15;
                                double mb = (double)jb / this.horizontalNoiseResolution;
                                double nb = MathHelper.lerp(mb, hb, ib);
                                double ob = MathHelper.clamp(nb / 200.0, -1.0, 1.0);
                                ob = ob / 2.0 - ob * ob * ob / 24.0;

                                while (objectListIterator.hasNext()) {
                                    StructurePiece structurePiece = objectListIterator.next();
                                    BlockBox blockBox = structurePiece.getBoundingBox();
                                    int pb = Math.max(0, Math.max(blockBox.minX - eb, eb - blockBox.maxX));
                                    int qb = v
                                        - (
                                            blockBox.minY
                                                + (
                                                    structurePiece instanceof PoolStructurePiece
                                                        ? ((PoolStructurePiece)structurePiece).getGroundLevelDelta()
                                                        : 0
                                                )
                                        );
                                    int rb = Math.max(0, Math.max(blockBox.minZ - kb, kb - blockBox.maxZ));
                                    ob += getNoiseWeight(pb, qb, rb) * 0.8;
                                }

                                objectListIterator.back(objectList.size());

                                while (objectListIterator2.hasNext()) {
                                    JigsawJunction jigsawJunction = objectListIterator2.next();
                                    int sb = eb - jigsawJunction.getSourceX();
                                    int tb = v - jigsawJunction.getSourceGroundY();
                                    int ub = kb - jigsawJunction.getSourceZ();
                                    ob += getNoiseWeight(sb, tb, ub) * 0.4;
                                }

                                objectListIterator2.back(objectList2.size());
                                BlockState blockState = this.getBlockState(ob, v);
                                if (blockState != AIR) {
                                    if (blockState.getLuminance() != 0) {
                                        mutable.set(eb, v, kb);
                                        protoChunk.addLightSource(mutable);
                                    }

                                    chunkSection.setBlockState(fb, w, lb, blockState, false);
                                    heightmap.trackUpdate(fb, v, lb, blockState);
                                    heightmap2.trackUpdate(fb, v, lb, blockState);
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

    private static double getNoiseWeight(int x, int y, int z) {
        int i = x + 12;
        int j = y + 12;
        int k = z + 12;
        if (i < 0 || i >= 24) {
            return 0.0;
        } else if (j < 0 || j >= 24) {
            return 0.0;
        } else {
            return k >= 0 && k < 24 ? NOISE_WEIGHT_TABLE[k * 24 * 24 + i * 24 + j] : 0.0;
        }
    }

    private static double calculateNoiseWeight(int x, int y, int z) {
        double d = x * x + z * z;
        double e = y + 0.5;
        double f = e * e;
        double g = Math.pow(Math.E, -(f / 16.0 + d / 16.0));
        double h = -e * MathHelper.fastInverseSqrt(f / 2.0 + d / 2.0) / 2.0;
        return h * g;
    }

    @Override
    public int getWorldHeight() {
        return this.worldHeight;
    }

    @Override
    public int getSeaLevel() {
        return this.settings.get().getSeaLevel();
    }

    @Override
    public List<SpawnSettings.SpawnEntry> getEntitySpawnList(Biome biome, StructureAccessor accessor, SpawnGroup group, BlockPos pos) {
        if (accessor.getStructureAt(pos, true, StructureFeature.SWAMP_HUT).hasChildren()) {
            if (group == SpawnGroup.MONSTER) {
                return StructureFeature.SWAMP_HUT.getMonsterSpawns();
            }

            if (group == SpawnGroup.CREATURE) {
                return StructureFeature.SWAMP_HUT.getCreatureSpawns();
            }
        }

        if (group == SpawnGroup.MONSTER) {
            if (accessor.getStructureAt(pos, false, StructureFeature.PILLAGER_OUTPOST).hasChildren()) {
                return StructureFeature.PILLAGER_OUTPOST.getMonsterSpawns();
            }

            if (accessor.getStructureAt(pos, false, StructureFeature.MONUMENT).hasChildren()) {
                return StructureFeature.MONUMENT.getMonsterSpawns();
            }

            if (accessor.getStructureAt(pos, true, StructureFeature.FORTRESS).hasChildren()) {
                return StructureFeature.FORTRESS.getMonsterSpawns();
            }
        }

        return super.getEntitySpawnList(biome, accessor, group, pos);
    }

    @Override
    public void populateEntities(ChunkRegion region) {
        if (!this.settings.get().isMobGenerationDisabled()) {
            int i = region.getCenterChunkX();
            int j = region.getCenterChunkZ();
            Biome biome = region.getBiome(new ChunkPos(i, j).getStartPos());
            ChunkRandom chunkRandom = new ChunkRandom();
            chunkRandom.setPopulationSeed(region.getSeed(), ChunkSectionPos.getBlockCoord(i), ChunkSectionPos.getBlockCoord(j));
            SpawnHelper.populateEntities(region, biome, i, j, chunkRandom);
        }
    }
}

