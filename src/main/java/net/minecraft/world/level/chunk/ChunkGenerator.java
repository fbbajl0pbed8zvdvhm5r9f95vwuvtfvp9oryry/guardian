package net.minecraft.world.level.chunk;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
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
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.StructureSettings;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;

public abstract class ChunkGenerator implements BiomeManager.NoiseBiomeSource {
    public static final Codec<ChunkGenerator> CODEC;
    protected final Registry<ConfiguredStructureFeature<?, ?>> configuredStructures;
    protected final BiomeSource biomeSource;
    protected final BiomeSource runtimeBiomeSource;
    private final StructureSettings settings;
    private final Map<ConcentricRingsStructurePlacement, ArrayList<ChunkPos>> ringPositions;
    private boolean hasGeneratedRings;
    private final long seed;

    public ChunkGenerator(Registry<ConfiguredStructureFeature<?, ?>> registry, BiomeSource biomeSource, StructureSettings structureSettings) {
        this(registry, biomeSource, biomeSource, structureSettings, 0L);
    }

    public ChunkGenerator(Registry<ConfiguredStructureFeature<?, ?>> registry, BiomeSource biomeSource, BiomeSource biomeSource2, StructureSettings structureSettings, long l) {
        this.configuredStructures = registry;
        this.biomeSource = biomeSource;
        this.runtimeBiomeSource = biomeSource2;
        this.settings = structureSettings;
        this.seed = l;
        this.ringPositions = new Object2ObjectArrayMap();
    }

    private void generateAllRings() {
        Iterator var1 = this.settings.structureConfig().entrySet().iterator();

        while(var1.hasNext()) {
            Map.Entry<StructureFeature<?>, StructurePlacement> entry = (Map.Entry)var1.next();
            Object var4 = entry.getValue();
            if (var4 instanceof ConcentricRingsStructurePlacement concentricRingsStructurePlacement) {
                this.generateRingPositions((StructureFeature)entry.getKey(), concentricRingsStructurePlacement);
            }
        }

    }

    private void generateRingPositions(StructureFeature<?> structureFeature, ConcentricRingsStructurePlacement concentricRingsStructurePlacement) {
        if (concentricRingsStructurePlacement.count() != 0) {
            List<Holder.Reference<ConfiguredStructureFeature<?, ?>>> list = this.getAllConfigurationsFor(structureFeature);
            Set<Holder<Biome>> set = (Set)list.stream().flatMap((reference) -> {
                return ((ConfiguredStructureFeature)reference.value()).biomes().stream();
            }).distinct().collect(Collectors.toSet());
            ArrayList<ChunkPos> arrayList = new ArrayList();
            this.ringPositions.put(concentricRingsStructurePlacement, arrayList);
            int i = concentricRingsStructurePlacement.distance();
            int j = concentricRingsStructurePlacement.count();
            int k = concentricRingsStructurePlacement.spread();
            Random random = new Random();
            random.setSeed(this.seed);
            double d = random.nextDouble() * Math.PI * 2.0;
            int l = 0;
            int m = 0;

            for(int n = 0; n < j; ++n) {
                double e = (double)(4 * i + i * m * 6) + (random.nextDouble() - 0.5) * (double)i * 2.5;
                int o = (int)Math.round(Math.cos(d) * e);
                int p = (int)Math.round(Math.sin(d) * e);
                BiomeSource var10000 = this.biomeSource;
                int var10001 = SectionPos.sectionToBlockCoord(o, 8);
                int var10003 = SectionPos.sectionToBlockCoord(p, 8);
                Objects.requireNonNull(set);
                BlockPos blockPos = var10000.findBiomeHorizontal(var10001, 0, var10003, 112, set::contains, random, this.climateSampler());
                if (blockPos != null) {
                    o = SectionPos.blockToSectionCoord(blockPos.getX());
                    p = SectionPos.blockToSectionCoord(blockPos.getZ());
                }

                arrayList.add(new ChunkPos(o, p));
                d += 6.283185307179586 / (double)k;
                ++l;
                if (l == k) {
                    ++m;
                    l = 0;
                    k += 2 * k / (m + 1);
                    k = Math.min(k, j - n);
                    d += random.nextDouble() * Math.PI * 2.0;
                }
            }

        }
    }

