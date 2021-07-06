package net.minecraft.world.level.chunk;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import java.util.BitSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.data.worldgen.StructureFeatures;
import net.minecraft.network.protocol.game.DebugPackets;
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
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.BaseStoneSource;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.SingleBaseStoneSource;
import net.minecraft.world.level.levelgen.StructureSettings;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.StrongholdConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.StructureFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;

public abstract class ChunkGenerator {
    public static final Codec<ChunkGenerator> CODEC = Registry.CHUNK_GENERATOR.dispatchStable(ChunkGenerator::codec, Function.identity());
    protected final BiomeSource biomeSource;
    protected final BiomeSource runtimeBiomeSource;
    private final StructureSettings settings;
    private final long strongholdSeed;
    private final List<ChunkPos> strongholdPositions = Lists.newArrayList();
    private final BaseStoneSource defaultBaseStoneSource;

    public ChunkGenerator(BiomeSource biomeSource, StructureSettings settings) {
        this(biomeSource, biomeSource, settings, 0L);
    }

    public ChunkGenerator(BiomeSource biomeSource, BiomeSource runtimeBiomeSource, StructureSettings settings, long strongholdSeed) {
        this.biomeSource = biomeSource;
        this.runtimeBiomeSource = runtimeBiomeSource;
        this.settings = settings;
        this.strongholdSeed = strongholdSeed;
        this.defaultBaseStoneSource = new SingleBaseStoneSource(Blocks.STONE.defaultBlockState());
    }

