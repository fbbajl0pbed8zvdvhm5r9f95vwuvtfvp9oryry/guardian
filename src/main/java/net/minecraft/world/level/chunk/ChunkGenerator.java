package net.minecraft.world.level.chunk;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import java.util.BitSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Random;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.data.worldgen.StructureFeatures;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.StructureSettings;
import net.minecraft.world.level.levelgen.WorldgenRandom;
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

    public ChunkGenerator(BiomeSource biomeSource, StructureSettings settings) {
        this(biomeSource, biomeSource, settings, 0L);
    }

    public ChunkGenerator(BiomeSource biomeSource, BiomeSource runtimeSource, StructureSettings settings, long strongholdSeed) {
        this.biomeSource = biomeSource;
        this.runtimeBiomeSource = runtimeSource;
        this.settings = settings;
        this.strongholdSeed = strongholdSeed;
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
                    BlockPos blockPos = this.biomeSource.findBiomeHorizontal((o << 4) + 8, 0, (p << 4) + 8, 112, list::contains, random);
                    if (blockPos != null) {
                        o = blockPos.getX() >> 4;
                        p = blockPos.getZ() >> 4;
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

    @Environment(EnvType.CLIENT)
    public abstract ChunkGenerator withSeed(long seed);

    public void createBiomes(Registry<Biome> biomes, ChunkAccess chunk) {
        ChunkPos chunkPos = chunk.getPos();
        ((ProtoChunk)chunk).setBiomes(new ChunkBiomeContainer(biomes, chunkPos, this.runtimeBiomeSource));
    }

    public void applyCarvers(long seed, BiomeManager biomeManager, ChunkAccess chunk, GenerationStep.Carving carving) {
        BiomeManager biomeManager2 = biomeManager.withDifferentSource(this.biomeSource);
        WorldgenRandom worldgenRandom = new WorldgenRandom();
        int i = 8;
        ChunkPos chunkPos = chunk.getPos();
        int j = chunkPos.x;
        int k = chunkPos.z;
        BiomeGenerationSettings biomeGenerationSettings = this.biomeSource.getNoiseBiome(chunkPos.x << 2, 0, chunkPos.z << 2).getGenerationSettings();
        BitSet bitSet = ((ProtoChunk)chunk).getOrCreateCarvingMask(carving);

        for (int l = j - 8; l <= j + 8; l++) {
            for (int m = k - 8; m <= k + 8; m++) {
                List<Supplier<ConfiguredWorldCarver<?>>> list = biomeGenerationSettings.getCarvers(carving);
                ListIterator<Supplier<ConfiguredWorldCarver<?>>> listIterator = list.listIterator();

                while (listIterator.hasNext()) {
                    int n = listIterator.nextIndex();
                    ConfiguredWorldCarver<?> configuredWorldCarver = listIterator.next().get();
                    worldgenRandom.setLargeFeatureSeed(seed + n, l, m);
                    if (configuredWorldCarver.isStartChunk(worldgenRandom, l, m)) {
                        configuredWorldCarver.carve(chunk, biomeManager2::getBiome, worldgenRandom, this.getSeaLevel(), l, m, j, k, bitSet);
                    }
                }
            }
        }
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
                mutableBlockPos.set((chunkPos.x << 4) + 8, 32, (chunkPos.z << 4) + 8);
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

    public void applyBiomeDecoration(WorldGenRegion region, StructureFeatureManager structureManager) {
        int i = region.getCenterX();
        int j = region.getCenterZ();
        int k = i * 16;
        int l = j * 16;
        BlockPos blockPos = new BlockPos(k, 0, l);
        Biome biome = this.biomeSource.getNoiseBiome((i << 2) + 2, 2, (j << 2) + 2);
        WorldgenRandom worldgenRandom = new WorldgenRandom();
        long m = worldgenRandom.setDecorationSeed(region.getSeed(), k, l);

        try {
            biome.generate(structureManager, this, region, m, worldgenRandom, blockPos);
        } catch (Exception exception) {
            CrashReport crashReport = CrashReport.forThrowable(exception, "Biome decoration");
            crashReport.addCategory("Generation").setDetail("CenterX", i).setDetail("CenterZ", j).setDetail("Seed", m).setDetail("Biome", biome);
            throw new ReportedException(crashReport);
        }
    }

    /**
     * Generate the SURFACE part of a chunk
     */
    public abstract void buildSurfaceAndBedrock(WorldGenRegion level, ChunkAccess chunk);

    public void spawnOriginalMobs(WorldGenRegion region) {
    }

    public StructureSettings getSettings() {
        return this.settings;
    }

    public int getSpawnHeight() {
        return 64;
    }

    public BiomeSource getBiomeSource() {
        return this.runtimeBiomeSource;
    }

    public int getGenDepth() {
        return 256;
    }

    public List<MobSpawnSettings.SpawnerData> getMobsAt(
        Biome biome, StructureFeatureManager structureFeatureManager, MobCategory mobCategory, BlockPos blockPos
    ) {
        return biome.getMobSettings().getMobs(mobCategory);
    }

    public void createStructures(
        RegistryAccess registry, StructureFeatureManager structureManager, ChunkAccess chunk, StructureManager templateManager, long seed
    ) {
        ChunkPos chunkPos = chunk.getPos();
        Biome biome = this.biomeSource.getNoiseBiome((chunkPos.x << 2) + 2, 0, (chunkPos.z << 2) + 2);
        this.createStructure(StructureFeatures.STRONGHOLD, registry, structureManager, chunk, templateManager, seed, chunkPos, biome);

        for (Supplier<ConfiguredStructureFeature<?, ?>> supplier : biome.getGenerationSettings().structures()) {
            this.createStructure(supplier.get(), registry, structureManager, chunk, templateManager, seed, chunkPos, biome);
        }
    }

    private void createStructure(
        ConfiguredStructureFeature<?, ?> configuredStructureFeature,
        RegistryAccess registryAccess,
        StructureFeatureManager structureFeatureManager,
        ChunkAccess chunkAccess,
        StructureManager structureManager,
        long l,
        ChunkPos chunkPos,
        Biome biome
    ) {
        StructureStart<?> structureStart = structureFeatureManager.getStartForFeature(
            SectionPos.of(chunkAccess.getPos(), 0), configuredStructureFeature.feature, chunkAccess
        );
        int i = structureStart != null ? structureStart.getReferences() : 0;
        StructureFeatureConfiguration structureFeatureConfiguration = this.settings.getConfig(configuredStructureFeature.feature);
        if (structureFeatureConfiguration != null) {
            StructureStart<?> structureStart2 = configuredStructureFeature.generate(
                registryAccess, this, this.biomeSource, structureManager, l, chunkPos, biome, i, structureFeatureConfiguration
            );
            structureFeatureManager.setStartForFeature(SectionPos.of(chunkAccess.getPos(), 0), configuredStructureFeature.feature, structureStart2, chunkAccess);
        }
    }

    public void createReferences(WorldGenLevel level, StructureFeatureManager structureManager, ChunkAccess chunk) {
        int i = 8;
        int j = chunk.getPos().x;
        int k = chunk.getPos().z;
        int l = j << 4;
        int m = k << 4;
        SectionPos sectionPos = SectionPos.of(chunk.getPos(), 0);

        for (int n = j - 8; n <= j + 8; n++) {
            for (int o = k - 8; o <= k + 8; o++) {
                long p = ChunkPos.asLong(n, o);

                for (StructureStart<?> structureStart : level.getChunk(n, o).getAllStarts().values()) {
                    try {
                        if (structureStart != StructureStart.INVALID_START && structureStart.getBoundingBox().intersects(l, m, l + 15, m + 15)) {
                            structureManager.addReferenceForFeature(sectionPos, structureStart.getFeature(), p, chunk);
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

    public abstract void fillFromNoise(LevelAccessor levelAccessor, StructureFeatureManager structureFeatureManager, ChunkAccess chunkAccess);

    public int getSeaLevel() {
        return 63;
    }

    public abstract int getBaseHeight(int i, int j, Heightmap.Types types);

    public abstract BlockGetter getBaseColumn(int i, int j);

    public int getFirstFreeHeight(int i, int j, Heightmap.Types types) {
        return this.getBaseHeight(i, j, types);
    }

    public int getFirstOccupiedHeight(int i, int j, Heightmap.Types types) {
        return this.getBaseHeight(i, j, types) - 1;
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

