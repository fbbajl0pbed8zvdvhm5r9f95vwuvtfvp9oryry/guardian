package net.minecraft.world.level.chunk;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.data.worldgen.StructureFeatures;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.StructureSettings;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.StrongholdConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.StructureFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;

public abstract class ChunkGenerator implements BiomeManager.NoiseBiomeSource {
    public static final Codec<ChunkGenerator> CODEC = Registry.CHUNK_GENERATOR.byNameCodec().dispatchStable(ChunkGenerator::codec, Function.identity());
    protected final BiomeSource biomeSource;
    protected final BiomeSource runtimeBiomeSource;
    private final StructureSettings settings;
    private final long strongholdSeed;
    private final List<ChunkPos> strongholdPositions = Lists.newArrayList();

    public ChunkGenerator(BiomeSource biomeSource, StructureSettings settings) {
        this(biomeSource, biomeSource, settings, 0L);
    }

    public ChunkGenerator(BiomeSource biomeSource, BiomeSource runtimeBiomeSource, StructureSettings settings, long strongholdSeed) {
        this.biomeSource = biomeSource;
        this.runtimeBiomeSource = runtimeBiomeSource;
        this.settings = settings;
        this.strongholdSeed = strongholdSeed;
    }

    private void generateStrongholds() {
        if (this.strongholdPositions.isEmpty()) {
            StrongholdConfiguration strongholdConfiguration = this.settings.stronghold();
            if (strongholdConfiguration != null && strongholdConfiguration.count() != 0) {
                List<Biome> list = Lists.newArrayList();

                for (Biome biome : this.biomeSource.possibleBiomes()) {
                    if (validStrongholdBiome(biome)) {
                        list.add(biome);
                    }
                }

                int i = strongholdConfiguration.distance();
                int j = strongholdConfiguration.count();
                int k = strongholdConfiguration.spread();
                Random random = new Random();
                random.setSeed(this.strongholdSeed);
                double d = random.nextDouble() * Math.PI * 2.0;
                int l = 0;
                int m = 0;

                for (int n = 0; n < j; n++) {
                    double e = 4 * i + i * m * 6 + (random.nextDouble() - 0.5) * (i * 2.5);
                    int o = (int)Math.round(Math.cos(d) * e);
                    int p = (int)Math.round(Math.sin(d) * e);
                    BlockPos blockPos = this.biomeSource
                        .findBiomeHorizontal(
                            SectionPos.sectionToBlockCoord(o, 8), 0, SectionPos.sectionToBlockCoord(p, 8), 112, list::contains, random, this.climateSampler()
                        );
                    if (blockPos != null) {
                        o = SectionPos.blockToSectionCoord(blockPos.getX());
                        p = SectionPos.blockToSectionCoord(blockPos.getZ());
                    }

                    this.strongholdPositions.add(new ChunkPos(o, p));
                    d += (Math.PI * 2) / k;
                    if (++l == k) {
                        m++;
                        l = 0;
                        k += 2 * k / (m + 1);
                        k = Math.min(k, j - n);
                        d += random.nextDouble() * Math.PI * 2.0;
                    }
                }
            }
        }
    }

    private static boolean validStrongholdBiome(Biome biome) {
        Biome.BiomeCategory biomeCategory = biome.getBiomeCategory();
        return biomeCategory != Biome.BiomeCategory.OCEAN
            && biomeCategory != Biome.BiomeCategory.RIVER
            && biomeCategory != Biome.BiomeCategory.BEACH
            && biomeCategory != Biome.BiomeCategory.SWAMP
            && biomeCategory != Biome.BiomeCategory.NETHER
            && biomeCategory != Biome.BiomeCategory.THEEND;
    }

    protected abstract Codec<? extends ChunkGenerator> codec();

    public Optional<ResourceKey<Codec<? extends ChunkGenerator>>> getTypeNameForDataFixer() {
        return Registry.CHUNK_GENERATOR.getResourceKey(this.codec());
    }