    private void generateStrongholds() {
        if (this.strongholdPositions.isEmpty()) {
            StrongholdConfiguration strongholdConfiguration = this.settings.stronghold();
            if (strongholdConfiguration != null && strongholdConfiguration.count() != 0) {
                List<Biome> list = Lists.newArrayList();

                for (Biome biome : this.biomeSource.possibleBiomes()) {
                    if (biome.getGenerationSettings().isValidStart(StructureFeature.STRONGHOLD)) {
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
                        .findBiomeHorizontal(SectionPos.sectionToBlockCoord(o, 8), 0, SectionPos.sectionToBlockCoord(p, 8), 112, list::contains, random);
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

    protected abstract Codec<? extends ChunkGenerator> codec();

    public abstract ChunkGenerator withSeed(long seed);

    public void createBiomes(Registry<Biome> biomes, ChunkAccess chunk) {
        ChunkPos chunkPos = chunk.getPos();
        ((ProtoChunk)chunk).setBiomes(new ChunkBiomeContainer(biomes, chunk, chunkPos, this.runtimeBiomeSource));
    }

    public void applyCarvers(long seed, BiomeManager biomeManager, ChunkAccess chunk, GenerationStep.Carving step) {
        BiomeManager biomeManager2 = biomeManager.withDifferentSource(this.biomeSource);
        WorldgenRandom worldgenRandom = new WorldgenRandom();
        int i = 8;
        ChunkPos chunkPos = chunk.getPos();
        CarvingContext carvingContext = new CarvingContext(this, chunk);
        Aquifer aquifer = this.createAquifer(chunk);
        BitSet bitSet = ((ProtoChunk)chunk).getOrCreateCarvingMask(step);

        for (int j = -8; j <= 8; j++) {
            for (int k = -8; k <= 8; k++) {
                ChunkPos chunkPos2 = new ChunkPos(chunkPos.x + j, chunkPos.z + k);
                BiomeGenerationSettings biomeGenerationSettings = this.biomeSource
                    .getNoiseBiome(QuartPos.fromBlock(chunkPos2.getMinBlockX()), 0, QuartPos.fromBlock(chunkPos2.getMinBlockZ()))
                    .getGenerationSettings();
                List<Supplier<ConfiguredWorldCarver<?>>> list = biomeGenerationSettings.getCarvers(step);
                ListIterator<Supplier<ConfiguredWorldCarver<?>>> listIterator = list.listIterator();

                while (listIterator.hasNext()) {
                    int l = listIterator.nextIndex();
                    ConfiguredWorldCarver<?> configuredWorldCarver = listIterator.next().get();
                    worldgenRandom.setLargeFeatureSeed(seed + l, chunkPos2.x, chunkPos2.z);
                    if (configuredWorldCarver.isStartChunk(worldgenRandom)) {
                        configuredWorldCarver.carve(carvingContext, chunk, biomeManager2::getBiome, worldgenRandom, aquifer, chunkPos2, bitSet);
                    }
                }
            }
        }
    }

    protected Aquifer createAquifer(ChunkAccess chunk) {
        return Aquifer.createDisabled(this.getSeaLevel(), Blocks.WATER.defaultBlockState());
    }

    @Nullable
    public BlockPos findNearestMapFeature(ServerLevel level, StructureFeature<?> structure, BlockPos pos, int searchRadius, boolean skipKnownStructures) {
        if (!this.biomeSource.canGenerateStructure(structure)) {
            return null;
        }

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
            return structureFeatureConfiguration == null
                ? null
                : structure.getNearestGeneratedFeature(
                    level, level.structureFeatureManager(), pos, searchRadius, skipKnownStructures, level.getSeed(), structureFeatureConfiguration
                );
        }
    }

    public void applyBiomeDecoration(WorldGenRegion level, StructureFeatureManager structureFeatureManager) {
        ChunkPos chunkPos = level.getCenter();
        int i = chunkPos.getMinBlockX();
        int j = chunkPos.getMinBlockZ();
        BlockPos blockPos = new BlockPos(i, level.getMinBuildHeight(), j);
        Biome biome = this.biomeSource.getPrimaryBiome(chunkPos);
        WorldgenRandom worldgenRandom = new WorldgenRandom();
        long l = worldgenRandom.setDecorationSeed(level.getSeed(), i, j);

        try {
            biome.generate(structureFeatureManager, this, level, l, worldgenRandom, blockPos);
        } catch (Exception exception) {
            CrashReport crashReport = CrashReport.forThrowable(exception, "Biome decoration");
            crashReport.addCategory("Generation")
                .setDetail("CenterX", chunkPos.x)
                .setDetail("CenterZ", chunkPos.z)
                .setDetail("Seed", l)
                .setDetail("Biome", biome);
            throw new ReportedException(crashReport);
        }
    }

    /**
     * Generate the SURFACE part of a chunk
     */
    public abstract void buildSurfaceAndBedrock(WorldGenRegion level, ChunkAccess chunk);

    public void spawnOriginalMobs(WorldGenRegion level) {
    }

    public StructureSettings getSettings() {
        return this.settings;
    }

    public int getSpawnHeight(LevelHeightAccessor level) {
        return 64;
    }

    public BiomeSource getBiomeSource() {
        return this.runtimeBiomeSource;
    }

    public int getGenDepth() {
        return 256;
    }

    public WeightedRandomList<MobSpawnSettings.SpawnerData> getMobsAt(
        Biome biome, StructureFeatureManager structureFeatureManager, MobCategory category, BlockPos pos
    ) {
        return biome.getMobSettings().getMobs(category);
    }

    public void createStructures(
        RegistryAccess registryAccess, StructureFeatureManager structureFeatureManager, ChunkAccess chunk, StructureManager structureManager, long seed
    ) {
        Biome biome = this.biomeSource.getPrimaryBiome(chunk.getPos());
        this.createStructure(StructureFeatures.STRONGHOLD, registryAccess, structureFeatureManager, chunk, structureManager, seed, biome);

        for (Supplier<ConfiguredStructureFeature<?, ?>> supplier : biome.getGenerationSettings().structures()) {
            this.createStructure(supplier.get(), registryAccess, structureFeatureManager, chunk, structureManager, seed, biome);
        }
    }

    private void createStructure(
        ConfiguredStructureFeature<?, ?> feature,
        RegistryAccess registryAccess,
        StructureFeatureManager structureFeatureManager,
        ChunkAccess chunk,
        StructureManager structureManager,
        long seed,
        Biome biome
    ) {
        ChunkPos chunkPos = chunk.getPos();
        SectionPos sectionPos = SectionPos.bottomOf(chunk);
        StructureStart<?> structureStart = structureFeatureManager.getStartForFeature(sectionPos, feature.feature, chunk);
        int i = structureStart != null ? structureStart.getReferences() : 0;
        StructureFeatureConfiguration structureFeatureConfiguration = this.settings.getConfig(feature.feature);
        if (structureFeatureConfiguration != null) {
            StructureStart<?> structureStart2 = feature.generate(
                registryAccess, this, this.biomeSource, structureManager, seed, chunkPos, biome, i, structureFeatureConfiguration, chunk
            );
            structureFeatureManager.setStartForFeature(sectionPos, feature.feature, structureStart2, chunk);
        }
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

    public abstract CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, StructureFeatureManager structureFeatureManager, ChunkAccess chunk);

    public int getSeaLevel() {
        return 63;
    }

    public int getMinY() {
        return 0;
    }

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

    public BaseStoneSource getBaseStoneSource() {
        return this.defaultBaseStoneSource;
    }

    static {
        Registry.register(Registry.CHUNK_GENERATOR, "noise", NoiseBasedChunkGenerator.CODEC);
        Registry.register(Registry.CHUNK_GENERATOR, "flat", FlatLevelSource.CODEC);
        Registry.register(Registry.CHUNK_GENERATOR, "debug", DebugLevelSource.CODEC);
    }
}

