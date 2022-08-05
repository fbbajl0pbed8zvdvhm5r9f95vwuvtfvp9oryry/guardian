package net.minecraft.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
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
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.apache.commons.lang3.mutable.MutableObject;

public final class NoiseBasedChunkGenerator extends ChunkGenerator {
    public static final Codec<NoiseBasedChunkGenerator> CODEC = RecordCodecBuilder.create(
        instance -> commonCodec(instance)
            .and(
                instance.group(
                    RegistryOps.retrieveRegistry(Registry.NOISE_REGISTRY).forGetter(generator -> generator.noises),
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.biomeSource),
                    NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(noiseBasedChunkGenerator -> noiseBasedChunkGenerator.settings)
                )
            )
            .apply(instance, instance.stable(NoiseBasedChunkGenerator::new))
    );
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    protected final BlockState defaultBlock;
    private final Registry<NormalNoise.NoiseParameters> noises;
    protected final Holder<NoiseGeneratorSettings> settings;
    private final Aquifer.FluidPicker globalFluidPicker;

    public NoiseBasedChunkGenerator(
        Registry<StructureSet> structureSets, Registry<NormalNoise.NoiseParameters> noises, BiomeSource biomeSource, Holder<NoiseGeneratorSettings> settings
    ) {
        super(structureSets, Optional.empty(), biomeSource);
        this.noises = noises;
        this.settings = settings;
        NoiseGeneratorSettings noiseGeneratorSettings = this.settings.value();
        this.defaultBlock = noiseGeneratorSettings.defaultBlock();
        Aquifer.FluidStatus fluidStatus = new Aquifer.FluidStatus(-54, Blocks.LAVA.defaultBlockState());
        int i = noiseGeneratorSettings.seaLevel();
        Aquifer.FluidStatus fluidStatus2 = new Aquifer.FluidStatus(i, noiseGeneratorSettings.defaultFluid());
        Aquifer.FluidStatus fluidStatus3 = new Aquifer.FluidStatus(DimensionType.MIN_Y * 2, Blocks.AIR.defaultBlockState());
        this.globalFluidPicker = (j, k, l) -> k < Math.min(-54, i) ? fluidStatus : fluidStatus2;
    }

    @Override
    public CompletableFuture<ChunkAccess> createBiomes(
        Registry<Biome> biomeRegistry, Executor executor, RandomState random, Blender blender, StructureManager structureManager, ChunkAccess chunk
    ) {
        return CompletableFuture.supplyAsync(Util.wrapThreadWithTaskName("init_biomes", () -> {
            this.doCreateBiomes(blender, random, structureManager, chunk);
            return chunk;
        }), Util.backgroundExecutor());
    }

    private void doCreateBiomes(Blender blender, RandomState random, StructureManager structureManager, ChunkAccess chunk) {
        NoiseChunk noiseChunk = chunk.getOrCreateNoiseChunk(chunkAccess -> this.createNoiseChunk(chunkAccess, structureManager, blender, random));
        BiomeResolver biomeResolver = BelowZeroRetrogen.getBiomeResolver(blender.getBiomeResolver(this.biomeSource), chunk);
        chunk.fillBiomesFromNoise(biomeResolver, noiseChunk.cachedClimateSampler(random.router(), this.settings.value().spawnTarget()));
    }

    private NoiseChunk createNoiseChunk(ChunkAccess chunk, StructureManager structureManager, Blender blender, RandomState random) {
        return NoiseChunk.forChunk(
            chunk, random, Beardifier.forStructuresInChunk(structureManager, chunk.getPos()), this.settings.value(), this.globalFluidPicker, blender
        );
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    public Holder<NoiseGeneratorSettings> generatorSettings() {
        return this.settings;
    }

    public boolean stable(ResourceKey<NoiseGeneratorSettings> settings) {
        return this.settings.is(settings);
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        return this.iterateNoiseColumn(level, random, x, z, null, type.isOpaque()).orElse(level.getMinBuildHeight());
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor height, RandomState random) {
        MutableObject<NoiseColumn> mutableObject = new MutableObject<>();
        this.iterateNoiseColumn(height, random, x, z, mutableObject, null);
        return mutableObject.getValue();
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        DecimalFormat decimalFormat = new DecimalFormat("0.000");
        NoiseRouter noiseRouter = random.router();
        DensityFunction.SinglePointContext singlePointContext = new DensityFunction.SinglePointContext(pos.getX(), pos.getY(), pos.getZ());
        double d = noiseRouter.ridges().compute(singlePointContext);
        info.add(
            "NoiseRouter T: "
                + decimalFormat.format(noiseRouter.temperature().compute(singlePointContext))
                + " V: "
                + decimalFormat.format(noiseRouter.vegetation().compute(singlePointContext))
                + " C: "
                + decimalFormat.format(noiseRouter.continents().compute(singlePointContext))
                + " E: "
                + decimalFormat.format(noiseRouter.erosion().compute(singlePointContext))
                + " D: "
                + decimalFormat.format(noiseRouter.depth().compute(singlePointContext))
                + " W: "
                + decimalFormat.format(d)
                + " PV: "
                + decimalFormat.format(NoiseRouterData.peaksAndValleys((float)d))
                + " AS: "
                + decimalFormat.format(noiseRouter.initialDensityWithoutJaggedness().compute(singlePointContext))
                + " N: "
                + decimalFormat.format(noiseRouter.finalDensity().compute(singlePointContext))
        );
    }

    private OptionalInt iterateNoiseColumn(
        LevelHeightAccessor level, RandomState random, int x, int z, @Nullable MutableObject<NoiseColumn> column, @Nullable Predicate<BlockState> stoppingState
    ) {
        NoiseSettings noiseSettings = this.settings.value().noiseSettings().clampToHeightAccessor(level);
        int i = noiseSettings.getCellHeight();
        int j = noiseSettings.minY();
        int k = Mth.intFloorDiv(j, i);
        int l = Mth.intFloorDiv(noiseSettings.height(), i);
        if (l <= 0) {
            return OptionalInt.empty();
        }

        BlockState[] blockStates;
        if (column == null) {
            blockStates = null;
        } else {
            blockStates = new BlockState[noiseSettings.height()];
            column.setValue(new NoiseColumn(j, blockStates));
        }

        int m = noiseSettings.getCellWidth();
        int n = Math.floorDiv(x, m);
        int o = Math.floorDiv(z, m);
        int p = Math.floorMod(x, m);
        int q = Math.floorMod(z, m);
        int r = n * m;
        int s = o * m;
        double d = (double)p / m;
        double e = (double)q / m;
        NoiseChunk noiseChunk = new NoiseChunk(
            1, random, r, s, noiseSettings, DensityFunctions.BeardifierMarker.INSTANCE, this.settings.value(), this.globalFluidPicker, Blender.empty()
        );
        noiseChunk.initializeForFirstCellX();
        noiseChunk.advanceCellX(0);

        for (int t = l - 1; t >= 0; t--) {
            noiseChunk.selectCellYZ(t, 0);

            for (int u = i - 1; u >= 0; u--) {
                int v = (k + t) * i + u;
                double f = (double)u / i;
                noiseChunk.updateForY(v, f);
                noiseChunk.updateForX(x, d);
                noiseChunk.updateForZ(z, e);
                BlockState blockState = noiseChunk.getInterpolatedState();
                BlockState blockState2 = blockState == null ? this.defaultBlock : blockState;
                if (blockStates != null) {
                    int w = t * i + u;
                    blockStates[w] = blockState2;
                }

                if (stoppingState != null && stoppingState.test(blockState2)) {
                    noiseChunk.stopInterpolation();
                    return OptionalInt.of(v + 1);
                }
            }
        }

        noiseChunk.stopInterpolation();
        return OptionalInt.empty();
    }

    @Override
    public void buildSurface(WorldGenRegion level, StructureManager structureManager, RandomState random, ChunkAccess chunk) {
        if (!SharedConstants.debugVoidTerrain(chunk.getPos())) {
            WorldGenerationContext worldGenerationContext = new WorldGenerationContext(this, level);
            this.buildSurface(
                chunk,
                worldGenerationContext,
                random,
                structureManager,
                level.getBiomeManager(),
                level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY),
                Blender.of(level)
            );
        }
    }

    @VisibleForTesting
    public void buildSurface(
        ChunkAccess chunk,
        WorldGenerationContext context,
        RandomState random,
        StructureManager structureManager,
        BiomeManager biomeManager,
        Registry<Biome> biomes,
        Blender blender
    ) {
        NoiseChunk noiseChunk = chunk.getOrCreateNoiseChunk(chunkAccess -> this.createNoiseChunk(chunkAccess, structureManager, blender, random));
        NoiseGeneratorSettings noiseGeneratorSettings = this.settings.value();
        random.surfaceSystem()
            .buildSurface(
                random, biomeManager, biomes, noiseGeneratorSettings.useLegacyRandomSource(), context, chunk, noiseChunk, noiseGeneratorSettings.surfaceRule()
            );
    }

    @Override
    public void applyCarvers(
        WorldGenRegion level,
        long seed,
        RandomState random,
        BiomeManager biomeManager,
        StructureManager structureManager,
        ChunkAccess chunk,
        GenerationStep.Carving step
    ) {
        BiomeManager biomeManager2 = biomeManager.withDifferentSource((ix, jx, kx) -> this.biomeSource.getNoiseBiome(ix, jx, kx, random.sampler()));
        WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
        int i = 8;
        ChunkPos chunkPos = chunk.getPos();
        NoiseChunk noiseChunk = chunk.getOrCreateNoiseChunk(chunkAccessx -> this.createNoiseChunk(chunkAccessx, structureManager, Blender.of(level), random));
        Aquifer aquifer = noiseChunk.aquifer();
        CarvingContext carvingContext = new CarvingContext(
            this, level.registryAccess(), chunk.getHeightAccessorForGeneration(), noiseChunk, random, this.settings.value().surfaceRule()
        );
        CarvingMask carvingMask = ((ProtoChunk)chunk).getOrCreateCarvingMask(step);

        for (int j = -8; j <= 8; j++) {
            for (int k = -8; k <= 8; k++) {
                ChunkPos chunkPos2 = new ChunkPos(chunkPos.x + j, chunkPos.z + k);
                ChunkAccess chunkAccess = level.getChunk(chunkPos2.x, chunkPos2.z);
                BiomeGenerationSettings biomeGenerationSettings = chunkAccess.carverBiome(
                    () -> this.getBiomeGenerationSettings(
                        this.biomeSource
                            .getNoiseBiome(QuartPos.fromBlock(chunkPos2.getMinBlockX()), 0, QuartPos.fromBlock(chunkPos2.getMinBlockZ()), random.sampler())
                    )
                );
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
    public CompletableFuture<ChunkAccess> fillFromNoise(
        Executor executor, Blender blender, RandomState random, StructureManager structureManager, ChunkAccess chunk
    ) {
        NoiseSettings noiseSettings = this.settings.value().noiseSettings().clampToHeightAccessor(chunk.getHeightAccessorForGeneration());
        int i = noiseSettings.minY();
        int j = Mth.intFloorDiv(i, noiseSettings.getCellHeight());
        int k = Mth.intFloorDiv(noiseSettings.height(), noiseSettings.getCellHeight());
        if (k <= 0) {
            return CompletableFuture.completedFuture(chunk);
        }

        int l = chunk.getSectionIndex(k * noiseSettings.getCellHeight() - 1 + i);
        int m = chunk.getSectionIndex(i);
        Set<LevelChunkSection> set = Sets.newHashSet();

        for (int n = l; n >= m; n--) {
            LevelChunkSection levelChunkSection = chunk.getSection(n);
            levelChunkSection.acquire();
            set.add(levelChunkSection);
        }

        return CompletableFuture.supplyAsync(
                Util.wrapThreadWithTaskName("wgen_fill_noise", () -> this.doFill(blender, structureManager, random, chunk, j, k)), Util.backgroundExecutor()
            )
            .whenCompleteAsync((chunkAccess, throwable) -> {
                for (LevelChunkSection levelChunkSectionx : set) {
                    levelChunkSectionx.release();
                }
            }, executor);
    }

    private ChunkAccess doFill(Blender blender, StructureManager structureManager, RandomState random, ChunkAccess chunk, int minCellY, int cellCountY) {
        NoiseChunk noiseChunk = chunk.getOrCreateNoiseChunk(chunkAccess -> this.createNoiseChunk(chunkAccess, structureManager, blender, random));
        Heightmap heightmap = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap heightmap2 = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        ChunkPos chunkPos = chunk.getPos();
        int i = chunkPos.getMinBlockX();
        int j = chunkPos.getMinBlockZ();
        Aquifer aquifer = noiseChunk.aquifer();
        noiseChunk.initializeForFirstCellX();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int k = noiseChunk.cellWidth();
        int l = noiseChunk.cellHeight();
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
            WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
            worldgenRandom.setDecorationSeed(level.getSeed(), chunkPos.getMinBlockX(), chunkPos.getMinBlockZ());
            NaturalSpawner.spawnMobsForChunkGeneration(level, holder, chunkPos, worldgenRandom);
        }
    }
}