    /** @deprecated */
    @Deprecated(
        forRemoval = true
    )
    public List<Holder.Reference<ConfiguredStructureFeature<?, ?>>> getAllConfigurationsFor(StructureFeature<?> structureFeature) {
        return this.configuredStructures.holders().filter((reference) -> {
            return ((ConfiguredStructureFeature)reference.value()).feature == structureFeature;
        }).toList();
    }

    protected abstract Codec<? extends ChunkGenerator> codec();

    public Optional<ResourceKey<Codec<? extends ChunkGenerator>>> getTypeNameForDataFixer() {
        return Registry.CHUNK_GENERATOR.getResourceKey(this.codec());
    }

    public abstract ChunkGenerator withSeed(long var1);

    public CompletableFuture<ChunkAccess> createBiomes(Registry<Biome> registry, Executor executor, Blender blender, StructureFeatureManager structureFeatureManager, ChunkAccess chunkAccess) {
        return CompletableFuture.supplyAsync(Util.wrapThreadWithTaskName("init_biomes", () -> {
            BiomeSource var10001 = this.runtimeBiomeSource;
            Objects.requireNonNull(var10001);
            chunkAccess.fillBiomesFromNoise(var10001::getNoiseBiome, this.climateSampler());
            return chunkAccess;
        }), Util.backgroundExecutor());
    }

    public abstract Climate.Sampler climateSampler();

    public Holder<Biome> getNoiseBiome(int i, int j, int k) {
        return this.getBiomeSource().getNoiseBiome(i, j, k, this.climateSampler());
    }

    public abstract void applyCarvers(WorldGenRegion var1, long var2, BiomeManager var4, StructureFeatureManager var5, ChunkAccess var6, GenerationStep.Carving var7);

    @Nullable
    public BlockPos findNearestMapFeature(ServerLevel serverLevel, StructureFeature<?> structureFeature, BlockPos blockPos, int i, boolean bl) {
        StructurePlacement structurePlacement = this.settings.getConfig(structureFeature);
        Collection<Holder<Biome>> collection = this.getAllConfigurationsFor(structureFeature).stream().flatMap((reference) -> {
            return ((ConfiguredStructureFeature)reference.value()).biomes().stream();
        }).distinct().toList();
        if (structurePlacement != null && !collection.isEmpty()) {
            Set<Holder<Biome>> set = this.runtimeBiomeSource.possibleBiomes();
            Stream var10000 = collection.stream();
            Objects.requireNonNull(set);
            if (var10000.noneMatch(set::contains)) {
                return null;
            } else if (structurePlacement instanceof ConcentricRingsStructurePlacement) {
                ConcentricRingsStructurePlacement concentricRingsStructurePlacement = (ConcentricRingsStructurePlacement)structurePlacement;
                return this.getNearestGeneratedStructure(blockPos, concentricRingsStructurePlacement);
            } else if (structurePlacement instanceof RandomSpreadStructurePlacement) {
                RandomSpreadStructurePlacement randomSpreadStructurePlacement = (RandomSpreadStructurePlacement)structurePlacement;
                return getNearestGeneratedStructure(structureFeature, serverLevel, serverLevel.structureFeatureManager(), blockPos, i, bl, serverLevel.getSeed(), randomSpreadStructurePlacement);
            } else {
                throw new IllegalStateException("Invalid structure placement type");
            }
        } else {
            return null;
        }
    }

    @Nullable
    private BlockPos getNearestGeneratedStructure(BlockPos blockPos, ConcentricRingsStructurePlacement concentricRingsStructurePlacement) {
        List<ChunkPos> list = this.getRingPositionsFor(concentricRingsStructurePlacement);
        BlockPos blockPos2 = null;
        double d = Double.MAX_VALUE;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        Iterator var8 = list.iterator();

        while(var8.hasNext()) {
            ChunkPos chunkPos = (ChunkPos)var8.next();
            mutableBlockPos.set(SectionPos.sectionToBlockCoord(chunkPos.x, 8), 32, SectionPos.sectionToBlockCoord(chunkPos.z, 8));
            double e = mutableBlockPos.distSqr(blockPos);
            if (blockPos2 == null) {
                blockPos2 = new BlockPos(mutableBlockPos);
                d = e;
            } else if (e < d) {
                blockPos2 = new BlockPos(mutableBlockPos);
                d = e;
            }
        }

        return blockPos2;
    }

