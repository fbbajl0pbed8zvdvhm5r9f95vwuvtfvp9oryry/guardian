package net.minecraft.world.level.chunk;

import com.google.common.base.Stopwatch;
import com.mojang.datafixers.Products.P1;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import com.mojang.serialization.codecs.RecordCodecBuilder.Mu;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LevelReader;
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
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.slf4j.Logger;

public abstract class ChunkGenerator implements BiomeManager.NoiseBiomeSource {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<ChunkGenerator> CODEC = Registry.CHUNK_GENERATOR.byNameCodec().dispatchStable(ChunkGenerator::codec, Function.identity());
    protected final Registry<StructureSet> structureSets;
    protected final BiomeSource biomeSource;
    protected final BiomeSource runtimeBiomeSource;
    protected final Optional<HolderSet<StructureSet>> structureOverrides;
    private final Map<ConfiguredStructureFeature<?, ?>, List<StructurePlacement>> placementsForFeature = new Object2ObjectOpenHashMap<>();
    private final Map<ConcentricRingsStructurePlacement, CompletableFuture<List<ChunkPos>>> ringPositions = new Object2ObjectArrayMap<>();
    private boolean hasGeneratedPositions;
    @Deprecated
    private final long ringPlacementSeed;

    protected static final <T extends ChunkGenerator> P1<Mu<T>, Registry<StructureSet>> commonCodec(Instance<T> instance) {
        return instance.group(RegistryOps.retrieveRegistry(Registry.STRUCTURE_SET_REGISTRY).forGetter(generator -> generator.structureSets));
    }

    public ChunkGenerator(Registry<StructureSet> structureSets, Optional<HolderSet<StructureSet>> structureOverrides, BiomeSource biomeSource) {
        this(structureSets, structureOverrides, biomeSource, biomeSource, 0L);
    }

    public ChunkGenerator(
        Registry<StructureSet> structureSets,
        Optional<HolderSet<StructureSet>> structureOverrides,
        BiomeSource biomeSource,
        BiomeSource runtimeBiomeSource,
        long ringPlacementSeed
    ) {
        this.structureSets = structureSets;
        this.biomeSource = biomeSource;
        this.runtimeBiomeSource = runtimeBiomeSource;
        this.structureOverrides = structureOverrides;
        this.ringPlacementSeed = ringPlacementSeed;
    }

    public Stream<Holder<StructureSet>> possibleStructureSets() {
        return this.structureOverrides.isPresent() ? this.structureOverrides.get().stream() : this.structureSets.holders().map(Holder::hackyErase);
    }

    private void generatePositions() {
        Set<Holder<Biome>> set = this.runtimeBiomeSource.possibleBiomes();
        this.possibleStructureSets()
            .forEach(
                structureSet -> {
                    StructureSet structureSet2 = structureSet.value();

                    for (StructureSet.StructureSelectionEntry structureSelectionEntry : structureSet2.structures()) {
                        this.placementsForFeature
                            .computeIfAbsent(structureSelectionEntry.structure().value(), placements -> new ArrayList<>())
                            .add(structureSet2.placement());
                    }

                    if (structureSet2.placement() instanceof ConcentricRingsStructurePlacement concentricRingsStructurePlacement
                        && structureSet2.structures().stream().anyMatch(structure -> structure.generatesInMatchingBiome(set::contains))) {
                        this.ringPositions
                            .put(
                                concentricRingsStructurePlacement,
                                this.generateRingPositions((Holder<StructureSet>)structureSet, concentricRingsStructurePlacement)
                            );
                    }
                }
            );
    }

