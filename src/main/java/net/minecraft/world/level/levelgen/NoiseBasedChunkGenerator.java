package net.minecraft.world.level.levelgen;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.DoubleFunction;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;
import net.minecraft.world.level.levelgen.synth.PerlinSimplexNoise;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.minecraft.world.level.levelgen.synth.SurfaceNoise;

public final class NoiseBasedChunkGenerator extends ChunkGenerator {
    public static final Codec<NoiseBasedChunkGenerator> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                BiomeSource.CODEC.fieldOf("biome_source").forGetter(noiseBasedChunkGenerator -> noiseBasedChunkGenerator.biomeSource),
                Codec.LONG.fieldOf("seed").stable().forGetter(noiseBasedChunkGenerator -> noiseBasedChunkGenerator.seed),
                NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(noiseBasedChunkGenerator -> noiseBasedChunkGenerator.settings)
            )
            .apply(instance, instance.stable(NoiseBasedChunkGenerator::new))
    );
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState[] EMPTY_COLUMN = new BlockState[0];
    private final int cellHeight;
    private final int cellWidth;
    final int cellCountX;
    final int cellCountY;
    final int cellCountZ;
    private final SurfaceNoise surfaceNoise;
    private final NormalNoise barrierNoise;
    private final NormalNoise waterLevelNoise;
    private final NormalNoise lavaNoise;
    protected final BlockState defaultBlock;
    protected final BlockState defaultFluid;
    private final long seed;
    protected final Supplier<NoiseGeneratorSettings> settings;
    private final int height;
    private final NoiseSampler sampler;
    private final BaseStoneSource baseStoneSource;
    final OreVeinifier oreVeinifier;
    final NoodleCavifier noodleCavifier;

    public NoiseBasedChunkGenerator(BiomeSource biomeSource, long seed, Supplier<NoiseGeneratorSettings> settings) {
        this(biomeSource, biomeSource, seed, settings);
    }

    private NoiseBasedChunkGenerator(BiomeSource biomeSource, BiomeSource runtimeBiomeSource, long seed, Supplier<NoiseGeneratorSettings> settings) {
        super(biomeSource, runtimeBiomeSource, settings.get().structureSettings(), seed);
        this.seed = seed;
        NoiseGeneratorSettings noiseGeneratorSettings = settings.get();
        this.settings = settings;
        NoiseSettings noiseSettings = noiseGeneratorSettings.noiseSettings();
        this.height = noiseSettings.height();
        this.cellHeight = QuartPos.toBlock(noiseSettings.noiseSizeVertical());
        this.cellWidth = QuartPos.toBlock(noiseSettings.noiseSizeHorizontal());
        this.defaultBlock = noiseGeneratorSettings.getDefaultBlock();
        this.defaultFluid = noiseGeneratorSettings.getDefaultFluid();
        this.cellCountX = 16 / this.cellWidth;
        this.cellCountY = noiseSettings.height() / this.cellHeight;
        this.cellCountZ = 16 / this.cellWidth;
        WorldgenRandom worldgenRandom = new WorldgenRandom(seed);
        BlendedNoise blendedNoise = new BlendedNoise(worldgenRandom);
        this.surfaceNoise = noiseSettings.useSimplexSurfaceNoise()
            ? new PerlinSimplexNoise(worldgenRandom, IntStream.rangeClosed(-3, 0))
            : new PerlinNoise(worldgenRandom, IntStream.rangeClosed(-3, 0));
        worldgenRandom.consumeCount(2620);
        PerlinNoise perlinNoise = new PerlinNoise(worldgenRandom, IntStream.rangeClosed(-15, 0));
        SimplexNoise simplexNoise;
        if (noiseSettings.islandNoiseOverride()) {
            WorldgenRandom worldgenRandom2 = new WorldgenRandom(seed);
            worldgenRandom2.consumeCount(17292);
            simplexNoise = new SimplexNoise(worldgenRandom2);
        } else {
            simplexNoise = null;
        }

        this.barrierNoise = NormalNoise.create(new SimpleRandomSource(worldgenRandom.nextLong()), -3, 1.0);
        this.waterLevelNoise = NormalNoise.create(new SimpleRandomSource(worldgenRandom.nextLong()), -3, 1.0, 0.0, 2.0);
        this.lavaNoise = NormalNoise.create(new SimpleRandomSource(worldgenRandom.nextLong()), -1, 1.0, 0.0);
        NoiseModifier noiseModifier;
        if (noiseGeneratorSettings.isNoiseCavesEnabled()) {
            noiseModifier = new Cavifier(worldgenRandom, noiseSettings.minY() / this.cellHeight);
        } else {
            noiseModifier = NoiseModifier.PASSTHROUGH;
        }

        this.sampler = new NoiseSampler(
            biomeSource, this.cellWidth, this.cellHeight, this.cellCountY, noiseSettings, blendedNoise, simplexNoise, perlinNoise, noiseModifier
        );
        this.baseStoneSource = new DepthBasedReplacingBaseStoneSource(seed, this.defaultBlock, Blocks.DEEPSLATE.defaultBlockState(), noiseGeneratorSettings);
        this.oreVeinifier = new OreVeinifier(seed, this.defaultBlock, this.cellWidth, this.cellHeight, noiseGeneratorSettings.noiseSettings().minY());
        this.noodleCavifier = new NoodleCavifier(seed);
    }

    private boolean isAquifersEnabled() {
        return this.settings.get().isAquifersEnabled();
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public ChunkGenerator withSeed(long seed) {
        return new NoiseBasedChunkGenerator(this.biomeSource.withSeed(seed), seed, this.settings);
    }

    public boolean stable(long seed, ResourceKey<NoiseGeneratorSettings> settingsKey) {
        return this.seed == seed && this.settings.get().stable(settingsKey);
    }

    private double[] makeAndFillNoiseColumn(int i, int j, int k, int l) {
        double[] ds = new double[l + 1];
        this.fillNoiseColumn(ds, i, j, k, l);
        return ds;
    }

    private void fillNoiseColumn(double[] ds, int i, int j, int k, int l) {
        NoiseSettings noiseSettings = this.settings.get().noiseSettings();
        this.sampler.fillNoiseColumn(ds, i, j, noiseSettings, this.getSeaLevel(), k, l);
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types heightmap, LevelHeightAccessor level) {
        int i = Math.max(this.settings.get().noiseSettings().minY(), level.getMinBuildHeight());
        int j = Math.min(this.settings.get().noiseSettings().minY() + this.settings.get().noiseSettings().height(), level.getMaxBuildHeight());
        int k = Mth.intFloorDiv(i, this.cellHeight);
        int l = Mth.intFloorDiv(j - i, this.cellHeight);
        return l <= 0 ? level.getMinBuildHeight() : this.iterateNoiseColumn(x, z, null, heightmap.isOpaque(), k, l).orElse(level.getMinBuildHeight());
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level) {
        int i = Math.max(this.settings.get().noiseSettings().minY(), level.getMinBuildHeight());
        int j = Math.min(this.settings.get().noiseSettings().minY() + this.settings.get().noiseSettings().height(), level.getMaxBuildHeight());
        int k = Mth.intFloorDiv(i, this.cellHeight);
        int l = Mth.intFloorDiv(j - i, this.cellHeight);
        if (l <= 0) {
            return new NoiseColumn(i, EMPTY_COLUMN);
        }

        BlockState[] blockStates = new BlockState[l * this.cellHeight];
        this.iterateNoiseColumn(x, z, blockStates, null, k, l);
        return new NoiseColumn(i, blockStates);
    }

    @Override
    public BaseStoneSource getBaseStoneSource() {
        return this.baseStoneSource;
    }

    private OptionalInt iterateNoiseColumn(int i, int j, @Nullable BlockState[] blockStates, @Nullable Predicate<BlockState> predicate, int k, int l) {
        int m = SectionPos.blockToSectionCoord(i);
        int n = SectionPos.blockToSectionCoord(j);
        int o = Math.floorDiv(i, this.cellWidth);
        int p = Math.floorDiv(j, this.cellWidth);
        int q = Math.floorMod(i, this.cellWidth);
        int r = Math.floorMod(j, this.cellWidth);
        double d = (double)q / this.cellWidth;
        double e = (double)r / this.cellWidth;
        double[][] ds = new double[][]{
            this.makeAndFillNoiseColumn(o, p, k, l),
            this.makeAndFillNoiseColumn(o, p + 1, k, l),
            this.makeAndFillNoiseColumn(o + 1, p, k, l),
            this.makeAndFillNoiseColumn(o + 1, p + 1, k, l)
        };
        Aquifer aquifer = this.getAquifer(k, l, new ChunkPos(m, n));

        for (int s = l - 1; s >= 0; s--) {
            double f = ds[0][s];
            double g = ds[1][s];
            double h = ds[2][s];
            double t = ds[3][s];
            double u = ds[0][s + 1];
            double v = ds[1][s + 1];
            double w = ds[2][s + 1];
            double x = ds[3][s + 1];

            for (int y = this.cellHeight - 1; y >= 0; y--) {
                double z = (double)y / this.cellHeight;
                double ab = Mth.lerp3(z, d, e, f, u, h, w, g, v, t, x);
                int bb = s * this.cellHeight + y;
                int cb = bb + k * this.cellHeight;
                BlockState blockState = this.updateNoiseAndGenerateBaseState(
                    Beardifier.NO_BEARDS, aquifer, this.baseStoneSource, NoiseModifier.PASSTHROUGH, i, cb, j, ab
                );
                if (blockStates != null) {
                    blockStates[bb] = blockState;
                }

                if (predicate != null && predicate.test(blockState)) {
                    return OptionalInt.of(cb + 1);
                }
            }
        }

        return OptionalInt.empty();
    }

    private Aquifer getAquifer(int i, int j, ChunkPos chunkPos) {
        return !this.isAquifersEnabled()
            ? Aquifer.createDisabled(this.getSeaLevel(), this.defaultFluid)
            : Aquifer.create(
                chunkPos, this.barrierNoise, this.waterLevelNoise, this.lavaNoise, this.settings.get(), this.sampler, i * this.cellHeight, j * this.cellHeight
            );
    }

    protected BlockState updateNoiseAndGenerateBaseState(
        Beardifier beardifier, Aquifer aquifer, BaseStoneSource baseStoneSource, NoiseModifier noiseModifier, int i, int j, int k, double d
    ) {
        double e = Mth.clamp(d / 200.0, -1.0, 1.0);
        e = e / 2.0 - e * e * e / 24.0;
        e = noiseModifier.modifyNoise(e, i, j, k);
        e += beardifier.beardifyOrBury(i, j, k);
        return aquifer.computeState(baseStoneSource, i, j, k, e);
    }

    /**
     * Generate the SURFACE part of a chunk
     */
    @Override
    public void buildSurfaceAndBedrock(WorldGenRegion level, ChunkAccess chunk) {
        ChunkPos chunkPos = chunk.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        WorldgenRandom worldgenRandom = new WorldgenRandom();
        worldgenRandom.setBaseChunkSeed(i, j);
        ChunkPos chunkPos2 = chunk.getPos();
        int k = chunkPos2.getMinBlockX();
        int l = chunkPos2.getMinBlockZ();
        double d = 0.0625;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int m = 0; m < 16; m++) {
            for (int n = 0; n < 16; n++) {
                int o = k + m;
                int p = l + n;
                int q = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, m, n) + 1;
                double e = this.surfaceNoise.getSurfaceNoiseValue(o * 0.0625, p * 0.0625, 0.0625, m * 0.0625) * 15.0;
                int r = this.settings.get().getMinSurfaceLevel();
                level.getBiome(mutableBlockPos.set(k + m, q, l + n))
                    .buildSurfaceAt(worldgenRandom, chunk, o, p, q, e, this.defaultBlock, this.defaultFluid, this.getSeaLevel(), r, level.getSeed());
            }
        }

        this.setBedrock(chunk, worldgenRandom);
    }

    private void setBedrock(ChunkAccess chunk, Random random) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int i = chunk.getPos().getMinBlockX();
        int j = chunk.getPos().getMinBlockZ();
        NoiseGeneratorSettings noiseGeneratorSettings = this.settings.get();
        int k = noiseGeneratorSettings.noiseSettings().minY();
        int l = k + noiseGeneratorSettings.getBedrockFloorPosition();
        int m = this.height - 1 + k - noiseGeneratorSettings.getBedrockRoofPosition();
        int n = 5;
        int o = chunk.getMinBuildHeight();
        int p = chunk.getMaxBuildHeight();
        boolean bl = m + 5 - 1 >= o && m < p;
        boolean bl2 = l + 5 - 1 >= o && l < p;
        if (bl || bl2) {
            for (BlockPos blockPos : BlockPos.betweenClosed(i, 0, j, i + 15, 0, j + 15)) {
                if (bl) {
                    for (int q = 0; q < 5; q++) {
                        if (q <= random.nextInt(5)) {
                            chunk.setBlockState(mutableBlockPos.set(blockPos.getX(), m - q, blockPos.getZ()), Blocks.BEDROCK.defaultBlockState(), false);
                        }
                    }
                }

                if (bl2) {
                    for (int r = 4; r >= 0; r--) {
                        if (r <= random.nextInt(5)) {
                            chunk.setBlockState(mutableBlockPos.set(blockPos.getX(), l + r, blockPos.getZ()), Blocks.BEDROCK.defaultBlockState(), false);
                        }
                    }
                }
            }
        }
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, StructureFeatureManager structureManager, ChunkAccess chunk) {
        NoiseSettings noiseSettings = this.settings.get().noiseSettings();
        int i = Math.max(noiseSettings.minY(), chunk.getMinBuildHeight());
        int j = Math.min(noiseSettings.minY() + noiseSettings.height(), chunk.getMaxBuildHeight());
        int k = Mth.intFloorDiv(i, this.cellHeight);
        int l = Mth.intFloorDiv(j - i, this.cellHeight);
        if (l <= 0) {
            return CompletableFuture.completedFuture(chunk);
        }

        int m = chunk.getSectionIndex(l * this.cellHeight - 1 + i);
        int n = chunk.getSectionIndex(i);
        return CompletableFuture.supplyAsync(() -> {
            Set<LevelChunkSection> set = Sets.newHashSet();

            try {
                for (int mx = m; mx >= n; mx--) {
                    LevelChunkSection levelChunkSection = chunk.getOrCreateSection(mx);
                    levelChunkSection.acquire();
                    set.add(levelChunkSection);
                }

                return this.doFill(structureManager, chunk, k, l);
            } finally {
                for (LevelChunkSection levelChunkSection3 : set) {
                    levelChunkSection3.release();
                }
            }
        }, Util.backgroundExecutor());
    }

    private ChunkAccess doFill(StructureFeatureManager structureManager, ChunkAccess chunk, int i, int j) {
        Heightmap heightmap = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap heightmap2 = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        ChunkPos chunkPos = chunk.getPos();
        int k = chunkPos.getMinBlockX();
        int l = chunkPos.getMinBlockZ();
        Beardifier beardifier = new Beardifier(structureManager, chunk);
        Aquifer aquifer = this.getAquifer(i, j, chunkPos);
        NoiseInterpolator noiseInterpolator = new NoiseInterpolator(this.cellCountX, j, this.cellCountZ, chunkPos, i, this::fillNoiseColumn);
        List<NoiseInterpolator> list = Lists.newArrayList(noiseInterpolator);
        Consumer<NoiseInterpolator> consumer = list::add;
        DoubleFunction<BaseStoneSource> doubleFunction = this.createBaseStoneSource(i, chunkPos, consumer);
        DoubleFunction<NoiseModifier> doubleFunction2 = this.createCaveNoiseModifier(i, chunkPos, consumer);
        list.forEach(NoiseInterpolator::initializeForFirstCellX);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int m = 0; m < this.cellCountX; m++) {
            int n = m;
            list.forEach(noiseInterpolatorx -> noiseInterpolatorx.advanceCellX(n));

            for (int o = 0; o < this.cellCountZ; o++) {
                LevelChunkSection levelChunkSection = chunk.getOrCreateSection(chunk.getSectionsCount() - 1);

                for (int p = j - 1; p >= 0; p--) {
                    int q = o;
                    int r = p;
                    list.forEach(noiseInterpolatorx -> noiseInterpolatorx.selectCellYZ(r, q));

                    for (int s = this.cellHeight - 1; s >= 0; s--) {
                        int t = (i + p) * this.cellHeight + s;
                        int u = t & 15;
                        int v = chunk.getSectionIndex(t);
                        if (chunk.getSectionIndex(levelChunkSection.bottomBlockY()) != v) {
                            levelChunkSection = chunk.getOrCreateSection(v);
                        }

                        double d = (double)s / this.cellHeight;
                        list.forEach(noiseInterpolatorx -> noiseInterpolatorx.updateForY(d));

                        for (int w = 0; w < this.cellWidth; w++) {
                            int x = k + m * this.cellWidth + w;
                            int y = x & 15;
                            double e = (double)w / this.cellWidth;
                            list.forEach(noiseInterpolatorx -> noiseInterpolatorx.updateForX(e));

                            for (int z = 0; z < this.cellWidth; z++) {
                                int ab = l + o * this.cellWidth + z;
                                int bb = ab & 15;
                                double f = (double)z / this.cellWidth;
                                double g = noiseInterpolator.calculateValue(f);
                                BlockState blockState = this.updateNoiseAndGenerateBaseState(
                                    beardifier, aquifer, doubleFunction.apply(f), doubleFunction2.apply(f), x, t, ab, g
                                );
                                if (blockState != AIR) {
                                    if (blockState.getLightEmission() != 0 && chunk instanceof ProtoChunk) {
                                        mutableBlockPos.set(x, t, ab);
                                        ((ProtoChunk)chunk).addLight(mutableBlockPos);
                                    }

                                    levelChunkSection.setBlockState(y, u, bb, blockState, false);
                                    heightmap.update(y, t, bb, blockState);
                                    heightmap2.update(y, t, bb, blockState);
                                    if (aquifer.shouldScheduleFluidUpdate() && !blockState.getFluidState().isEmpty()) {
                                        mutableBlockPos.set(x, t, ab);
                                        chunk.getLiquidTicks().scheduleTick(mutableBlockPos, blockState.getFluidState().getType(), 0);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            list.forEach(NoiseInterpolator::swapSlices);
        }

        return chunk;
    }

    private DoubleFunction<NoiseModifier> createCaveNoiseModifier(int cellNoiseMinY, ChunkPos chunkPos, Consumer<NoiseInterpolator> consumer) {
        if (!this.settings.get().isNoodleCavesEnabled()) {
            return d -> NoiseModifier.PASSTHROUGH;
        }

        NoiseBasedChunkGenerator.NoodleCaveNoiseModifier noodleCaveNoiseModifier = new NoiseBasedChunkGenerator.NoodleCaveNoiseModifier(chunkPos, cellNoiseMinY);
        noodleCaveNoiseModifier.listInterpolators(consumer);
        return noodleCaveNoiseModifier::prepare;
    }

    private DoubleFunction<BaseStoneSource> createBaseStoneSource(int i, ChunkPos chunkPos, Consumer<NoiseInterpolator> consumer) {
        if (!this.settings.get().isOreVeinsEnabled()) {
            return d -> this.baseStoneSource;
        }

        NoiseBasedChunkGenerator.OreVeinNoiseSource oreVeinNoiseSource = new NoiseBasedChunkGenerator.OreVeinNoiseSource(chunkPos, i, this.seed + 1L);
        oreVeinNoiseSource.listInterpolators(consumer);
        BaseStoneSource baseStoneSource = (ix, j, k) -> {
            BlockState blockState = oreVeinNoiseSource.getBaseBlock(ix, j, k);
            return blockState != this.defaultBlock ? blockState : this.baseStoneSource.getBaseBlock(ix, j, k);
        };
        return d -> {
            oreVeinNoiseSource.prepare(d);
            return baseStoneSource;
        };
    }

    @Override
    protected Aquifer createAquifer(ChunkAccess chunk) {
        ChunkPos chunkPos = chunk.getPos();
        int i = Math.max(this.settings.get().noiseSettings().minY(), chunk.getMinBuildHeight());
        int j = Mth.intFloorDiv(i, this.cellHeight);
        return this.getAquifer(j, this.cellCountY, chunkPos);
    }

    @Override
    public int getGenDepth() {
        return this.height;
    }

    @Override
    public int getSeaLevel() {
        return this.settings.get().seaLevel();
    }

    @Override
    public int getMinY() {
        return this.settings.get().noiseSettings().minY();
    }

    @Override
    public WeightedRandomList<MobSpawnSettings.SpawnerData> getMobsAt(Biome biome, StructureFeatureManager structureManager, MobCategory category, BlockPos pos) {
        if (structureManager.getStructureAt(pos, true, StructureFeature.SWAMP_HUT).isValid()) {
            if (category == MobCategory.MONSTER) {
                return StructureFeature.SWAMP_HUT.getSpecialEnemies();
            }

            if (category == MobCategory.CREATURE) {
                return StructureFeature.SWAMP_HUT.getSpecialAnimals();
            }
        }

        if (category == MobCategory.MONSTER) {
            if (structureManager.getStructureAt(pos, false, StructureFeature.PILLAGER_OUTPOST).isValid()) {
                return StructureFeature.PILLAGER_OUTPOST.getSpecialEnemies();
            }

            if (structureManager.getStructureAt(pos, false, StructureFeature.OCEAN_MONUMENT).isValid()) {
                return StructureFeature.OCEAN_MONUMENT.getSpecialEnemies();
            }

            if (structureManager.getStructureAt(pos, true, StructureFeature.NETHER_BRIDGE).isValid()) {
                return StructureFeature.NETHER_BRIDGE.getSpecialEnemies();
            }
        }

        return category == MobCategory.UNDERGROUND_WATER_CREATURE && structureManager.getStructureAt(pos, false, StructureFeature.OCEAN_MONUMENT).isValid()
            ? StructureFeature.OCEAN_MONUMENT.getSpecialUndergroundWaterAnimals()
            : super.getMobsAt(biome, structureManager, category, pos);
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
        if (!this.settings.get().disableMobGeneration()) {
            ChunkPos chunkPos = region.getCenter();
            Biome biome = region.getBiome(chunkPos.getWorldPosition());
            WorldgenRandom worldgenRandom = new WorldgenRandom();
            worldgenRandom.setDecorationSeed(region.getSeed(), chunkPos.getMinBlockX(), chunkPos.getMinBlockZ());
            NaturalSpawner.spawnMobsForChunkGeneration(region, biome, chunkPos, worldgenRandom);
        }
    }

    class NoodleCaveNoiseModifier implements NoiseModifier {
        private final NoiseInterpolator toggle;
        private final NoiseInterpolator thickness;
        private final NoiseInterpolator ridgeA;
        private final NoiseInterpolator ridgeB;
        private double factorZ;

        public NoodleCaveNoiseModifier(ChunkPos chunkPos, int cellNoiseMinY) {
            this.toggle = new NoiseInterpolator(
                NoiseBasedChunkGenerator.this.cellCountX,
                NoiseBasedChunkGenerator.this.cellCountY,
                NoiseBasedChunkGenerator.this.cellCountZ,
                chunkPos,
                cellNoiseMinY,
                NoiseBasedChunkGenerator.this.noodleCavifier::fillToggleNoiseColumn
            );
            this.thickness = new NoiseInterpolator(
                NoiseBasedChunkGenerator.this.cellCountX,
                NoiseBasedChunkGenerator.this.cellCountY,
                NoiseBasedChunkGenerator.this.cellCountZ,
                chunkPos,
                cellNoiseMinY,
                NoiseBasedChunkGenerator.this.noodleCavifier::fillThicknessNoiseColumn
            );
            this.ridgeA = new NoiseInterpolator(
                NoiseBasedChunkGenerator.this.cellCountX,
                NoiseBasedChunkGenerator.this.cellCountY,
                NoiseBasedChunkGenerator.this.cellCountZ,
                chunkPos,
                cellNoiseMinY,
                NoiseBasedChunkGenerator.this.noodleCavifier::fillRidgeANoiseColumn
            );
            this.ridgeB = new NoiseInterpolator(
                NoiseBasedChunkGenerator.this.cellCountX,
                NoiseBasedChunkGenerator.this.cellCountY,
                NoiseBasedChunkGenerator.this.cellCountZ,
                chunkPos,
                cellNoiseMinY,
                NoiseBasedChunkGenerator.this.noodleCavifier::fillRidgeBNoiseColumn
            );
        }

        public NoiseModifier prepare(double factorZ) {
            this.factorZ = factorZ;
            return this;
        }

        @Override
        public double modifyNoise(double d, int i, int j, int k) {
            double e = this.toggle.calculateValue(this.factorZ);
            double f = this.thickness.calculateValue(this.factorZ);
            double g = this.ridgeA.calculateValue(this.factorZ);
            double h = this.ridgeB.calculateValue(this.factorZ);
            return NoiseBasedChunkGenerator.this.noodleCavifier.noodleCavify(d, i, j, k, e, f, g, h, NoiseBasedChunkGenerator.this.getMinY());
        }

        public void listInterpolators(Consumer<NoiseInterpolator> consumer) {
            consumer.accept(this.toggle);
            consumer.accept(this.thickness);
            consumer.accept(this.ridgeA);
            consumer.accept(this.ridgeB);
        }
    }

    class OreVeinNoiseSource implements BaseStoneSource {
        private final NoiseInterpolator veininess;
        private final NoiseInterpolator veinA;
        private final NoiseInterpolator veinB;
        private double factorZ;
        private final long seed;
        private final WorldgenRandom random = new WorldgenRandom();

        public OreVeinNoiseSource(ChunkPos chunkPos, int cellNoiseMinY, long seed) {
            this.veininess = new NoiseInterpolator(
                NoiseBasedChunkGenerator.this.cellCountX,
                NoiseBasedChunkGenerator.this.cellCountY,
                NoiseBasedChunkGenerator.this.cellCountZ,
                chunkPos,
                cellNoiseMinY,
                NoiseBasedChunkGenerator.this.oreVeinifier::fillVeininessNoiseColumn
            );
            this.veinA = new NoiseInterpolator(
                NoiseBasedChunkGenerator.this.cellCountX,
                NoiseBasedChunkGenerator.this.cellCountY,
                NoiseBasedChunkGenerator.this.cellCountZ,
                chunkPos,
                cellNoiseMinY,
                NoiseBasedChunkGenerator.this.oreVeinifier::fillNoiseColumnA
            );
            this.veinB = new NoiseInterpolator(
                NoiseBasedChunkGenerator.this.cellCountX,
                NoiseBasedChunkGenerator.this.cellCountY,
                NoiseBasedChunkGenerator.this.cellCountZ,
                chunkPos,
                cellNoiseMinY,
                NoiseBasedChunkGenerator.this.oreVeinifier::fillNoiseColumnB
            );
            this.seed = seed;
        }

        public void listInterpolators(Consumer<NoiseInterpolator> consumer) {
            consumer.accept(this.veininess);
            consumer.accept(this.veinA);
            consumer.accept(this.veinB);
        }

        public void prepare(double factorZ) {
            this.factorZ = factorZ;
        }

        @Override
        public BlockState getBaseBlock(int x, int y, int z) {
            double d = this.veininess.calculateValue(this.factorZ);
            double e = this.veinA.calculateValue(this.factorZ);
            double f = this.veinB.calculateValue(this.factorZ);
            this.random.setBaseStoneSeed(this.seed, x, y, z);
            return NoiseBasedChunkGenerator.this.oreVeinifier.oreVeinify(this.random, x, y, z, d, e, f);
        }
    }
}

