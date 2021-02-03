package net.minecraft.world.gen.chunk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5742;
import net.minecraft.class_5817;
import net.minecraft.class_5818;
import net.minecraft.class_5819;
import net.minecraft.class_5822;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.noise.NoiseSampler;
import net.minecraft.util.math.noise.OctavePerlinNoiseSampler;
import net.minecraft.util.math.noise.OctaveSimplexNoiseSampler;
import net.minecraft.util.math.noise.SimplexNoiseSampler;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.SpawnHelper;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.SpawnSettings;
import net.minecraft.world.biome.source.BiomeSource;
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
    private static final BlockState AIR = Blocks.AIR.getDefaultState();
    private static final BlockState[] field_28746 = new BlockState[0];
    private final int verticalNoiseResolution;
    private final int horizontalNoiseResolution;
    private final int noiseSizeX;
    private final int field_28747;
    private final int noiseSizeZ;
    protected final class_5819 random;
    private final NoiseSampler surfaceDepthNoise;
    protected final BlockState defaultBlock;
    protected final BlockState defaultFluid;
    private final long seed;
    protected final Supplier<ChunkGeneratorSettings> settings;
    private final int worldHeight;
    private final class_5818 field_28748;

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
        this.verticalNoiseResolution = class_5742.method_33101(generationShapeConfig.getSizeVertical());
        this.horizontalNoiseResolution = class_5742.method_33101(generationShapeConfig.getSizeHorizontal());
        this.defaultBlock = chunkGeneratorSettings.getDefaultBlock();
        this.defaultFluid = chunkGeneratorSettings.getDefaultFluid();
        this.noiseSizeX = 16 / this.horizontalNoiseResolution;
        this.field_28747 = generationShapeConfig.getHeight() / this.verticalNoiseResolution;
        this.noiseSizeZ = 16 / this.horizontalNoiseResolution;
        this.random = new ChunkRandom(seed);
        class_5822 lvt8 = new class_5822(this.random);
        this.surfaceDepthNoise = generationShapeConfig.hasSimplexSurfaceNoise()
            ? new OctaveSimplexNoiseSampler(this.random, IntStream.rangeClosed(-3, 0))
            : new OctavePerlinNoiseSampler(this.random, IntStream.rangeClosed(-3, 0));
        this.random.method_33650(2620);
        OctavePerlinNoiseSampler octavePerlinNoiseSampler = new OctavePerlinNoiseSampler(this.random, IntStream.rangeClosed(-15, 0));
        SimplexNoiseSampler simplexNoiseSampler;
        if (generationShapeConfig.hasIslandNoiseOverride()) {
            ChunkRandom chunkRandom = new ChunkRandom(seed);
            chunkRandom.method_33650(17292);
            simplexNoiseSampler = new SimplexNoiseSampler(chunkRandom);
        } else {
            simplexNoiseSampler = null;
        }

        this.field_28748 = new class_5818(
            populationSource,
            this.horizontalNoiseResolution,
            this.verticalNoiseResolution,
            this.field_28747,
            generationShapeConfig,
            lvt8,
            simplexNoiseSampler,
            octavePerlinNoiseSampler
        );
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

    private double[] sampleNoiseColumn(int x, int z, int i, int j) {
        double[] ds = new double[j + 1];
        this.field_28748.method_33648(ds, x, z, this.settings.get().getGenerationShapeConfig(), this.getSeaLevel(), i, j);
        return ds;
    }

    @Override
    public int getHeight(int x, int z, Heightmap.Type heightmapType, HeightLimitView heightLimitView) {
        int i = Math.max(this.settings.get().getGenerationShapeConfig().getMinimumY(), heightLimitView.getBottomSectionLimit());
        int j = Math.min(
            this.settings.get().getGenerationShapeConfig().getMinimumY() + this.settings.get().getGenerationShapeConfig().getHeight(),
            heightLimitView.getTopHeightLimit()
        );
        int k = MathHelper.floorDiv(i, this.verticalNoiseResolution);
        int l = MathHelper.floorDiv(j - i, this.verticalNoiseResolution);
        return l <= 0
            ? heightLimitView.getBottomSectionLimit()
            : this.sampleHeightmap(x, z, null, heightmapType.getBlockPredicate(), k, l).orElse(heightLimitView.getBottomSectionLimit());
    }

    @Override
    public VerticalBlockSample getColumnSample(int x, int z, HeightLimitView heightLimitView) {
        int i = Math.max(this.settings.get().getGenerationShapeConfig().getMinimumY(), heightLimitView.getBottomSectionLimit());
        int j = Math.min(
            this.settings.get().getGenerationShapeConfig().getMinimumY() + this.settings.get().getGenerationShapeConfig().getHeight(),
            heightLimitView.getTopHeightLimit()
        );
        int k = MathHelper.floorDiv(i, this.verticalNoiseResolution);
        int l = MathHelper.floorDiv(j - i, this.verticalNoiseResolution);
        if (l <= 0) {
            return new VerticalBlockSample(i, field_28746);
        }

        BlockState[] blockStates = new BlockState[l * this.verticalNoiseResolution];
        this.sampleHeightmap(x, z, blockStates, null, k, l);
        return new VerticalBlockSample(i, blockStates);
    }

    private OptionalInt sampleHeightmap(int x, int z, @Nullable BlockState[] states, @Nullable Predicate<BlockState> predicate, int i, int j) {
        int k = Math.floorDiv(x, this.horizontalNoiseResolution);
        int l = Math.floorDiv(z, this.horizontalNoiseResolution);
        int m = Math.floorMod(x, this.horizontalNoiseResolution);
        int n = Math.floorMod(z, this.horizontalNoiseResolution);
        double d = (double)m / this.horizontalNoiseResolution;
        double e = (double)n / this.horizontalNoiseResolution;
        double[][] ds = new double[][]{
            this.sampleNoiseColumn(k, l, i, j),
            this.sampleNoiseColumn(k, l + 1, i, j),
            this.sampleNoiseColumn(k + 1, l, i, j),
            this.sampleNoiseColumn(k + 1, l + 1, i, j)
        };

        for (int o = j - 1; o >= 0; o--) {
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
                int y = o * this.verticalNoiseResolution + u;
                int ab = y + i * this.verticalNoiseResolution;
                BlockState blockState = this.method_33643(class_5817.field_28740, x, ab, z, w);
                if (states != null) {
                    states[y] = blockState;
                }

                if (predicate != null && predicate.test(blockState)) {
                    return OptionalInt.of(ab + 1);
                }
            }
        }

        return OptionalInt.empty();
    }

    protected BlockState method_33643(class_5817 lvt1, int i, int j, int k, double d) {
        double e = MathHelper.clamp(d / 200.0, -1.0, 1.0);
        e = e / 2.0 - e * e * e / 24.0;
        e += lvt1.method_33638(i, j, k);
        BlockState blockState;
        if (e > 0.0) {
            blockState = this.defaultBlock;
        } else if (j < this.getSeaLevel()) {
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
        ChunkPos chunkPos = chunk.getPos();
        ProtoChunk protoChunk = (ProtoChunk)chunk;
        Heightmap heightmap = protoChunk.getHeightmap(Heightmap.Type.OCEAN_FLOOR_WG);
        Heightmap heightmap2 = protoChunk.getHeightmap(Heightmap.Type.WORLD_SURFACE_WG);
        int i = Math.max(this.settings.get().getGenerationShapeConfig().getMinimumY(), chunk.getBottomSectionLimit());
        int j = Math.min(
            this.settings.get().getGenerationShapeConfig().getMinimumY() + this.settings.get().getGenerationShapeConfig().getHeight(),
            chunk.getTopHeightLimit()
        );
        int k = MathHelper.floorDiv(i, this.verticalNoiseResolution);
        int l = MathHelper.floorDiv(j - i, this.verticalNoiseResolution);
        if (l > 0) {
            int m = chunkPos.x;
            int n = chunkPos.z;
            int o = chunkPos.getStartX();
            int p = chunkPos.getStartZ();
            class_5817 lvt16 = new class_5817(accessor, chunk);
            double[][][] ds = new double[2][this.noiseSizeZ + 1][l + 1];
            GenerationShapeConfig generationShapeConfig = this.settings.get().getGenerationShapeConfig();

            for (int q = 0; q < this.noiseSizeZ + 1; q++) {
                ds[0][q] = new double[l + 1];
                double[] es = ds[0][q];
                int r = m * this.noiseSizeX;
                int s = n * this.noiseSizeZ + q;
                this.field_28748.method_33648(es, r, s, generationShapeConfig, this.getSeaLevel(), k, l);
                ds[1][q] = new double[l + 1];
            }

            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int t = 0; t < this.noiseSizeX; t++) {
                int u = m * this.noiseSizeX + t + 1;

                for (int v = 0; v < this.noiseSizeZ + 1; v++) {
                    double[] fs = ds[1][v];
                    int w = n * this.noiseSizeZ + v;
                    this.field_28748.method_33648(fs, u, w, generationShapeConfig, this.getSeaLevel(), k, l);
                }

                for (int x = 0; x < this.noiseSizeZ; x++) {
                    ChunkSection chunkSection = protoChunk.getSection(protoChunk.getSections() - 1);
                    chunkSection.lock();

                    for (int y = l - 1; y >= 0; y--) {
                        double d = ds[0][x][y];
                        double e = ds[0][x + 1][y];
                        double f = ds[1][x][y];
                        double g = ds[1][x + 1][y];
                        double h = ds[0][x][y + 1];
                        double z = ds[0][x + 1][y + 1];
                        double ab = ds[1][x][y + 1];
                        double bb = ds[1][x + 1][y + 1];

                        for (int cb = this.verticalNoiseResolution - 1; cb >= 0; cb--) {
                            int db = y * this.verticalNoiseResolution + cb + this.settings.get().getGenerationShapeConfig().getMinimumY();
                            int eb = db & 15;
                            int fb = protoChunk.getSectionIndex(db);
                            if (protoChunk.getSectionIndex(chunkSection.getYOffset()) != fb) {
                                chunkSection.unlock();
                                chunkSection = protoChunk.getSection(fb);
                                chunkSection.lock();
                            }

                            double gb = (double)cb / this.verticalNoiseResolution;
                            double hb = MathHelper.lerp(gb, d, h);
                            double ib = MathHelper.lerp(gb, f, ab);
                            double jb = MathHelper.lerp(gb, e, z);
                            double kb = MathHelper.lerp(gb, g, bb);

                            for (int lb = 0; lb < this.horizontalNoiseResolution; lb++) {
                                int mb = o + t * this.horizontalNoiseResolution + lb;
                                int nb = mb & 15;
                                double ob = (double)lb / this.horizontalNoiseResolution;
                                double pb = MathHelper.lerp(ob, hb, ib);
                                double qb = MathHelper.lerp(ob, jb, kb);

                                for (int rb = 0; rb < this.horizontalNoiseResolution; rb++) {
                                    int sb = p + x * this.horizontalNoiseResolution + rb;
                                    int tb = sb & 15;
                                    double ub = (double)rb / this.horizontalNoiseResolution;
                                    double vb = MathHelper.lerp(ub, pb, qb);
                                    BlockState blockState = this.method_33643(lvt16, mb, db, sb, vb);
                                    if (blockState != AIR) {
                                        if (blockState.getLuminance() != 0) {
                                            mutable.set(mb, db, sb);
                                            protoChunk.addLightSource(mutable);
                                        }

                                        chunkSection.setBlockState(nb, eb, tb, blockState, false);
                                        heightmap.trackUpdate(nb, db, tb, blockState);
                                        heightmap2.trackUpdate(nb, db, tb, blockState);
                                    }
                                }
                            }
                        }
                    }

                    chunkSection.unlock();
                }

                this.method_33644(ds);
            }
        }
    }

    public <T> void method_33644(T[] objects) {
        T object = objects[0];
        objects[0] = objects[1];
        objects[1] = object;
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
            ChunkPos chunkPos = region.method_33561();
            Biome biome = region.getBiome(chunkPos.getStartPos());
            ChunkRandom chunkRandom = new ChunkRandom();
            chunkRandom.setPopulationSeed(region.getSeed(), chunkPos.getStartX(), chunkPos.getStartZ());
            SpawnHelper.populateEntities(region, biome, chunkPos, chunkRandom);
        }
    }
}

