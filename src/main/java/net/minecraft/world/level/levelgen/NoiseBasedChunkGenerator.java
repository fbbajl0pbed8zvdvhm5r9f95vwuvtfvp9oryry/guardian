package net.minecraft.world.level.levelgen;

import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.TerrainShaper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public final class NoiseBasedChunkGenerator extends ChunkGenerator {
    public static final Codec<NoiseBasedChunkGenerator> CODEC = RecordCodecBuilder.create(
        codec -> commonCodec(codec)
            .and(
                codec.group(
                    RegistryOps.retrieveRegistry(Registry.NOISE_REGISTRY).forGetter(generator -> generator.noises),
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.biomeSource),
                    Codec.LONG.fieldOf("seed").stable().forGetter(generator -> generator.seed),
                    NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(generator -> generator.settings)
                )
            )
            .apply(codec, codec.stable(NoiseBasedChunkGenerator::new))
    );
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState[] EMPTY_COLUMN = new BlockState[0];
    protected final BlockState defaultBlock;
    private final Registry<NormalNoise.NoiseParameters> noises;
    private final long seed;
    protected final Holder<NoiseGeneratorSettings> settings;
    private final NoiseRouter router;
    private final Climate.Sampler sampler;
    private final SurfaceSystem surfaceSystem;
    private final Aquifer.FluidPicker globalFluidPicker;

    public NoiseBasedChunkGenerator(
        Registry<StructureSet> structureSets,
        Registry<NormalNoise.NoiseParameters> noises,
        BiomeSource biomeSource,
        long seed,
        Holder<NoiseGeneratorSettings> settings
    ) {
        this(structureSets, noises, biomeSource, biomeSource, seed, settings);
    }

    private NoiseBasedChunkGenerator(
        Registry<StructureSet> structureSets,
        Registry<NormalNoise.NoiseParameters> noises,
        BiomeSource biomeSource,
        BiomeSource runtimeSource,
        long seed,
        Holder<NoiseGeneratorSettings> settings
    ) {
        super(structureSets, Optional.empty(), biomeSource, runtimeSource, seed);
        this.noises = noises;
        this.seed = seed;
        this.settings = settings;
        NoiseGeneratorSettings noiseGeneratorSettings = this.settings.value();
        this.defaultBlock = noiseGeneratorSettings.defaultBlock();
        NoiseSettings noiseSettings = noiseGeneratorSettings.noiseSettings();
        this.router = noiseGeneratorSettings.createNoiseRouter(noises, seed);
        this.sampler = new Climate.Sampler(
            this.router.temperature(),
            this.router.humidity(),
            this.router.continents(),
            this.router.erosion(),
            this.router.depth(),
            this.router.ridges(),
            this.router.spawnTarget()
        );
        Aquifer.FluidStatus fluidStatus = new Aquifer.FluidStatus(-54, Blocks.LAVA.defaultBlockState());
        int i = noiseGeneratorSettings.seaLevel();
        Aquifer.FluidStatus fluidStatus2 = new Aquifer.FluidStatus(i, noiseGeneratorSettings.defaultFluid());
        Aquifer.FluidStatus fluidStatus3 = new Aquifer.FluidStatus(noiseSettings.minY() - 1, Blocks.AIR.defaultBlockState());
        this.globalFluidPicker = (x, y, z) -> y < Math.min(-54, i) ? fluidStatus : fluidStatus2;
        this.surfaceSystem = new SurfaceSystem(noises, this.defaultBlock, i, seed, noiseGeneratorSettings.getRandomSource());
    }

    @Override
    public CompletableFuture<ChunkAccess> createBiomes(
        Registry<Biome> biomeRegistry, Executor executor, Blender blender, StructureFeatureManager manager, ChunkAccess access
    ) {
        return CompletableFuture.supplyAsync(Util.wrapThreadWithTaskName("init_biomes", () -> {
            this.doCreateBiomes(blender, manager, access);
            return access;
        }), Util.backgroundExecutor());
    }

    private void doCreateBiomes(Blender blender, StructureFeatureManager manager, ChunkAccess access) {
        NoiseChunk noiseChunk = access.getOrCreateNoiseChunk(
            this.router, () -> new Beardifier(manager, access), this.settings.value(), this.globalFluidPicker, blender
        );
        BiomeResolver biomeResolver = BelowZeroRetrogen.getBiomeResolver(blender.getBiomeResolver(this.runtimeBiomeSource), access);
        access.fillBiomesFromNoise(biomeResolver, noiseChunk.cachedClimateSampler(this.router));
    }

    @VisibleForDebug
    public NoiseRouter router() {
        return this.router;
    }

    @Override
    public Climate.Sampler climateSampler() {
        return this.sampler;
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public ChunkGenerator withSeed(long seed) {
        return new NoiseBasedChunkGenerator(this.structureSets, this.noises, this.biomeSource.withSeed(seed), seed, this.settings);
    }

    public boolean stable(long seed, ResourceKey<NoiseGeneratorSettings> settingsKey) {
        return this.seed == seed && this.settings.is(settingsKey);
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level) {
        NoiseSettings noiseSettings = this.settings.value().noiseSettings();
        int i = Math.max(noiseSettings.minY(), level.getMinBuildHeight());
        int j = Math.min(noiseSettings.minY() + noiseSettings.height(), level.getMaxBuildHeight());
        int k = Mth.intFloorDiv(i, noiseSettings.getCellHeight());
        int l = Mth.intFloorDiv(j - i, noiseSettings.getCellHeight());
        return l <= 0 ? level.getMinBuildHeight() : this.iterateNoiseColumn(x, z, null, type.isOpaque(), k, l).orElse(level.getMinBuildHeight());
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level) {
        NoiseSettings noiseSettings = this.settings.value().noiseSettings();
        int i = Math.max(noiseSettings.minY(), level.getMinBuildHeight());
        int j = Math.min(noiseSettings.minY() + noiseSettings.height(), level.getMaxBuildHeight());
        int k = Mth.intFloorDiv(i, noiseSettings.getCellHeight());
        int l = Mth.intFloorDiv(j - i, noiseSettings.getCellHeight());
        if (l <= 0) {
            return new NoiseColumn(i, EMPTY_COLUMN);
        }

        BlockState[] blockStates = new BlockState[l * noiseSettings.getCellHeight()];
        this.iterateNoiseColumn(x, z, blockStates, null, k, l);
        return new NoiseColumn(i, blockStates);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, BlockPos pos) {
        DecimalFormat decimalFormat = new DecimalFormat("0.000");
        DensityFunction.SinglePointContext singlePointContext = new DensityFunction.SinglePointContext(pos.getX(), pos.getY(), pos.getZ());
        double d = this.router.ridges().compute(singlePointContext);
        info.add(
            "NoiseRouter T: "
                + decimalFormat.format(this.router.temperature().compute(singlePointContext))
                + " H: "
                + decimalFormat.format(this.router.humidity().compute(singlePointContext))
                + " C: "
                + decimalFormat.format(this.router.continents().compute(singlePointContext))
                + " E: "
                + decimalFormat.format(this.router.erosion().compute(singlePointContext))
                + " D: "
                + decimalFormat.format(this.router.depth().compute(singlePointContext))
                + " W: "
                + decimalFormat.format(d)
                + " PV: "
                + decimalFormat.format(TerrainShaper.peaksAndValleys((float)d))
                + " AS: "
                + decimalFormat.format(this.router.initialDensityWithoutJaggedness().compute(singlePointContext))
                + " N: "
                + decimalFormat.format(this.router.finalDensity().compute(singlePointContext))
        );
    }

    private OptionalInt iterateNoiseColumn(
        int x, int z, @Nullable BlockState[] column, @Nullable Predicate<BlockState> stoppingState, int minCellY, int cellCountY
    ) {
        NoiseSettings noiseSettings = this.settings.value().noiseSettings();
        int i = noiseSettings.getCellWidth();
        int j = noiseSettings.getCellHeight();
        int k = Math.floorDiv(x, i);
        int l = Math.floorDiv(z, i);
        int m = Math.floorMod(x, i);
        int n = Math.floorMod(z, i);
        int o = k * i;
        int p = l * i;
        double d = (double)m / i;
        double e = (double)n / i;
        NoiseChunk noiseChunk = NoiseChunk.forColumn(o, p, minCellY, cellCountY, this.router, this.settings.value(), this.globalFluidPicker);
        noiseChunk.initializeForFirstCellX();
        noiseChunk.advanceCellX(0);

        for (int q = cellCountY - 1; q >= 0; q--) {
            noiseChunk.selectCellYZ(q, 0);

            for (int r = j - 1; r >= 0; r--) {
                int s = (minCellY + q) * j + r;
                double f = (double)r / j;
                noiseChunk.updateForY(s, f);
                noiseChunk.updateForX(x, d);
                noiseChunk.updateForZ(z, e);
                BlockState blockState = noiseChunk.getInterpolatedState();
                BlockState blockState2 = blockState == null ? this.defaultBlock : blockState;
                if (column != null) {
                    int t = q * j + r;
                    column[t] = blockState2;
                }

                if (stoppingState != null && stoppingState.test(blockState2)) {
                    noiseChunk.stopInterpolation();
                    return OptionalInt.of(s + 1);
                }
            }
        }

        noiseChunk.stopInterpolation();
        return OptionalInt.empty();
    }

    @Override
    public void buildSurface(WorldGenRegion level, StructureFeatureManager structureFeatureManager, ChunkAccess chunk) {
        if (!SharedConstants.debugVoidTerrain(chunk.getPos())) {
            WorldGenerationContext worldGenerationContext = new WorldGenerationContext(this, level);
            NoiseGeneratorSettings noiseGeneratorSettings = this.settings.value();
            NoiseChunk noiseChunk = chunk.getOrCreateNoiseChunk(
                this.router, () -> new Beardifier(structureFeatureManager, chunk), noiseGeneratorSettings, this.globalFluidPicker, Blender.of(level)
            );
            this.surfaceSystem
                .buildSurface(
                    level.getBiomeManager(),
                    level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY),
                    noiseGeneratorSettings.useLegacyRandomSource(),
                    worldGenerationContext,
                    chunk,
                    noiseChunk,
                    noiseGeneratorSettings.surfaceRule()
                );
        }
    }

    @Override
    public void applyCarvers(
        WorldGenRegion level,
        long seed,
        BiomeManager biomeManager,
        StructureFeatureManager structureFeatureManager,
        ChunkAccess chunk,
        GenerationStep.Carving step
    ) {
        BiomeManager biomeManager2 = biomeManager.withDifferentSource((x, y, z) -> this.biomeSource.getNoiseBiome(x, y, z, this.climateSampler()));
        WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(RandomSupport.seedUniquifier()));
        int i = 8;
        ChunkPos chunkPos = chunk.getPos();
        NoiseChunk noiseChunk = chunk.getOrCreateNoiseChunk(
            this.router, () -> new Beardifier(structureFeatureManager, chunk), this.settings.value(), this.globalFluidPicker, Blender.of(level)
        );
        Aquifer aquifer = noiseChunk.aquifer();
        CarvingContext carvingContext = new CarvingContext(this, level.registryAccess(), chunk.getHeightAccessorForGeneration(), noiseChunk);
        CarvingMask carvingMask = ((ProtoChunk)chunk).getOrCreateCarvingMask(step);

        for (int j = -8; j <= 8; j++) {
            for (int k = -8; k <= 8; k++) {
                ChunkPos chunkPos2 = new ChunkPos(chunkPos.x + j, chunkPos.z + k);
                ChunkAccess chunkAccess = level.getChunk(chunkPos2.x, chunkPos2.z);
                BiomeGenerationSettings biomeGenerationSettings = chunkAccess.carverBiome(
                        () -> this.biomeSource
                            .getNoiseBiome(QuartPos.fromBlock(chunkPos2.getMinBlockX()), 0, QuartPos.fromBlock(chunkPos2.getMinBlockZ()), this.climateSampler())
                    )
                    .value()
                    .getGenerationSettings();
                Iterable<Holder<ConfiguredWorldCarver<?>>> iterable = biomeGenerationSettings.getCarvers(step);
                int l = 0;

                for (Holder<ConfiguredWorldCarver<?>> holder : iterable) {
                    ConfiguredWorldCarver<?> configuredWorldCarver = holder.value();
                    worldgenRandom.setLargeFeatureSeed(seed + l, chunkPos2.x, chunkPos2.z);
                    if (configuredWorldCarver.isStartChunk(worldgenRandom)) {
                        configuredWorldCarver.carve(carvingContext, chunk, biomeManager2::getBiome, worldgenRandom, aquifer, chunkPos2, carvingMask);
                    }

                    l++;
                }
            }
        }
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, StructureFeatureManager structureFeatureManager, ChunkAccess chunk) {
        NoiseSettings noiseSettings = this.settings.value().noiseSettings();
        LevelHeightAccessor levelHeightAccessor = chunk.getHeightAccessorForGeneration();
        int i = Math.max(noiseSettings.minY(), levelHeightAccessor.getMinBuildHeight());
        int j = Math.min(noiseSettings.minY() + noiseSettings.height(), levelHeightAccessor.getMaxBuildHeight());
        int k = Mth.intFloorDiv(i, noiseSettings.getCellHeight());
        int l = Mth.intFloorDiv(j - i, noiseSettings.getCellHeight());
        if (l <= 0) {
            return CompletableFuture.completedFuture(chunk);
        }

        int m = chunk.getSectionIndex(l * noiseSettings.getCellHeight() - 1 + i);
        int n = chunk.getSectionIndex(i);
        Set<LevelChunkSection> set = Sets.newHashSet();

        for (int o = m; o >= n; o--) {
            LevelChunkSection levelChunkSection = chunk.getSection(o);
            levelChunkSection.acquire();
            set.add(levelChunkSection);
        }

        return CompletableFuture.supplyAsync(
                Util.wrapThreadWithTaskName("wgen_fill_noise", () -> this.doFill(blender, structureFeatureManager, chunk, k, l)), Util.backgroundExecutor()
            )
            .whenCompleteAsync((chunkAccess, throwable) -> {
                for (LevelChunkSection levelChunkSectionx : set) {
                    levelChunkSectionx.release();
                }
            }, executor);
    }

    private ChunkAccess doFill(Blender blender, StructureFeatureManager structureFeatherManager, ChunkAccess chunk, int minCellY, int cellCountY) {
        NoiseGeneratorSettings noiseGeneratorSettings = this.settings.value();
        NoiseChunk noiseChunk = chunk.getOrCreateNoiseChunk(
            this.router, () -> new Beardifier(structureFeatherManager, chunk), noiseGeneratorSettings, this.globalFluidPicker, blender
        );
        Heightmap heightmap = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap heightmap2 = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        ChunkPos chunkPos = chunk.getPos();
        int i = chunkPos.getMinBlockX();
        int j = chunkPos.getMinBlockZ();
        Aquifer aquifer = noiseChunk.aquifer();
        noiseChunk.initializeForFirstCellX();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        NoiseSettings noiseSettings = noiseGeneratorSettings.noiseSettings();
        int k = noiseSettings.getCellWidth();
        int l = noiseSettings.getCellHeight();
        int m = 16 / k;
        int n = 16 / k;

        for (int o = 0; o < m; o++) {
            noiseChunk.advanceCellX(o);

            for (int p = 0; p < n; p++) {
                LevelChunkSection levelChunkSection = chunk.getSection(chunk.getSectionsCount() - 1);

                for (int q = cellCountY - 1; q >= 0; q--) {
                    noiseChunk.selectCellYZ(q, p);

                    for (int r = l - 1; r >= 0; r--) {
                        int s = (minCellY + q) * l + r;
                        int t = s & 15;
                        int u = chunk.getSectionIndex(s);
                        if (chunk.getSectionIndex(levelChunkSection.bottomBlockY()) != u) {
                            levelChunkSection = chunk.getSection(u);
                        }

                        double d = (double)r / l;
                        noiseChunk.updateForY(s, d);

                        for (int v = 0; v < k; v++) {
                            int w = i + o * k + v;
                            int x = w & 15;
                            double e = (double)v / k;
                            noiseChunk.updateForX(w, e);

                            for (int y = 0; y < k; y++) {
                                int z = j + p * k + y;
                                int ab = z & 15;
                                double f = (double)y / k;
                                noiseChunk.updateForZ(z, f);
                                BlockState blockState = noiseChunk.getInterpolatedState();
                                if (blockState == null) {
                                    blockState = this.defaultBlock;
                                }

                                blockState = this.debugPreliminarySurfaceLevel(noiseChunk, w, s, z, blockState);
                                if (blockState != AIR && !SharedConstants.debugVoidTerrain(chunk.getPos())) {
                                    if (blockState.getLightEmission() != 0 && chunk instanceof ProtoChunk) {
                                        mutableBlockPos.set(w, s, z);
                                        ((ProtoChunk)chunk).addLight(mutableBlockPos);
                                    }

                                    levelChunkSection.setBlockState(x, t, ab, blockState, false);
                                    heightmap.update(x, s, ab, blockState);
                                    heightmap2.update(x, s, ab, blockState);
                                    if (aquifer.shouldScheduleFluidUpdate() && !blockState.getFluidState().isEmpty()) {
                                        mutableBlockPos.set(w, s, z);
                                        chunk.markPosForPostprocessing(mutableBlockPos);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            noiseChunk.swapSlices();
        }

        noiseChunk.stopInterpolation();
        return chunk;
    }

    private BlockState debugPreliminarySurfaceLevel(NoiseChunk chunk, int x, int y, int z, BlockState state) {
        return state;
    }

    @Override
    public int getGenDepth() {
        return this.settings.value().noiseSettings().height();
    }

    @Override
    public int getSeaLevel() {
        return this.settings.value().seaLevel();
    }

    @Override
    public int getMinY() {
        return this.settings.value().noiseSettings().minY();
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion level) {
        if (!this.settings.value().disableMobGeneration()) {
            ChunkPos chunkPos = level.getCenter();
            Holder<Biome> holder = level.getBiome(chunkPos.getWorldPosition().atY(level.getMaxBuildHeight() - 1));
            WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(RandomSupport.seedUniquifier()));
            worldgenRandom.setDecorationSeed(level.getSeed(), chunkPos.getMinBlockX(), chunkPos.getMinBlockZ());
            NaturalSpawner.spawnMobsForChunkGeneration(level, holder, chunkPos, worldgenRandom);
        }
    }

    @Deprecated
    public Optional<BlockState> topMaterial(
        CarvingContext context, Function<BlockPos, Holder<Biome>> biomeMapper, ChunkAccess access, NoiseChunk chunk, BlockPos pos, boolean hasFluid
    ) {
        return this.surfaceSystem.topMaterial(this.settings.value().surfaceRule(), context, biomeMapper, access, chunk, pos, hasFluid);
    }
}