    @Nullable
    private static BlockPos getNearestGeneratedStructure(StructureFeature<?> structureFeature, LevelReader levelReader, StructureFeatureManager structureFeatureManager, BlockPos blockPos, int i, boolean bl, long l, RandomSpreadStructurePlacement randomSpreadStructurePlacement) {
        int j = randomSpreadStructurePlacement.spacing();
        int k = SectionPos.blockToSectionCoord(blockPos.getX());
        int m = SectionPos.blockToSectionCoord(blockPos.getZ());

        for(int n = 0; n <= i; ++n) {
            for(int o = -n; o <= n; ++o) {
                boolean bl2 = o == -n || o == n;

                for(int p = -n; p <= n; ++p) {
                    boolean bl3 = p == -n || p == n;
                    if (bl2 || bl3) {
                        int q = k + j * o;
                        int r = m + j * p;
                        ChunkPos chunkPos = randomSpreadStructurePlacement.getPotentialFeatureChunk(l, q, r);
                        StructureCheckResult structureCheckResult = structureFeatureManager.checkStructurePresence(chunkPos, structureFeature, bl);
                        if (structureCheckResult != StructureCheckResult.START_NOT_PRESENT) {
                            if (!bl && structureCheckResult == StructureCheckResult.START_PRESENT) {
                                return StructureFeature.getLocatePos(randomSpreadStructurePlacement, chunkPos);
                            }

                            ChunkAccess chunkAccess = levelReader.getChunk(chunkPos.x, chunkPos.z, ChunkStatus.STRUCTURE_STARTS);
                            StructureStart<?> structureStart = structureFeatureManager.getStartForFeature(SectionPos.bottomOf(chunkAccess), structureFeature, chunkAccess);
                            if (structureStart != null && structureStart.isValid()) {
                                if (bl && structureStart.canBeReferenced()) {
                                    structureFeatureManager.addReference(structureStart);
                                    return StructureFeature.getLocatePos(randomSpreadStructurePlacement, structureStart.getChunkPos());
                                }

                                if (!bl) {
                                    return StructureFeature.getLocatePos(randomSpreadStructurePlacement, structureStart.getChunkPos());
                                }
                            }

                            if (n == 0) {
                                break;
                            }
                        }
                    }
                }

                if (n == 0) {
                    break;
                }
            }
        }

        return null;
    }

