package net.minecraft.world.chunk;

import java.util.BitSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.block.FallingBlock;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.carver.ConfiguredWorldCarver;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.StructureFeature;
import net.minecraft.world.gen.structure.StructureStart;

public abstract class AbstractChunkGenerator<C extends BaseChunkGeneratorSettings> {
    protected final WorldAccess world;
    protected final long seed;
    protected final BiomeSource biomeSource;
    protected final C config;

    public AbstractChunkGenerator(WorldAccess worldAccess, BiomeSource biomeSource, C baseChunkGeneratorSettings) {
        this.world = worldAccess;
        this.seed = worldAccess.getSeed();
        this.biomeSource = biomeSource;
        this.config = baseChunkGeneratorSettings;
    }

    public void m_50413944(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        Biome[] biomes = this.biomeSource.getBiomes(i * 16, j * 16, 16, 16);
        chunkAccess.setBiomes(biomes);
    }

    public void m_62068603(WorldGenRegion worldGenRegion, GenerationStep.Carving carving) {
        WorldGenRandom worldGenRandom = new WorldGenRandom(this.seed);
        int i = 8;
        int j = worldGenRegion.getChunkX();
        int k = worldGenRegion.getChunkZ();
        BitSet bitSet = worldGenRegion.getChunkAt(j, k).getCarvingMask(carving);

        for (int l = j - 8; l <= j + 8; l++) {
            for (int m = k - 8; m <= k + 8; m++) {
                List<ConfiguredWorldCarver<?>> list = worldGenRegion.getChunkSource()
                    .getGenerator()
                    .getBiomeSource()
                    .getBiome(new BlockPos(l * 16, 0, m * 16), null)
                    .getCarvers(carving);
                ListIterator<ConfiguredWorldCarver<?>> listIterator = list.listIterator();

                while (listIterator.hasNext()) {
                    int n = listIterator.nextIndex();
                    ConfiguredWorldCarver<?> configuredWorldCarver = listIterator.next();
                    worldGenRandom.setLargeFeatureSeed(worldGenRegion.getWorld().getSeed() + n, l, m);
                    if (configuredWorldCarver.m_90392728(worldGenRegion, worldGenRandom, l, m)) {
                        configuredWorldCarver.m_19206700(worldGenRegion, worldGenRandom, l, m, j, k, bitSet);
                    }
                }
            }
        }
    }

    @Nullable
    public BlockPos m_03677617(World world, String string, BlockPos blockPos, int i, boolean bl) {
        StructureFeature<?> structureFeature = Feature.DEFAULT_SPAWN_ENTRIES.get(string.toLowerCase(Locale.ROOT));
        return structureFeature != null ? structureFeature.findNearestPosition(world, this, blockPos, i, bl) : null;
    }

    public void m_54880533(WorldGenRegion worldGenRegion) {
        FallingBlock.fallImmediately = true;
        int i = worldGenRegion.getChunkX();
        int j = worldGenRegion.getChunkZ();
        int k = i * 16;
        int l = j * 16;
        BlockPos blockPos = new BlockPos(k, 0, l);
        Biome biome = worldGenRegion.getChunkAt(i + 1, j + 1).getBiomes()[0];
        WorldGenRandom worldGenRandom = new WorldGenRandom();
        long m = worldGenRandom.setDecorationSeed(worldGenRegion.getSeed(), k, l);

        for (GenerationStep.Decoration decoration : GenerationStep.Decoration.values()) {
            biome.placeFeatures(decoration, this, worldGenRegion, m, worldGenRandom, blockPos);
        }

        FallingBlock.fallImmediately = false;
    }

    public abstract void m_64016995(ChunkAccess chunkAccess);

    public void m_31974134(WorldGenRegion worldGenRegion) {
    }

    public C m_85794930() {
        return this.config;
    }

    public abstract int m_91293047();

    protected abstract void m_77550574(ChunkAccess chunkAccess);

    public void m_98587515(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        this.generate(i, j, chunkAccess);
    }

    protected abstract void generate(int i, int j, ChunkAccess chunkAccess);

    public void m_24100391(World world, boolean bl, boolean bl2) {
    }

    public boolean m_00739587(Biome biome, StructureFeature<? extends Configuration> structureFeature) {
        return biome.hasStructure(structureFeature);
    }

    @Nullable
    public <C extends Configuration> C m_00609418(Biome biome, StructureFeature<C> structureFeature) {
        return biome.getStructureConfig(structureFeature);
    }

    public BiomeSource getBiomeSource() {
        return this.biomeSource;
    }

    public long getSeed() {
        return this.seed;
    }

    public int m_00454496() {
        return 256;
    }

    public List<Biome.SpawnEntry> m_07648116(MobCategory mobCategory, BlockPos blockPos) {
        return this.world.getBiome(blockPos).getSpawnEntries(mobCategory);
    }

    public void m_49110382(WorldAccess worldAccess, ChunkAccess chunkAccess, AbstractChunkGenerator<?> abstractChunkGenerator) {
        for (StructureFeature<?> structureFeature : Feature.DEFAULT_SPAWN_ENTRIES.values()) {
            if (structureFeature.canGenerateStructures(worldAccess) && abstractChunkGenerator.getBiomeSource().canGenerateStructure(structureFeature)) {
                WorldGenRandom worldGenRandom = new WorldGenRandom();
                ChunkPos chunkPos = chunkAccess.getPos();
                StructureStart structureStart = StructureFeature.INVALID;
                if (structureFeature.isFeatureChunk(abstractChunkGenerator, worldGenRandom, chunkPos.x, chunkPos.z)) {
                    StructureStart structureStart2 = structureFeature.createStructure(
                        worldAccess, abstractChunkGenerator, worldGenRandom, chunkPos.x, chunkPos.z
                    );
                    structureStart = structureStart2.isValid() ? structureStart2 : StructureFeature.INVALID;
                }

                chunkAccess.setStructureStart(structureFeature.getName(), structureStart);
            }
        }
    }

    public void m_99640899(WorldAccess worldAccess, ChunkAccess chunkAccess, AbstractChunkGenerator<?> abstractChunkGenerator) {
        int i = 8;
        int j = chunkAccess.getPos().x;
        int k = chunkAccess.getPos().z;
        int l = j << 4;
        int m = k << 4;

        for (int n = j - 8; n <= j + 8; n++) {
            for (int o = k - 8; o <= k + 8; o++) {
                long p = ChunkPos.toLong(n, o);

                for (Entry<String, StructureStart> entry : worldAccess.getChunkAt(n, o).getStructureStarts().entrySet()) {
                    StructureStart structureStart = entry.getValue();
                    if (structureStart != StructureFeature.INVALID && structureStart.getBounds().intersects(l, m, l + 15, m + 15)) {
                        chunkAccess.addStructureReference(entry.getKey(), p);
                    }
                }
            }
        }
    }

    public void m_56763669(WorldAccess worldAccess, ChunkAccess chunkAccess, AbstractChunkGenerator<?> abstractChunkGenerator) {
    }

    public int m_11324881(WorldView worldView) {
        return worldView.getSeaLevel();
    }

    public abstract int m_07203520(int i, int j, HeightMap.Type type);
}