    public abstract ChunkGenerator withSeed(long seed);

    public CompletableFuture<ChunkAccess> createBiomes(
        Registry<Biome> registry, Executor executor, Blender blender, StructureFeatureManager structureFeatureManager, ChunkAccess chunkAccess
    ) {
        return CompletableFuture.supplyAsync(Util.wrapThreadWithTaskName("init_biomes", () -> {
            chunkAccess.fillBiomesFromNoise(this.runtimeBiomeSource::getNoiseBiome, this.climateSampler());
            return chunkAccess;
        }), Util.backgroundExecutor());
    }

    public abstract Climate.Sampler climateSampler();

    /**
     * Gets the biome at the given quart positions.
     * Note that the coordinates passed into this method are 1/4 the scale of block coordinates. The noise biome is then used by the {@link net.minecraft.world.level.biome.BiomeZoomer} to produce a biome for each unique position, whilst only saving the biomes once per each 4x4x4 cube.
     */
    @Override
    public Biome getNoiseBiome(int x, int y, int z) {
        return this.getBiomeSource().getNoiseBiome(x, y, z, this.climateSampler());
    }

    public abstract void applyCarvers(
        WorldGenRegion level,
        long seed,
        BiomeManager biomeManager,
        StructureFeatureManager structureFeatureManager,
        ChunkAccess chunk,
        GenerationStep.Carving step
    );