    public void applyBiomeDecoration(WorldGenLevel worldGenLevel, ChunkAccess chunkAccess, StructureFeatureManager structureFeatureManager) {
        ChunkPos chunkPos = chunkAccess.getPos();
        if (!SharedConstants.debugVoidTerrain(chunkPos)) {
            SectionPos sectionPos = SectionPos.of(chunkPos, worldGenLevel.getMinSection());
            BlockPos blockPos = sectionPos.origin();
            Map<Integer, List<StructureFeature<?>>> map = (Map)Registry.STRUCTURE_FEATURE.stream().collect(Collectors.groupingBy((structureFeaturex) -> {
                return structureFeaturex.step().ordinal();
            }));
            List<BiomeSource.StepFeatureData> list = this.biomeSource.featuresPerStep();
            WorldgenRandom worldgenRandom = new WorldgenRandom(new XoroshiroRandomSource(RandomSupport.seedUniquifier()));
            long l = worldgenRandom.setDecorationSeed(worldGenLevel.getSeed(), blockPos.getX(), blockPos.getZ());
            Set<Biome> set = new ObjectArraySet();
            if (this instanceof FlatLevelSource) {
                Stream var10000 = this.biomeSource.possibleBiomes().stream().map(Holder::value);
                Objects.requireNonNull(set);
                var10000.forEach(set::add);
            } else {
                ChunkPos.rangeClosed(sectionPos.chunk(), 1).forEach((chunkPosx) -> {
                    ChunkAccess chunkAccess = worldGenLevel.getChunk(chunkPosx.x, chunkPosx.z);
                    LevelChunkSection[] var4 = chunkAccess.getSections();
                    int var5 = var4.length;

                    for(int var6 = 0; var6 < var5; ++var6) {
                        LevelChunkSection levelChunkSection = var4[var6];
                        levelChunkSection.getBiomes().getAll((holder) -> {
                            set.add((Biome)holder.value());
                        });
                    }

                });
                set.retainAll((Collection)this.biomeSource.possibleBiomes().stream().map(Holder::value).collect(Collectors.toSet()));
            }

            int i = list.size();

            try {
                Registry<PlacedFeature> registry = worldGenLevel.registryAccess().registryOrThrow(Registry.PLACED_FEATURE_REGISTRY);
                Registry<StructureFeature<?>> registry2 = worldGenLevel.registryAccess().registryOrThrow(Registry.STRUCTURE_FEATURE_REGISTRY);
                int j = Math.max(GenerationStep.Decoration.values().length, i);

                for(int k = 0; k < j; ++k) {
                    int m = 0;
                    Iterator var20;
                    CrashReportCategory var33;
                    if (structureFeatureManager.shouldGenerateFeatures()) {
                        List<StructureFeature<?>> list2 = (List)map.getOrDefault(k, Collections.emptyList());

                        for(var20 = list2.iterator(); var20.hasNext(); ++m) {
                            StructureFeature<?> structureFeature = (StructureFeature)var20.next();
                            worldgenRandom.setFeatureSeed(l, m, k);
                            Supplier<String> supplier = () -> {
                                Optional var10000 = registry2.getResourceKey(structureFeature).map(Object::toString);
                                Objects.requireNonNull(structureFeature);
                                return (String)var10000.orElseGet(structureFeature::toString);
                            };

                            try {
                                worldGenLevel.setCurrentlyGenerating(supplier);
                                structureFeatureManager.startsForFeature(sectionPos, structureFeature).forEach((structureStart) -> {
                                    structureStart.placeInChunk(worldGenLevel, structureFeatureManager, this, worldgenRandom, getWritableArea(chunkAccess), chunkPos);
                                });
                            } catch (Exception var29) {
                                CrashReport crashReport = CrashReport.forThrowable(var29, "Feature placement");
                                var33 = crashReport.addCategory("Feature");
                                Objects.requireNonNull(supplier);
                                var33.setDetail("Description", supplier::get);
                                throw new ReportedException(crashReport);
                            }
                        }
                    }

                    if (k < i) {
                        IntSet intSet = new IntArraySet();
                        var20 = set.iterator();

                        while(var20.hasNext()) {
                            Biome biome = (Biome)var20.next();
                            List<HolderSet<PlacedFeature>> list3 = biome.getGenerationSettings().features();
                            if (k < list3.size()) {
                                HolderSet<PlacedFeature> holderSet = (HolderSet)list3.get(k);
                                BiomeSource.StepFeatureData stepFeatureData = (BiomeSource.StepFeatureData)list.get(k);
                                holderSet.stream().map(Holder::value).forEach((placedFeaturex) -> {
                                    intSet.add(stepFeatureData.indexMapping().applyAsInt(placedFeaturex));
                                });
                            }
                        }

                        int n = intSet.size();
                        int[] is = intSet.toIntArray();
                        Arrays.sort(is);
                        BiomeSource.StepFeatureData stepFeatureData2 = (BiomeSource.StepFeatureData)list.get(k);

                        for(int o = 0; o < n; ++o) {
                            int p = is[o];
                            PlacedFeature placedFeature = (PlacedFeature)stepFeatureData2.features().get(p);
                            Supplier<String> supplier2 = () -> {
                                Optional var10000 = registry.getResourceKey(placedFeature).map(Object::toString);
                                Objects.requireNonNull(placedFeature);
                                return (String)var10000.orElseGet(placedFeature::toString);
                            };
                            worldgenRandom.setFeatureSeed(l, p, k);

                            try {
                                worldGenLevel.setCurrentlyGenerating(supplier2);
                                placedFeature.placeWithBiomeCheck(worldGenLevel, this, worldgenRandom, blockPos);
                            } catch (Exception var30) {
                                CrashReport crashReport2 = CrashReport.forThrowable(var30, "Feature placement");
                                var33 = crashReport2.addCategory("Feature");
                                Objects.requireNonNull(supplier2);
                                var33.setDetail("Description", supplier2::get);
                                throw new ReportedException(crashReport2);
                            }
                        }
                    }
                }

                worldGenLevel.setCurrentlyGenerating((Supplier)null);
            } catch (Exception var31) {
                CrashReport crashReport3 = CrashReport.forThrowable(var31, "Biome decoration");
                crashReport3.addCategory("Generation").setDetail("CenterX", (Object)chunkPos.x).setDetail("CenterZ", (Object)chunkPos.z).setDetail("Seed", (Object)l);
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

    public abstract void buildSurface(WorldGenRegion var1, StructureFeatureManager var2, ChunkAccess var3);

    public abstract void spawnOriginalMobs(WorldGenRegion var1);

    public StructureSettings getSettings() {
        return this.settings;
    }

    public int getSpawnHeight(LevelHeightAccessor levelHeightAccessor) {
        return 64;
    }

    public BiomeSource getBiomeSource() {
        return this.runtimeBiomeSource;
    }

    public abstract int getGenDepth();

    public WeightedRandomList<MobSpawnSettings.SpawnerData> getMobsAt(Holder<Biome> holder, StructureFeatureManager structureFeatureManager, MobCategory mobCategory, BlockPos blockPos) {
        return ((Biome)holder.value()).getMobSettings().getMobs(mobCategory);
    }

    public void createStructures(RegistryAccess registryAccess, StructureFeatureManager structureFeatureManager, ChunkAccess chunkAccess, StructureManager structureManager, long l) {
        ChunkPos chunkPos = chunkAccess.getPos();
        SectionPos sectionPos = SectionPos.bottomOf(chunkAccess);
        Registry<ConfiguredStructureFeature<?, ?>> registry = registryAccess.registryOrThrow(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY);
        Iterator var10 = Registry.STRUCTURE_FEATURE.iterator();

        while(true) {
            label40:
            while(true) {
                StructureFeature structureFeature;
                StructurePlacement structurePlacement;
                StructureStart structureStart;
                do {
                    do {
                        if (!var10.hasNext()) {
                            return;
                        }

                        structureFeature = (StructureFeature)var10.next();
                        structurePlacement = this.settings.getConfig(structureFeature);
                    } while(structurePlacement == null);

                    structureStart = structureFeatureManager.getStartForFeature(sectionPos, structureFeature, chunkAccess);
                } while(structureStart != null && structureStart.isValid());

                int i = fetchReferences(structureFeatureManager, chunkAccess, sectionPos, structureFeature);
                if (structurePlacement.isFeatureChunk(this, chunkPos.x, chunkPos.z)) {
                    Iterator var15 = this.getAllConfigurationsFor(structureFeature).iterator();

                    while(var15.hasNext()) {
                        Holder.Reference<ConfiguredStructureFeature<?, ?>> reference = (Holder.Reference)var15.next();
                        HolderSet<Biome> holderSet = ((ConfiguredStructureFeature)reference.value()).biomes();
                        StructureStart<?> structureStart2 = ((ConfiguredStructureFeature)reference.value()).generate(registryAccess, this, this.biomeSource, structureManager, l, chunkPos, i, chunkAccess, (holder) -> {
                            return holderSet.contains(this.adjustBiome(holder));
                        });
                        if (structureStart2.isValid()) {
                            structureFeatureManager.setStartForFeature(sectionPos, structureFeature, structureStart2, chunkAccess);
                            continue label40;
                        }
                    }
                }

                structureFeatureManager.setStartForFeature(sectionPos, structureFeature, StructureStart.INVALID_START, chunkAccess);
            }
        }
    }

    private static int fetchReferences(StructureFeatureManager structureFeatureManager, ChunkAccess chunkAccess, SectionPos sectionPos, StructureFeature<?> structureFeature) {
        StructureStart<?> structureStart = structureFeatureManager.getStartForFeature(sectionPos, structureFeature, chunkAccess);
        return structureStart != null ? structureStart.getReferences() : 0;
    }

    protected Holder<Biome> adjustBiome(Holder<Biome> holder) {
        return holder;
    }

    public void createReferences(WorldGenLevel worldGenLevel, StructureFeatureManager structureFeatureManager, ChunkAccess chunkAccess) {
        int i = true;
        ChunkPos chunkPos = chunkAccess.getPos();
        int j = chunkPos.x;
        int k = chunkPos.z;
        int l = chunkPos.getMinBlockX();
        int m = chunkPos.getMinBlockZ();
        SectionPos sectionPos = SectionPos.bottomOf(chunkAccess);

        for(int n = j - 8; n <= j + 8; ++n) {
            for(int o = k - 8; o <= k + 8; ++o) {
                long p = ChunkPos.asLong(n, o);
                Iterator var15 = worldGenLevel.getChunk(n, o).getAllStarts().values().iterator();

                while(var15.hasNext()) {
                    StructureStart<?> structureStart = (StructureStart)var15.next();

                    try {
                        if (structureStart.isValid() && structureStart.getBoundingBox().intersects(l, m, l + 15, m + 15)) {
                            structureFeatureManager.addReferenceForFeature(sectionPos, structureStart.getFeature(), p, chunkAccess);
                            DebugPackets.sendStructurePacket(worldGenLevel, structureStart);
                        }
                    } catch (Exception var20) {
                        CrashReport crashReport = CrashReport.forThrowable(var20, "Generating structure reference");
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Structure");
                        crashReportCategory.setDetail("Id", () -> {
                            return Registry.STRUCTURE_FEATURE.getKey(structureStart.getFeature()).toString();
                        });
                        crashReportCategory.setDetail("Name", () -> {
                            return structureStart.getFeature().getFeatureName();
                        });
                        crashReportCategory.setDetail("Class", () -> {
                            return structureStart.getFeature().getClass().getCanonicalName();
                        });
                        throw new ReportedException(crashReport);
                    }
                }
            }
        }

    }

    public abstract CompletableFuture<ChunkAccess> fillFromNoise(Executor var1, Blender var2, StructureFeatureManager var3, ChunkAccess var4);

    public abstract int getSeaLevel();

    public abstract int getMinY();

    public abstract int getBaseHeight(int var1, int var2, Heightmap.Types var3, LevelHeightAccessor var4);

    public abstract NoiseColumn getBaseColumn(int var1, int var2, LevelHeightAccessor var3);

    public int getFirstFreeHeight(int i, int j, Heightmap.Types types, LevelHeightAccessor levelHeightAccessor) {
        return this.getBaseHeight(i, j, types, levelHeightAccessor);
    }

    public int getFirstOccupiedHeight(int i, int j, Heightmap.Types types, LevelHeightAccessor levelHeightAccessor) {
        return this.getBaseHeight(i, j, types, levelHeightAccessor) - 1;
    }

    public List<ChunkPos> getRingPositionsFor(ConcentricRingsStructurePlacement concentricRingsStructurePlacement) {
        if (!this.hasGeneratedRings) {
            this.generateAllRings();
            this.hasGeneratedRings = true;
        }

        return (List)this.ringPositions.get(concentricRingsStructurePlacement);
    }

    public long seed() {
        return this.seed;
    }

    public abstract void addDebugScreenInfo(List<String> var1, BlockPos var2);

    static {
        Registry.register(Registry.CHUNK_GENERATOR, (String)"noise", NoiseBasedChunkGenerator.CODEC);
        Registry.register(Registry.CHUNK_GENERATOR, (String)"flat", FlatLevelSource.CODEC);
        Registry.register(Registry.CHUNK_GENERATOR, (String)"debug", DebugLevelSource.CODEC);
        CODEC = Registry.CHUNK_GENERATOR.byNameCodec().dispatchStable(ChunkGenerator::codec, Function.identity());
    }
}

