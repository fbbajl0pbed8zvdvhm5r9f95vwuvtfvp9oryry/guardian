package net.minecraft.world.chunk;

import java.util.BitSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_58640458;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.carver.ConfiguredWorldCarver;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.StructureFeature;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.gen.structure.template.StructureManager;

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

    protected Biome m_64814714(ChunkAccess chunkAccess) {
        return chunkAccess.m_60829861(BlockPos.ORIGIN);
    }

    protected Biome m_48692507(WorldGenRegion worldGenRegion, BlockPos blockPos) {
        return this.biomeSource.getBiome(blockPos);
    }

    public void m_62068603(ChunkAccess chunkAccess, GenerationStep.Carving carving) {
        WorldGenRandom worldGenRandom = new WorldGenRandom();
        int i = 8;
        ChunkPos chunkPos = chunkAccess.getPos();
        int j = chunkPos.x;
        int k = chunkPos.z;
        BitSet bitSet = chunkAccess.getCarvingMask(carving);

        for (int l = j - 8; l <= j + 8; l++) {
            for (int m = k - 8; m <= k + 8; m++) {
                List<ConfiguredWorldCarver<?>> list = this.m_64814714(chunkAccess).getCarvers(carving);
                ListIterator<ConfiguredWorldCarver<?>> listIterator = list.listIterator();

                while (listIterator.hasNext()) {
                    int n = listIterator.nextIndex();
                    ConfiguredWorldCarver<?> configuredWorldCarver = listIterator.next();
                    worldGenRandom.setLargeFeatureSeed(this.seed + n, l, m);
                    if (configuredWorldCarver.m_90392728(worldGenRandom, l, m)) {
                        configuredWorldCarver.m_19206700(chunkAccess, worldGenRandom, this.m_11324881(), l, m, j, k, bitSet);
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
        int i = worldGenRegion.getChunkX();
        int j = worldGenRegion.getChunkZ();
        int k = i * 16;
        int l = j * 16;
        BlockPos blockPos = new BlockPos(k, 0, l);
        Biome biome = this.m_48692507(worldGenRegion, blockPos.add(8, 8, 8));
        WorldGenRandom worldGenRandom = new WorldGenRandom();
        long m = worldGenRandom.setDecorationSeed(worldGenRegion.getSeed(), k, l);

        for (GenerationStep.Decoration decoration : GenerationStep.Decoration.values()) {
            try {
                biome.placeFeatures(decoration, this, worldGenRegion, m, worldGenRandom, blockPos);
            } catch (Exception exception) {
                CrashReport crashReport = CrashReport.of(exception, "Biome decoration");
                crashReport.addCategory("Generation")
                    .add("CenterX", i)
                    .add("CenterZ", j)
                    .add("Step", decoration)
                    .add("Seed", m)
                    .add("Biome", Registry.BIOME.getKey(biome));
                throw new CrashException(crashReport);
            }
        }
    }

    public abstract void m_64016995(ChunkAccess chunkAccess);

    public void m_31974134(WorldGenRegion worldGenRegion) {
    }

    public C m_85794930() {
        return this.config;
    }

    public abstract int m_91293047();

    public void m_24100391(ServerWorld serverWorld, boolean bl, boolean bl2) {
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

    public void m_49110382(ChunkAccess chunkAccess, AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager) {
        for (StructureFeature<?> structureFeature : Feature.DEFAULT_SPAWN_ENTRIES.values()) {
            if (abstractChunkGenerator.getBiomeSource().canGenerateStructure(structureFeature)) {
                WorldGenRandom worldGenRandom = new WorldGenRandom();
                ChunkPos chunkPos = chunkAccess.getPos();
                StructureStart structureStart = StructureStart.f_36001486;
                if (structureFeature.isFeatureChunk(abstractChunkGenerator, worldGenRandom, chunkPos.x, chunkPos.z)) {
                    Biome biome = this.getBiomeSource().getBiome(new BlockPos(chunkPos.getMinBlockPosX() + 9, 0, chunkPos.getMinBlockPosZ() + 9));
                    StructureStart structureStart2 = structureFeature.createStructure()
                        .m_06989558(structureFeature, chunkPos.x, chunkPos.z, biome, StructureBox.infinite(), 0, abstractChunkGenerator.getSeed());
                    structureStart2.m_49330310(this, structureManager, chunkPos.x, chunkPos.z, biome);
                    structureStart = structureStart2.m_42672907() ? structureStart2 : StructureStart.f_36001486;
                }

                chunkAccess.setStructureStart(structureFeature.getName(), structureStart);
            }
        }
    }

    public void m_99640899(WorldAccess worldAccess, ChunkAccess chunkAccess) {
        int i = 8;
        int j = chunkAccess.getPos().x;
        int k = chunkAccess.getPos().z;
        int l = j << 4;
        int m = k << 4;

        for (int n = j - 8; n <= j + 8; n++) {
            for (int o = k - 8; o <= k + 8; o++) {
                long p = ChunkPos.toLong(n, o);

                for (Entry<String, StructureStart> entry : worldAccess.m_94964779(n, o).getStructureStarts().entrySet()) {
                    StructureStart structureStart = entry.getValue();
                    if (structureStart != StructureStart.f_36001486 && structureStart.getBounds().intersects(l, m, l + 15, m + 15)) {
                        chunkAccess.addStructureReference(entry.getKey(), p);
                        C_58640458.m_47976582(worldAccess, structureStart);
                    }
                }
            }
        }
    }

    public abstract void m_77550574(WorldAccess worldAccess, ChunkAccess chunkAccess);

    public int m_11324881() {
        return 63;
    }

    public abstract int m_07203520(int i, int j, HeightMap.Type type);

    public int m_43136814(int i, int j, HeightMap.Type type) {
        return this.m_07203520(i, j, type);
    }

    public int m_75724241(int i, int j, HeightMap.Type type) {
        return this.m_07203520(i, j, type) - 1;
    }
}