    @Nullable
    public BlockPos findNearestMapFeature(ServerLevel level, StructureFeature<?> structure, BlockPos pos, int searchRadius, boolean skipKnownStructures) {
        if (structure == StructureFeature.STRONGHOLD) {
            this.generateStrongholds();
            BlockPos blockPos = null;
            double d = Double.MAX_VALUE;
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

            for (ChunkPos chunkPos : this.strongholdPositions) {
                mutableBlockPos.set(SectionPos.sectionToBlockCoord(chunkPos.x, 8), 32, SectionPos.sectionToBlockCoord(chunkPos.z, 8));
                double e = mutableBlockPos.distSqr(pos);
                if (blockPos == null) {
                    blockPos = new BlockPos(mutableBlockPos);
                    d = e;
                } else if (e < d) {
                    blockPos = new BlockPos(mutableBlockPos);
                    d = e;
                }
            }

            return blockPos;
        } else {
            StructureFeatureConfiguration structureFeatureConfiguration = this.settings.getConfig(structure);
            ImmutableMultimap<ConfiguredStructureFeature<?, ?>, ResourceKey<Biome>> immutableMultimap = this.settings.structures(structure);
            if (structureFeatureConfiguration != null && !immutableMultimap.isEmpty()) {
                Registry<Biome> registry = level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY);
                Set<ResourceKey<Biome>> set = this.runtimeBiomeSource
                    .possibleBiomes()
                    .stream()
                    .flatMap(biome -> registry.getResourceKey(biome).stream())
                    .collect(Collectors.toSet());
                return immutableMultimap.values().stream().noneMatch(set::contains)
                    ? null
                    : structure.getNearestGeneratedFeature(
                        level, level.structureFeatureManager(), pos, searchRadius, skipKnownStructures, level.getSeed(), structureFeatureConfiguration
                    );
            } else {
                return null;
            }
        }
    }

    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureFeatureManager structureFeatureManager) {
        ChunkPos chunkPos = chunk.getPos();
        if (!SharedConstants.debugVoidTerrain(chunkPos)) {
            SectionPos sectionPos = SectionPos.of(chunkPos, level.getMinSection());
            BlockPos blockPos = sectionPos.origin();
            Map<Integer, List<StructureFeature<?>>> map = Registry.STRUCTURE_FEATURE
                .stream()
                .collect(Collectors.groupingBy(structureFeature -> structureFeature.step().ordinal()));
            List<BiomeSource.StepFeatureData> list = this.biomeSource.featuresPerStep();
            WorldgenRandom worldgenRandom = new WorldgenRandom(new XoroshiroRandomSource(RandomSupport.seedUniquifier()));
            long l = worldgenRandom.setDecorationSeed(level.getSeed(), blockPos.getX(), blockPos.getZ());
            Set<Biome> set = new ObjectArraySet<>();
            if (this instanceof FlatLevelSource) {
                set.addAll(this.biomeSource.possibleBiomes());
            } else {
                ChunkPos.rangeClosed(sectionPos.chunk(), 1).forEach(chunkPosx -> {
                    ChunkAccess chunkAccess = level.getChunk(chunkPosx.x, chunkPosx.z);

                    for (LevelChunkSection levelChunkSection : chunkAccess.getSections()) {
                        levelChunkSection.getBiomes().getAll(set::add);
                    }
                });
                set.retainAll(this.biomeSource.possibleBiomes());
            }

            int i = list.size();

            try {
                Registry<PlacedFeature> registry = level.registryAccess().registryOrThrow(Registry.PLACED_FEATURE_REGISTRY);
                Registry<StructureFeature<?>> registry2 = level.registryAccess().registryOrThrow(Registry.STRUCTURE_FEATURE_REGISTRY);
                int j = Math.max(GenerationStep.Decoration.values().length, i);

                for (int k = 0; k < j; k++) {
                    int m = 0;
                    if (structureFeatureManager.shouldGenerateFeatures()) {
                        for (StructureFeature<?> structureFeature : map.getOrDefault(k, Collections.emptyList())) {
                            worldgenRandom.setFeatureSeed(l, m, k);
                            Supplier<String> supplier = () -> registry2.getResourceKey(structureFeature)
                                .map(Object::toString)
                                .orElseGet(structureFeature::toString);

                            try {
                                level.setCurrentlyGenerating(supplier);
                                structureFeatureManager.startsForFeature(sectionPos, structureFeature)
                                    .forEach(
                                        structureStart -> structureStart.placeInChunk(
                                            level, structureFeatureManager, this, worldgenRandom, getWritableArea(chunk), chunkPos
                                        )
                                    );
                            } catch (Exception exception) {
                                CrashReport crashReport = CrashReport.forThrowable(exception, "Feature placement");
                                crashReport.addCategory("Feature").setDetail("Description", supplier::get);
                                throw new ReportedException(crashReport);
                            }

                            m++;
                        }
                    }

                    if (k < i) {
                        IntSet intSet = new IntArraySet();

                        for (Biome biome : set) {
                            List<List<Supplier<PlacedFeature>>> list3 = biome.getGenerationSettings().features();
                            if (k < list3.size()) {
                                List<Supplier<PlacedFeature>> list4 = list3.get(k);
                                BiomeSource.StepFeatureData stepFeatureData = list.get(k);
                                list4.stream()
                                    .map(Supplier::get)
                                    .forEach(placedFeaturex -> intSet.add(stepFeatureData.indexMapping().applyAsInt(placedFeaturex)));
                            }
                        }

                        int n = intSet.size();
                        int[] is = intSet.toIntArray();
                        Arrays.sort(is);
                        BiomeSource.StepFeatureData stepFeatureData2 = list.get(k);

                        for (int o = 0; o < n; o++) {
                            int p = is[o];
                            PlacedFeature placedFeature = stepFeatureData2.features().get(p);
                            Supplier<String> supplier2 = () -> registry.getResourceKey(placedFeature).map(Object::toString).orElseGet(placedFeature::toString);
                            worldgenRandom.setFeatureSeed(l, p, k);

                            try {
                                level.setCurrentlyGenerating(supplier2);
                                placedFeature.placeWithBiomeCheck(level, this, worldgenRandom, blockPos);
                            } catch (Exception exception2) {
                                CrashReport crashReport2 = CrashReport.forThrowable(exception2, "Feature placement");
                                crashReport2.addCategory("Feature").setDetail("Description", supplier2::get);
                                throw new ReportedException(crashReport2);
                            }
                        }
                    }
                }

                level.setCurrentlyGenerating(null);
            } catch (Exception exception3) {
                CrashReport crashReport3 = CrashReport.forThrowable(exception3, "Biome decoration");
                crashReport3.addCategory("Generation").setDetail("CenterX", chunkPos.x).setDetail("CenterZ", chunkPos.z).setDetail("Seed", l);
                throw new ReportedException(crashReport3);
            }
        }
    }

    private static BoundingBox getWritableArea(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.getMinBlockX();
        int j = chunkPos.getMinBlockZ();
        LevelHeightAccessor levelHeightAccessor = chunkAccess.getHeightAccessorForGeneration();
        int k = levelHeightAccessor.getMinBuildHeight() + 1;
        int l = levelHeightAccessor.getMaxBuildHeight() - 1;
        return new BoundingBox(i, k, j, i + 15, l, j + 15);
    }

    public abstract void buildSurface(WorldGenRegion level, StructureFeatureManager structureFeatureManager, ChunkAccess chunk);

    public abstract void spawnOriginalMobs(WorldGenRegion level);

    public StructureSettings getSettings() {
        return this.settings;
    }

    public int getSpawnHeight(LevelHeightAccessor level) {
        return 64;
    }

    public BiomeSource getBiomeSource() {
        return this.runtimeBiomeSource;
    }

    public abstract int getGenDepth();

    public WeightedRandomList<MobSpawnSettings.SpawnerData> getMobsAt(
        Biome biome, StructureFeatureManager structureFeatureManager, MobCategory category, BlockPos pos
    ) {
        return biome.getMobSettings().getMobs(category);
    }

    public void createStructures(
        RegistryAccess registryAccess, StructureFeatureManager structureFeatureManager, ChunkAccess chunk, StructureManager structureManager, long seed
    ) {
        ChunkPos chunkPos = chunk.getPos();
        SectionPos sectionPos = SectionPos.bottomOf(chunk);
        StructureFeatureConfiguration structureFeatureConfiguration = this.settings.getConfig(StructureFeature.STRONGHOLD);
        if (structureFeatureConfiguration != null) {
            StructureStart<?> structureStart = structureFeatureManager.getStartForFeature(sectionPos, StructureFeature.STRONGHOLD, chunk);
            if (structureStart == null || !structureStart.isValid()) {
                StructureStart<?> structureStart2 = StructureFeatures.STRONGHOLD
                    .generate(
                        registryAccess,
                        this,
                        this.biomeSource,
                        structureManager,
                        seed,
                        chunkPos,
                        fetchReferences(structureFeatureManager, chunk, sectionPos, StructureFeature.STRONGHOLD),
                        structureFeatureConfiguration,
                        chunk,
                        ChunkGenerator::validStrongholdBiome
                    );
                structureFeatureManager.setStartForFeature(sectionPos, StructureFeature.STRONGHOLD, structureStart2, chunk);
            }
        }

        Registry<Biome> registry = registryAccess.registryOrThrow(Registry.BIOME_REGISTRY);

        label48:
        for (StructureFeature<?> structureFeature : Registry.STRUCTURE_FEATURE) {
            if (structureFeature != StructureFeature.STRONGHOLD) {
                StructureFeatureConfiguration structureFeatureConfiguration2 = this.settings.getConfig(structureFeature);
                if (structureFeatureConfiguration2 != null) {
                    StructureStart<?> structureStart3 = structureFeatureManager.getStartForFeature(sectionPos, structureFeature, chunk);
                    if (structureStart3 == null || !structureStart3.isValid()) {
                        int i = fetchReferences(structureFeatureManager, chunk, sectionPos, structureFeature);

                        for (Entry<ConfiguredStructureFeature<?, ?>, Collection<ResourceKey<Biome>>> entry : this.settings
                            .structures(structureFeature)
                            .asMap()
                            .entrySet()) {
                            StructureStart<?> structureStart4 = entry.getKey()
                                .generate(
                                    registryAccess,
                                    this,
                                    this.biomeSource,
                                    structureManager,
                                    seed,
                                    chunkPos,
                                    i,
                                    structureFeatureConfiguration2,
                                    chunk,
                                    biome -> this.validBiome(registry, entry.getValue()::contains, biome)
                                );
                            if (structureStart4.isValid()) {
                                structureFeatureManager.setStartForFeature(sectionPos, structureFeature, structureStart4, chunk);
                                continue label48;
                            }
                        }

                        structureFeatureManager.setStartForFeature(sectionPos, structureFeature, StructureStart.INVALID_START, chunk);
                    }
                }
            }
        }
    }

    private static int fetchReferences(
        StructureFeatureManager structureFeatureManager, ChunkAccess chunkAccess, SectionPos sectionPos, StructureFeature<?> structureFeature
    ) {
        StructureStart<?> structureStart = structureFeatureManager.getStartForFeature(sectionPos, structureFeature, chunkAccess);
        return structureStart != null ? structureStart.getReferences() : 0;
    }

    protected boolean validBiome(Registry<Biome> registry, Predicate<ResourceKey<Biome>> predicate, Biome biome) {
        return registry.getResourceKey(biome).filter(predicate).isPresent();
    }

    public void createReferences(WorldGenLevel level, StructureFeatureManager structureFeatureManager, ChunkAccess chunk) {
        int i = 8;
        ChunkPos chunkPos = chunk.getPos();
        int j = chunkPos.x;
        int k = chunkPos.z;
        int l = chunkPos.getMinBlockX();
        int m = chunkPos.getMinBlockZ();
        SectionPos sectionPos = SectionPos.bottomOf(chunk);

        for (int n = j - 8; n <= j + 8; n++) {
            for (int o = k - 8; o <= k + 8; o++) {
                long p = ChunkPos.asLong(n, o);

                for (StructureStart<?> structureStart : level.getChunk(n, o).getAllStarts().values()) {
                    try {
                        if (structureStart.isValid() && structureStart.getBoundingBox().intersects(l, m, l + 15, m + 15)) {
                            structureFeatureManager.addReferenceForFeature(sectionPos, structureStart.getFeature(), p, chunk);
                            DebugPackets.sendStructurePacket(level, structureStart);
                        }
                    } catch (Exception exception) {
                        CrashReport crashReport = CrashReport.forThrowable(exception, "Generating structure reference");
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Structure");
                        crashReportCategory.setDetail("Id", () -> Registry.STRUCTURE_FEATURE.getKey(structureStart.getFeature()).toString());
                        crashReportCategory.setDetail("Name", () -> structureStart.getFeature().getFeatureName());
                        crashReportCategory.setDetail("Class", () -> structureStart.getFeature().getClass().getCanonicalName());
                        throw new ReportedException(crashReport);
                    }
                }
            }
        }
    }

    public abstract CompletableFuture<ChunkAccess> fillFromNoise(
        Executor executor, Blender blender, StructureFeatureManager structureFeatureManager, ChunkAccess chunk
    );

    public abstract int getSeaLevel();

    public abstract int getMinY();

    public abstract int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level);

    public abstract NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level);

    public int getFirstFreeHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level) {
        return this.getBaseHeight(x, z, type, level);
    }

    public int getFirstOccupiedHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level) {
        return this.getBaseHeight(x, z, type, level) - 1;
    }

    public boolean hasStronghold(ChunkPos pos) {
        this.generateStrongholds();
        return this.strongholdPositions.contains(pos);
    }

    static {
        Registry.register(Registry.CHUNK_GENERATOR, "noise", NoiseBasedChunkGenerator.CODEC);
        Registry.register(Registry.CHUNK_GENERATOR, "flat", FlatLevelSource.CODEC);
        Registry.register(Registry.CHUNK_GENERATOR, "debug", DebugLevelSource.CODEC);
    }
}

