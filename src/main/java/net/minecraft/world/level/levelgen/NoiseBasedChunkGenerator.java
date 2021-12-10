package net.minecraft.world.level.levelgen;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.ListIterator;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryLookupCodec;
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
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MobSpawnSettings;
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
import net.minecraft.world.level.levelgen.feature.NetherFortressFeature;
import net.minecraft.world.level.levelgen.feature.OceanMonumentFeature;
import net.minecraft.world.level.levelgen.feature.PillagerOutpostFeature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.SwamplandHutFeature;
import net.minecraft.world.level.levelgen.material.MaterialRuleList;
import net.minecraft.world.level.levelgen.material.WorldGenMaterialRule;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public final class NoiseBasedChunkGenerator extends ChunkGenerator {
    public static final Codec<NoiseBasedChunkGenerator> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                RegistryLookupCodec.create(Registry.NOISE_REGISTRY).forGetter(noiseBasedChunkGenerator -> noiseBasedChunkGenerator.noises),
                BiomeSource.CODEC.fieldOf("biome_source").forGetter(noiseBasedChunkGenerator -> noiseBasedChunkGenerator.biomeSource),
                Codec.LONG.fieldOf("seed").stable().forGetter(noiseBasedChunkGenerator -> noiseBasedChunkGenerator.seed),
                NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(noiseBasedChunkGenerator -> noiseBasedChunkGenerator.settings)
            )
            .apply(instance, instance.stable(NoiseBasedChunkGenerator::new))
    );
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState[] EMPTY_COLUMN = new BlockState[0];
    protected final BlockState defaultBlock;
    private final Registry<NormalNoise.NoiseParameters> noises;
    private final long seed;
    protected final Supplier<NoiseGeneratorSettings> settings;
    private final NoiseSampler sampler;
    private final SurfaceSystem surfaceSystem;
    private final WorldGenMaterialRule materialRule;
    private final Aquifer.FluidPicker globalFluidPicker;

    public NoiseBasedChunkGenerator(
        Registry<NormalNoise.NoiseParameters> registry, BiomeSource biomeSource, long seed, Supplier<NoiseGeneratorSettings> settings
    ) {
        this(registry, biomeSource, biomeSource, seed, settings);
    }

    private NoiseBasedChunkGenerator(
        Registry<NormalNoise.NoiseParameters> registry,
        BiomeSource biomeSource,
        BiomeSource runtimeBiomeSource,
        long seed,
        Supplier<NoiseGeneratorSettings> settings
    ) {
        super(biomeSource, runtimeBiomeSource, settings.get().structureSettings(), seed);
        this.noises = registry;
        this.seed = seed;
        this.settings = settings;
        NoiseGeneratorSettings noiseGeneratorSettings = this.settings.get();
        this.defaultBlock = noiseGeneratorSettings.getDefaultBlock();
        NoiseSettings noiseSettings = noiseGeneratorSettings.noiseSettings();
        this.sampler = new NoiseSampler(noiseSettings, noiseGeneratorSettings.isNoiseCavesEnabled(), seed, registry, noiseGeneratorSettings.getRandomSource());
        Builder<WorldGenMaterialRule> builder = ImmutableList.builder();
        builder.add(NoiseChunk::updateNoiseAndGenerateBaseState);
        builder.add(NoiseChunk::oreVeinify);
        this.materialRule = new MaterialRuleList(builder.build());
        Aquifer.FluidStatus fluidStatus = new Aquifer.FluidStatus(-54, Blocks.LAVA.defaultBlockState());
        int i = noiseGeneratorSettings.seaLevel();
        Aquifer.FluidStatus fluidStatus2 = new Aquifer.FluidStatus(i, noiseGeneratorSettings.getDefaultFluid());
        Aquifer.FluidStatus fluidStatus3 = new Aquifer.FluidStatus(noiseSettings.minY() - 1, Blocks.AIR.defaultBlockState());
        this.globalFluidPicker = (j, k, l) -> k < Math.min(-54, i) ? fluidStatus : fluidStatus2;
        this.surfaceSystem = new SurfaceSystem(registry, this.defaultBlock, i, seed, noiseGeneratorSettings.getRandomSource());
    }

    @Override
    public CompletableFuture<ChunkAccess> createBiomes(
        Registry<Biome> registry, Executor executor, Blender blender, StructureFeatureManager structureFeatureManager, ChunkAccess chunkAccess
    ) {
        return CompletableFuture.supplyAsync(Util.wrapThreadWithTaskName("init_biomes", () -> {
            this.doCreateBiomes(registry, blender, structureFeatureManager, chunkAccess);
            return chunkAccess;
        }), Util.backgroundExecutor());
    }

    private void doCreateBiomes(Registry<Biome> registry, Blender blender, StructureFeatureManager structureFeatureManager, ChunkAccess chunkAccess) {
        NoiseChunk noiseChunk = chunkAccess.getOrCreateNoiseChunk(
            this.sampler, () -> new Beardifier(structureFeatureManager, chunkAccess), this.settings.get(), this.globalFluidPicker, blender
        );
        BiomeResolver biomeResolver = BelowZeroRetrogen.getBiomeResolver(blender.getBiomeResolver(this.runtimeBiomeSource), registry, chunkAccess);
        chunkAccess.fillBiomesFromNoise(biomeResolver, (i, j, k) -> this.sampler.target(i, j, k, noiseChunk.noiseData(i, k)));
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
        return new NoiseBasedChunkGenerator(this.noises, this.biomeSource.withSeed(seed), seed, this.settings);
    }

    public boolean stable(long seed, ResourceKey<NoiseGeneratorSettings> settingsKey) {
        return this.seed == seed && this.settings.get().stable(settingsKey);
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level) {
        NoiseSettings noiseSettings = this.settings.get().noiseSettings();
        int i = Math.max(noiseSettings.minY(), level.getMinBuildHeight());
        int j = Math.min(noiseSettings.minY() + noiseSettings.height(), level.getMaxBuildHeight());
        int k = Mth.intFloorDiv(i, noiseSettings.getCellHeight());
        int l = Mth.intFloorDiv(j - i, noiseSettings.getCellHeight());
        return l <= 0 ? level.getMinBuildHeight() : this.iterateNoiseColumn(x, z, null, type.isOpaque(), k, l).orElse(level.getMinBuildHeight());
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level) {
        NoiseSettings noiseSettings = this.settings.get().noiseSettings();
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

    private OptionalInt iterateNoiseColumn(
        int x, int z, @Nullable BlockState[] column, @Nullable Predicate<BlockState> stoppingState, int minCellY, int cellCountY
    ) {
        NoiseSettings noiseSettings = this.settings.get().noiseSettings();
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
        NoiseChunk noiseChunk = NoiseChunk.forColumn(o, p, minCellY, cellCountY, this.sampler, this.settings.get(), this.globalFluidPicker);
        noiseChunk.initializeForFirstCellX();
        noiseChunk.advanceCellX(0);

        for (int q = cellCountY - 1; q >= 0; q--) {
            noiseChunk.selectCellYZ(q, 0);

            for (int r = j - 1; r >= 0; r--) {
                int s = (minCellY + q) * j + r;
                double f = (double)r / j;
                noiseChunk.updateForY(f);
                noiseChunk.updateForX(d);
                noiseChunk.updateForZ(e);
                BlockState blockState = this.materialRule.apply(noiseChunk, x, s, z);
                BlockState blockState2 = blockState == null ? this.defaultBlock : blockState;
                if (column != null) {
                    int t = q * j + r;
                    column[t] = blockState2;
                }

                if (stoppingState != null && stoppingState.test(blockState2)) {
                    return OptionalInt.of(s + 1);
                }
            }
        }

        return OptionalInt.empty();
    }

    @Override
    public void buildSurface(WorldGenRegion level, StructureFeatureManager structureFeatureManager, ChunkAccess chunk) {
        if (!SharedConstants.debugVoidTerrain(chunk.getPos())) {
            WorldGenerationContext worldGenerationContext = new WorldGenerationContext(this, level);
            NoiseGeneratorSettings noiseGeneratorSettings = this.settings.get();
            NoiseChunk noiseChunk = chunk.getOrCreateNoiseChunk(
                this.sampler, () -> new Beardifier(structureFeatureManager, chunk), noiseGeneratorSettings, this.globalFluidPicker, Blender.of(level)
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
        BiomeManager biomeManager2 = biomeManager.withDifferentSource((ix, jx, kx) -> this.biomeSource.getNoiseBiome(ix, jx, kx, this.climateSampler()));
        WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(RandomSupport.seedUniquifier()));
        int i = 8;
        ChunkPos chunkPos = chunk.getPos();
        NoiseChunk noiseChunk = chunk.getOrCreateNoiseChunk(
            this.sampler, () -> new Beardifier(structureFeatureManager, chunk), this.settings.get(), this.globalFluidPicker, Blender.of(level)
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
                    .getGenerationSettings();
                List<Supplier<ConfiguredWorldCarver<?>>> list = biomeGenerationSettings.getCarvers(step);
                ListIterator<Supplier<ConfiguredWorldCarver<?>>> listIterator = list.listIterator();

                while (listIterator.hasNext()) {
                    int l = listIterator.nextIndex();
                    ConfiguredWorldCarver<?> configuredWorldCarver = listIterator.next().get();
                    worldgenRandom.setLargeFeatureSeed(seed + l, chunkPos2.x, chunkPos2.z);
                    if (configuredWorldCarver.isStartChunk(worldgenRandom)) {
                        configuredWorldCarver.carve(carvingContext, chunk, biomeManager2::getBiome, worldgenRandom, aquifer, chunkPos2, carvingMask);
                    }
                }
            }
        }
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, StructureFeatureManager structureFeatureManager, ChunkAccess chunk) {
        NoiseSettings noiseSettings = this.settings.get().noiseSettings();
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
        NoiseGeneratorSettings noiseGeneratorSettings = this.settings.get();
        NoiseChunk noiseChunk = chunk.getOrCreateNoiseChunk(
            this.sampler, () -> new Beardifier(structureFeatherManager, chunk), noiseGeneratorSettings, this.globalFluidPicker, blender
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
                        noiseChunk.updateForY(d);

                        for (int v = 0; v < k; v++) {
                            int w = i + o * k + v;
                            int x = w & 15;
                            double e = (double)v / k;
                            noiseChunk.updateForX(e);

                            for (int y = 0; y < k; y++) {
                                int z = j + p * k + y;
                                int ab = z & 15;
                                double f = (double)y / k;
                                noiseChunk.updateForZ(f);
                                BlockState blockState = this.materialRule.apply(noiseChunk, w, s, z);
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

        return chunk;
    }

    private BlockState debugPreliminarySurfaceLevel(NoiseChunk noiseChunk, int i, int j, int k, BlockState blockState) {
        return blockState;
    }

    @Override
    public int getGenDepth() {
        return this.settings.get().noiseSettings().height();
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
    public WeightedRandomList<MobSpawnSettings.SpawnerData> getMobsAt(
        Biome biome, StructureFeatureManager structureFeatureManager, MobCategory category, BlockPos pos
    ) {
        if (!structureFeatureManager.hasAnyStructureAt(pos)) {
            return super.getMobsAt(biome, structureFeatureManager, category, pos);
        }

        if (structureFeatureManager.getStructureWithPieceAt(pos, StructureFeature.SWAMP_HUT).isValid()) {
            if (category == MobCategory.MONSTER) {
                return SwamplandHutFeature.SWAMPHUT_ENEMIES;
            }

            if (category == MobCategory.CREATURE) {
                return SwamplandHutFeature.SWAMPHUT_ANIMALS;
            }
        }

        if (category == MobCategory.MONSTER) {
            if (structureFeatureManager.getStructureAt(pos, StructureFeature.PILLAGER_OUTPOST).isValid()) {
                return PillagerOutpostFeature.OUTPOST_ENEMIES;
            }

            if (structureFeatureManager.getStructureAt(pos, StructureFeature.OCEAN_MONUMENT).isValid()) {
                return OceanMonumentFeature.MONUMENT_ENEMIES;
            }

            if (structureFeatureManager.getStructureWithPieceAt(pos, StructureFeature.NETHER_BRIDGE).isValid()) {
                return NetherFortressFeature.FORTRESS_ENEMIES;
            }
        }

        return (category == MobCategory.UNDERGROUND_WATER_CREATURE || category == MobCategory.AXOLOTLS)
                && structureFeatureManager.getStructureAt(pos, StructureFeature.OCEAN_MONUMENT).isValid()
            ? MobSpawnSettings.EMPTY_MOB_LIST
            : super.getMobsAt(biome, structureFeatureManager, category, pos);
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion level) {
        if (!this.settings.get().disableMobGeneration()) {
            ChunkPos chunkPos = level.getCenter();
            Biome biome = level.getBiome(chunkPos.getWorldPosition().atY(level.getMaxBuildHeight() - 1));
            WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(RandomSupport.seedUniquifier()));
            worldgenRandom.setDecorationSeed(level.getSeed(), chunkPos.getMinBlockX(), chunkPos.getMinBlockZ());
            NaturalSpawner.spawnMobsForChunkGeneration(level, biome, chunkPos, worldgenRandom);
        }
    }

    @Deprecated
    public Optional<BlockState> topMaterial(
        CarvingContext carvingContext, Function<BlockPos, Biome> function, ChunkAccess chunkAccess, NoiseChunk noiseChunk, BlockPos blockPos, boolean bl
    ) {
        return this.surfaceSystem.topMaterial(this.settings.get().surfaceRule(), carvingContext, function, chunkAccess, noiseChunk, blockPos, bl);
    }
}