    private CompletableFuture<List<ChunkPos>> generateRingPositions(Holder<StructureSet> setHolder, ConcentricRingsStructurePlacement placement) {
        return placement.count() == 0
            ? CompletableFuture.completedFuture(List.of())
            : CompletableFuture.supplyAsync(
                Util.wrapThreadWithTaskName(
                    "placement calculation",
                    () -> {
                        Stopwatch stopwatch = Stopwatch.createStarted(Util.TICKER);
                        List<ChunkPos> list = new ArrayList<>();
                        Set<Holder<Biome>> set = setHolder.value()
                            .structures()
                            .stream()
                            .flatMap(structureSet -> structureSet.structure().value().biomes().stream())
                            .collect(Collectors.toSet());
                        int i = placement.distance();
                        int j = placement.count();
                        int k = placement.spread();
                        Random random = new Random();
                        random.setSeed(this.ringPlacementSeed);
                        double d = random.nextDouble() * Math.PI * 2.0;
                        int l = 0;
                        int m = 0;

                        for (int n = 0; n < j; n++) {
                            double e = 4 * i + i * m * 6 + (random.nextDouble() - 0.5) * (i * 2.5);
                            int o = (int)Math.round(Math.cos(d) * e);
                            int p = (int)Math.round(Math.sin(d) * e);
                            Pair<BlockPos, Holder<Biome>> pair = this.biomeSource
                                .findBiomeHorizontal(
                                    SectionPos.sectionToBlockCoord(o, 8),
                                    0,
                                    SectionPos.sectionToBlockCoord(p, 8),
                                    112,
                                    set::contains,
                                    random,
                                    this.climateSampler()
                                );
                            if (pair != null) {
                                BlockPos blockPos = pair.getFirst();
                                o = SectionPos.blockToSectionCoord(blockPos.getX());
                                p = SectionPos.blockToSectionCoord(blockPos.getZ());
                            }

                            list.add(new ChunkPos(o, p));
                            d += (Math.PI * 2) / k;
                            if (++l == k) {
                                m++;
                                l = 0;
                                k += 2 * k / (m + 1);
                                k = Math.min(k, j - n);
                                d += random.nextDouble() * Math.PI * 2.0;
                            }
                        }

                        double f = stopwatch.stop().elapsed(TimeUnit.MILLISECONDS) / 1000.0;
                        LOGGER.debug("Calculation for {} took {}s", setHolder, f);
                        return list;
                    }
                ),
                Util.backgroundExecutor()
            );
    }

    protected abstract Codec<? extends ChunkGenerator> codec();

    public Optional<ResourceKey<Codec<? extends ChunkGenerator>>> getTypeNameForDataFixer() {
        return Registry.CHUNK_GENERATOR.getResourceKey(this.codec());
    }

    public abstract ChunkGenerator withSeed(long seed);

    public CompletableFuture<ChunkAccess> createBiomes(
        Registry<Biome> biomeRegistry, Executor executor, Blender blender, StructureFeatureManager manager, ChunkAccess access
    ) {
        return CompletableFuture.supplyAsync(Util.wrapThreadWithTaskName("init_biomes", () -> {
            access.fillBiomesFromNoise(this.runtimeBiomeSource::getNoiseBiome, this.climateSampler());
            return access;
        }), Util.backgroundExecutor());
    }

    public abstract Climate.Sampler climateSampler();

    /**
     * Gets the biome at the given quart positions.
     * Note that the coordinates passed into this method are 1/4 the scale of block coordinates. The noise biome is then used by the {@link net.minecraft.world.level.biome.BiomeZoomer} to produce a biome for each unique position, whilst only saving the biomes once per each 4x4x4 cube.
     */
    @Override
    public Holder<Biome> getNoiseBiome(int x, int y, int z) {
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
    public Pair<BlockPos, Holder<ConfiguredStructureFeature<?, ?>>> findNearestMapFeature(
        ServerLevel level, HolderSet<ConfiguredStructureFeature<?, ?>> structureSet, BlockPos pos, int searchRadius, boolean skipKnownStructures
    ) {
        Set<Holder<Biome>> set = structureSet.stream()
            .flatMap(setx -> ((ConfiguredStructureFeature)setx.value()).biomes().stream())
            .collect(Collectors.toSet());
        if (set.isEmpty()) {
            return null;
        }

        Set<Holder<Biome>> set2 = this.runtimeBiomeSource.possibleBiomes();
        if (Collections.disjoint(set2, set)) {
            return null;
        }

        Pair<BlockPos, Holder<ConfiguredStructureFeature<?, ?>>> pair = null;
        double d = Double.MAX_VALUE;
        Map<StructurePlacement, Set<Holder<ConfiguredStructureFeature<?, ?>>>> map = new Object2ObjectArrayMap<>();

        for (Holder<ConfiguredStructureFeature<?, ?>> holder : structureSet) {
            if (!set2.stream().noneMatch(holder.value().biomes()::contains)) {
                for (StructurePlacement structurePlacement : this.getPlacementsForFeature(holder)) {
                    map.computeIfAbsent(structurePlacement, placement -> new ObjectArraySet<>()).add(holder);
                }
            }
        }

        List<Entry<StructurePlacement, Set<Holder<ConfiguredStructureFeature<?, ?>>>>> list = new ArrayList<>(map.size());

        for (Entry<StructurePlacement, Set<Holder<ConfiguredStructureFeature<?, ?>>>> entry : map.entrySet()) {
            StructurePlacement structurePlacement2 = entry.getKey();
            if (structurePlacement2 instanceof ConcentricRingsStructurePlacement concentricRingsStructurePlacement) {
                BlockPos blockPos = this.getNearestGeneratedStructure(pos, concentricRingsStructurePlacement);
                double e = pos.distSqr(blockPos);
                if (e < d) {
                    d = e;
                    pair = Pair.of(blockPos, entry.getValue().iterator().next());
                }
            } else if (structurePlacement2 instanceof RandomSpreadStructurePlacement) {
                list.add(entry);
            }
        }

        if (!list.isEmpty()) {
            int i = SectionPos.blockToSectionCoord(pos.getX());
            int j = SectionPos.blockToSectionCoord(pos.getZ());

            for (int k = 0; k <= searchRadius; k++) {
                boolean bl = false;

                for (Entry<StructurePlacement, Set<Holder<ConfiguredStructureFeature<?, ?>>>> entry2 : list) {
                    RandomSpreadStructurePlacement randomSpreadStructurePlacement = (RandomSpreadStructurePlacement)entry2.getKey();
                    Pair<BlockPos, Holder<ConfiguredStructureFeature<?, ?>>> pair2 = getNearestGeneratedStructure(
                        entry2.getValue(),
                        level,
                        level.structureFeatureManager(),
                        i,
                        j,
                        k,
                        skipKnownStructures,
                        level.getSeed(),
                        randomSpreadStructurePlacement
                    );
                    if (pair2 != null) {
                        bl = true;
                        double f = pos.distSqr(pair2.getFirst());
                        if (f < d) {
                            d = f;
                            pair = pair2;
                        }
                    }
                }

                if (bl) {
                    return pair;
                }
            }
        }

        return pair;
    }

    @Nullable
    private BlockPos getNearestGeneratedStructure(BlockPos pos, ConcentricRingsStructurePlacement placement) {
        List<ChunkPos> list = this.getRingPositionsFor(placement);
        if (list == null) {
            throw new IllegalStateException("Somehow tried to find structures for a placement that doesn't exist");
        }

        BlockPos blockPos = null;
        double d = Double.MAX_VALUE;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (ChunkPos chunkPos : list) {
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
    }

    @Nullable
    private static Pair<BlockPos, Holder<ConfiguredStructureFeature<?, ?>>> getNearestGeneratedStructure(
        Set<Holder<ConfiguredStructureFeature<?, ?>>> holderSet,
        LevelReader reader,
        StructureFeatureManager manager,
        int x,
        int y,
        int z,
        boolean skipKnownStructures,
        long seed,
        RandomSpreadStructurePlacement spreadPlacement
    ) {
        int i = spreadPlacement.spacing();

        for (int j = -z; j <= z; j++) {
            boolean bl = j == -z || j == z;

            for (int k = -z; k <= z; k++) {
                boolean bl2 = k == -z || k == z;
                if (bl || bl2) {
                    int l = x + i * j;
                    int m = y + i * k;
                    ChunkPos chunkPos = spreadPlacement.getPotentialFeatureChunk(seed, l, m);

                    for (Holder<ConfiguredStructureFeature<?, ?>> holder : holderSet) {
                        StructureCheckResult structureCheckResult = manager.checkStructurePresence(chunkPos, holder.value(), skipKnownStructures);
                        if (structureCheckResult != StructureCheckResult.START_NOT_PRESENT) {
                            if (!skipKnownStructures && structureCheckResult == StructureCheckResult.START_PRESENT) {
                                return Pair.of(StructureFeature.getLocatePos(spreadPlacement, chunkPos), holder);
                            }

                            ChunkAccess chunkAccess = reader.getChunk(chunkPos.x, chunkPos.z, ChunkStatus.STRUCTURE_STARTS);
                            StructureStart structureStart = manager.getStartForFeature(SectionPos.bottomOf(chunkAccess), holder.value(), chunkAccess);
                            if (structureStart != null && structureStart.isValid()) {
                                if (skipKnownStructures && structureStart.canBeReferenced()) {
                                    manager.addReference(structureStart);
                                    return Pair.of(StructureFeature.getLocatePos(spreadPlacement, structureStart.getChunkPos()), holder);
                                }

                                if (!skipKnownStructures) {
                                    return Pair.of(StructureFeature.getLocatePos(spreadPlacement, structureStart.getChunkPos()), holder);
                                }
                            }
                        }
                    }
                }
            }
        }

        return null;
    }

    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureFeatureManager structureFeatureManager) {
        ChunkPos chunkPos = chunk.getPos();
        if (!SharedConstants.debugVoidTerrain(chunkPos)) {
            SectionPos sectionPos = SectionPos.of(chunkPos, level.getMinSection());
            BlockPos blockPos = sectionPos.origin();
            Registry<ConfiguredStructureFeature<?, ?>> registry = level.registryAccess().registryOrThrow(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY);
            Map<Integer, List<ConfiguredStructureFeature<?, ?>>> map = registry.stream()
                .collect(Collectors.groupingBy(value -> value.feature.step().ordinal()));
            List<BiomeSource.StepFeatureData> list = this.biomeSource.featuresPerStep();
            WorldgenRandom worldgenRandom = new WorldgenRandom(new XoroshiroRandomSource(RandomSupport.seedUniquifier()));
            long l = worldgenRandom.setDecorationSeed(level.getSeed(), blockPos.getX(), blockPos.getZ());
            Set<Biome> set = new ObjectArraySet<>();
            if (this instanceof FlatLevelSource) {
                this.biomeSource.possibleBiomes().stream().map(Holder::value).forEach(set::add);
            } else {
                ChunkPos.rangeClosed(sectionPos.chunk(), 1).forEach(chunkPosx -> {
                    ChunkAccess chunkAccess = level.getChunk(chunkPosx.x, chunkPosx.z);

                    for (LevelChunkSection levelChunkSection : chunkAccess.getSections()) {
                        levelChunkSection.getBiomes().getAll(holder -> set.add(holder.value()));
                    }
                });
                set.retainAll(this.biomeSource.possibleBiomes().stream().map(Holder::value).collect(Collectors.toSet()));
            }

            int i = list.size();

            try {
                Registry<PlacedFeature> registry2 = level.registryAccess().registryOrThrow(Registry.PLACED_FEATURE_REGISTRY);
                int j = Math.max(GenerationStep.Decoration.values().length, i);

                for (int k = 0; k < j; k++) {
                    int m = 0;
                    if (structureFeatureManager.shouldGenerateFeatures()) {
                        for (ConfiguredStructureFeature<?, ?> configuredStructureFeature : map.getOrDefault(k, Collections.emptyList())) {
                            worldgenRandom.setFeatureSeed(l, m, k);
                            Supplier<String> supplier = () -> registry.getResourceKey(configuredStructureFeature)
                                .map(Object::toString)
                                .orElseGet(configuredStructureFeature::toString);

                            try {
                                level.setCurrentlyGenerating(supplier);
                                structureFeatureManager.startsForFeature(sectionPos, configuredStructureFeature)
                                    .forEach(
                                        feature -> feature.placeInChunk(level, structureFeatureManager, this, worldgenRandom, getWritableArea(chunk), chunkPos)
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
                            List<HolderSet<PlacedFeature>> list3 = biome.getGenerationSettings().features();
                            if (k < list3.size()) {
                                HolderSet<PlacedFeature> holderSet = list3.get(k);
                                BiomeSource.StepFeatureData stepFeatureData = list.get(k);
                                holderSet.stream()
                                    .map(Holder::value)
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
                            Supplier<String> supplier2 = () -> registry2.getResourceKey(placedFeature).map(Object::toString).orElseGet(placedFeature::toString);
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

    public boolean hasFeatureChunkInRange(ResourceKey<StructureSet> key, long seed, int x, int z, int offset) {
        StructureSet structureSet = this.structureSets.get(key);
        if (structureSet == null) {
            return false;
        }

        StructurePlacement structurePlacement = structureSet.placement();

        for (int i = x - offset; i <= x + offset; i++) {
            for (int j = z - offset; j <= z + offset; j++) {
                if (structurePlacement.isFeatureChunk(this, seed, i, j)) {
                    return true;
                }
            }
        }

        return false;
    }

    private static BoundingBox getWritableArea(ChunkAccess chunk) {
        ChunkPos chunkPos = chunk.getPos();
        int i = chunkPos.getMinBlockX();
        int j = chunkPos.getMinBlockZ();
        LevelHeightAccessor levelHeightAccessor = chunk.getHeightAccessorForGeneration();
        int k = levelHeightAccessor.getMinBuildHeight() + 1;
        int l = levelHeightAccessor.getMaxBuildHeight() - 1;
        return new BoundingBox(i, k, j, i + 15, l, j + 15);
    }

    public abstract void buildSurface(WorldGenRegion level, StructureFeatureManager structureFeatureManager, ChunkAccess chunk);

    public abstract void spawnOriginalMobs(WorldGenRegion level);

    public int getSpawnHeight(LevelHeightAccessor level) {
        return 64;
    }

    public BiomeSource getBiomeSource() {
        return this.runtimeBiomeSource;
    }

    public abstract int getGenDepth();

    public WeightedRandomList<MobSpawnSettings.SpawnerData> getMobsAt(
        Holder<Biome> biome, StructureFeatureManager structureFeatureManager, MobCategory category, BlockPos pos
    ) {
        Map<ConfiguredStructureFeature<?, ?>, LongSet> map = structureFeatureManager.getAllStructuresAt(pos);

        for (Entry<ConfiguredStructureFeature<?, ?>, LongSet> entry : map.entrySet()) {
            ConfiguredStructureFeature<?, ?> configuredStructureFeature = entry.getKey();
            StructureSpawnOverride structureSpawnOverride = configuredStructureFeature.spawnOverrides.get(category);
            if (structureSpawnOverride != null) {
                MutableBoolean mutableBoolean = new MutableBoolean(false);
                Predicate<StructureStart> predicate = structureSpawnOverride.boundingBox() == StructureSpawnOverride.BoundingBoxType.PIECE
                    ? start -> structureFeatureManager.structureHasPieceAt(pos, start)
                    : start -> start.getBoundingBox().isInside(pos);
                structureFeatureManager.fillStartsForFeature(configuredStructureFeature, entry.getValue(), start -> {
                    if (mutableBoolean.isFalse() && predicate.test(start)) {
                        mutableBoolean.setTrue();
                    }
                });
                if (mutableBoolean.isTrue()) {
                    return structureSpawnOverride.spawns();
                }
            }
        }

        return biome.value().getMobSettings().getMobs(category);
    }

    public static Stream<ConfiguredStructureFeature<?, ?>> allConfigurations(Registry<ConfiguredStructureFeature<?, ?>> registry, StructureFeature<?> feature) {
        return registry.stream().filter(featurex -> featurex.feature == feature);
    }

    public void createStructures(
        RegistryAccess registryAccess, StructureFeatureManager structureFeatureManager, ChunkAccess chunk, StructureManager structureManager, long seed
    ) {
        ChunkPos chunkPos = chunk.getPos();
        SectionPos sectionPos = SectionPos.bottomOf(chunk);
        this.possibleStructureSets()
            .forEach(
                set -> {
                    StructurePlacement structurePlacement = set.value().placement();
                    List<StructureSet.StructureSelectionEntry> list = set.value().structures();

                    for (StructureSet.StructureSelectionEntry structureSelectionEntry : list) {
                        StructureStart structureStart = structureFeatureManager.getStartForFeature(
                            sectionPos, structureSelectionEntry.structure().value(), chunk
                        );
                        if (structureStart != null && structureStart.isValid()) {
                            return;
                        }
                    }

                    if (structurePlacement.isFeatureChunk(this, seed, chunkPos.x, chunkPos.z)) {
                        if (list.size() == 1) {
                            this.tryGenerateStructure(list.get(0), structureFeatureManager, registryAccess, structureManager, seed, chunk, chunkPos, sectionPos);
                        } else {
                            ArrayList<StructureSet.StructureSelectionEntry> arrayList = new ArrayList<>(list.size());
                            arrayList.addAll(list);
                            WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(0L));
                            worldgenRandom.setLargeFeatureSeed(seed, chunkPos.x, chunkPos.z);
                            int i = 0;

                            for (StructureSet.StructureSelectionEntry structureSelectionEntry2 : arrayList) {
                                i += structureSelectionEntry2.weight();
                            }

                            while (!arrayList.isEmpty()) {
                                int j = worldgenRandom.nextInt(i);
                                int k = 0;

                                for (StructureSet.StructureSelectionEntry structureSelectionEntry3 : arrayList) {
                                    j -= structureSelectionEntry3.weight();
                                    if (j < 0) {
                                        break;
                                    }

                                    k++;
                                }

                                StructureSet.StructureSelectionEntry structureSelectionEntry4 = arrayList.get(k);
                                if (this.tryGenerateStructure(
                                    structureSelectionEntry4, structureFeatureManager, registryAccess, structureManager, seed, chunk, chunkPos, sectionPos
                                )) {
                                    return;
                                }

                                arrayList.remove(k);
                                i -= structureSelectionEntry4.weight();
                            }
                        }
                    }
                }
            );
    }

    private boolean tryGenerateStructure(
        StructureSet.StructureSelectionEntry structureSelectionEntry,
        StructureFeatureManager featureManager,
        RegistryAccess registry,
        StructureManager structureManager,
        long seed,
        ChunkAccess chunk,
        ChunkPos chunkPos,
        SectionPos sectionPos
    ) {
        ConfiguredStructureFeature<?, ?> configuredStructureFeature = structureSelectionEntry.structure().value();
        int i = fetchReferences(featureManager, chunk, sectionPos, configuredStructureFeature);
        HolderSet<Biome> holderSet = configuredStructureFeature.biomes();
        Predicate<Holder<Biome>> predicate = holder -> holderSet.contains(this.adjustBiome(holder));
        StructureStart structureStart = configuredStructureFeature.generate(
            registry, this, this.biomeSource, structureManager, seed, chunkPos, i, chunk, predicate
        );
        if (structureStart.isValid()) {
            featureManager.setStartForFeature(sectionPos, configuredStructureFeature, structureStart, chunk);
            return true;
        } else {
            return false;
        }
    }

    private static int fetchReferences(StructureFeatureManager featureManager, ChunkAccess chunk, SectionPos pos, ConfiguredStructureFeature<?, ?> feature) {
        StructureStart structureStart = featureManager.getStartForFeature(pos, feature, chunk);
        return structureStart != null ? structureStart.getReferences() : 0;
    }

    protected Holder<Biome> adjustBiome(Holder<Biome> biome) {
        return biome;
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

                for (StructureStart structureStart : level.getChunk(n, o).getAllStarts().values()) {
                    try {
                        if (structureStart.isValid() && structureStart.getBoundingBox().intersects(l, m, l + 15, m + 15)) {
                            structureFeatureManager.addReferenceForFeature(sectionPos, structureStart.getFeature(), p, chunk);
                            DebugPackets.sendStructurePacket(level, structureStart);
                        }
                    } catch (Exception exception) {
                        CrashReport crashReport = CrashReport.forThrowable(exception, "Generating structure reference");
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Structure");
                        Optional<? extends Registry<ConfiguredStructureFeature<?, ?>>> optional = level.registryAccess()
                            .registry(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY);
                        crashReportCategory.setDetail(
                            "Id", () -> optional.<String>map(registry -> registry.getKey(structureStart.getFeature()).toString()).orElse("UNKNOWN")
                        );
                        crashReportCategory.setDetail("Name", () -> Registry.STRUCTURE_FEATURE.getKey(structureStart.getFeature().feature).toString());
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

    public void ensureStructuresGenerated() {
        if (!this.hasGeneratedPositions) {
            this.generatePositions();
            this.hasGeneratedPositions = true;
        }
    }

    @Nullable
    public List<ChunkPos> getRingPositionsFor(ConcentricRingsStructurePlacement placement) {
        this.ensureStructuresGenerated();
        CompletableFuture<List<ChunkPos>> completableFuture = this.ringPositions.get(placement);
        return completableFuture != null ? completableFuture.join() : null;
    }

    private List<StructurePlacement> getPlacementsForFeature(Holder<ConfiguredStructureFeature<?, ?>> featureHolder) {
        this.ensureStructuresGenerated();
        return this.placementsForFeature.getOrDefault(featureHolder.value(), List.of());
    }

    public abstract void addDebugScreenInfo(List<String> info, BlockPos pos);

    static {
        Registry.register(Registry.CHUNK_GENERATOR, "noise", NoiseBasedChunkGenerator.CODEC);
        Registry.register(Registry.CHUNK_GENERATOR, "flat", FlatLevelSource.CODEC);
        Registry.register(Registry.CHUNK_GENERATOR, "debug", DebugLevelSource.CODEC);
    }
}

