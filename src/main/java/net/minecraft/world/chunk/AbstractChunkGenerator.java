package net.minecraft.world.chunk;

import java.util.BitSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Random;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.carver.ConfiguredWorldCarver;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.StructureFeature;
import net.minecraft.world.gen.structure.StructureStart;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class AbstractChunkGenerator<C extends ChunkGeneratorSettings> implements ChunkGenerator<C> {
    private static final Logger f_59681099 = LogManager.getLogger();
    protected final WorldAccess world;
    protected final long seed;
    protected final BiomeSource biomeSource;

    public AbstractChunkGenerator(WorldAccess worldAccess, BiomeSource biomeSource) {
        this.world = worldAccess;
        this.seed = worldAccess.getSeed();
        this.biomeSource = biomeSource;
    }

    @Override
    public void m_50413944(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        Biome[] biomes = this.biomeSource.getBiomes(i * 16, j * 16, 16, 16);
        chunkAccess.setBiomes(biomes);
    }

    @Override
    public void carve(WorldGenRegion worldGenRegion, GenerationStep.Carving carving) {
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
    @Override
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos, int i, boolean bl) {
        StructureFeature<?> structureFeature = Feature.DEFAULT_SPAWN_ENTRIES.get(string.toLowerCase(Locale.ROOT));
        return structureFeature != null ? structureFeature.findNearestPosition(world, this, blockPos, i, bl) : null;
    }

    protected void placeBedrock(ChunkAccess chunkAccess, Random random) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int i = chunkAccess.getPos().getMinBlockPosX();
        int j = chunkAccess.getPos().getMinBlockPosZ();

        for (BlockPos blockPos : BlockPos.iterateRegion(i, 0, j, i + 16, 0, j + 16)) {
            for (int k = 4; k >= 0; k--) {
                if (k <= random.nextInt(5)) {
                    chunkAccess.setBlockState(mutable.set(blockPos.getX(), k, blockPos.getZ()), Blocks.BEDROCK.defaultState(), false);
                }
            }
        }
    }

    @Override
    public void decorate(WorldGenRegion worldGenRegion) {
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

    public void buildSurfaces(ChunkAccess chunkAccess, WorldGenRandom worldGenRandom, int i) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int j = chunkPos.getMinBlockPosX();
        int k = chunkPos.getMinBlockPosZ();
        double[] ds = this.getSurfaceNoise(chunkPos.x, chunkPos.z);
        Biome[] biomes = chunkAccess.getBiomes();

        for (int l = 0; l < 16; l++) {
            for (int m = 0; m < 16; m++) {
                int n = j + l;
                int o = k + m;
                int p = chunkAccess.getHeight(HeightMap.Type.WORLD_SURFACE_WORLDGEN, l, m) + 1;
                biomes[m * 16 + l]
                    .buildSurfaces(
                        worldGenRandom,
                        chunkAccess,
                        n,
                        o,
                        p,
                        ds[m * 16 + l],
                        this.getSettings().getDefaultBlock(),
                        this.getSettings().getDefaultFluid(),
                        i,
                        this.world.getSeed()
                    );
            }
        }
    }

    @Override
    public void m_64016995(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        this.m_77550574(chunkAccess);
        chunkAccess.removeNoiseMask();
        WorldGenRandom worldGenRandom = new WorldGenRandom();
        worldGenRandom.setBaseChunkSeed(i, j);
        this.buildSurfaces(chunkAccess, worldGenRandom, this.world.getSeaLevel());
        this.placeBedrock(chunkAccess, worldGenRandom);
        chunkAccess.addHeightMaps(HeightMap.Type.WORLD_SURFACE_WORLDGEN, HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
    }

    private double m_89792703(double[] ds, int i, int j, int k, int l, int m) {
        return ds[(k * j + m) * i + l];
    }

    protected void m_55976499(BitSet bitSet, int[] is, double[] ds, int i, int j, int k, int l) {
        int m = j + 1;
        int n = i + 1;

        for (int o = 0; o < i; o++) {
            for (int p = 0; p < i; p++) {
                for (int q = 0; q < j; q++) {
                    double d = this.m_89792703(ds, m, n, o, q, p);
                    double e = this.m_89792703(ds, m, n, o, q, p + 1);
                    double f = this.m_89792703(ds, m, n, o + 1, q, p);
                    double g = this.m_89792703(ds, m, n, o + 1, q, p + 1);
                    double h = this.m_89792703(ds, m, n, o, q + 1, p);
                    double r = this.m_89792703(ds, m, n, o, q + 1, p + 1);
                    double s = this.m_89792703(ds, m, n, o + 1, q + 1, p);
                    double t = this.m_89792703(ds, m, n, o + 1, q + 1, p + 1);

                    for (int u = 0; u < k; u++) {
                        double v = (double)u / k;
                        double w = d + (h - d) * v;
                        double x = e + (r - e) * v;
                        double y = f + (s - f) * v;
                        double z = g + (t - g) * v;

                        for (int ab = 0; ab < l; ab++) {
                            double bb = (double)ab / l;
                            double cb = w + (y - w) * bb;
                            double db = x + (z - x) * bb;

                            for (int eb = 0; eb < l; eb++) {
                                double fb = (double)eb / l;
                                double gb = cb + (db - cb) * fb;
                                if (gb > 0.0) {
                                    int hb = o * l + ab;
                                    int ib = q * k + u;
                                    int jb = p * l + eb;
                                    bitSet.set(hb | jb << 4 | ib << 8);
                                    is[jb + hb * 16] = ib;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public abstract C getSettings();

    public abstract double[] getSurfaceNoise(int i, int j);

    protected abstract void m_77550574(ChunkAccess chunkAccess);

    @Override
    public void generate(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        this.generate(i, j, chunkAccess);
    }

    protected abstract void generate(int i, int j, ChunkAccess chunkAccess);

    @Override
    public boolean canGenerateStructure(Biome biome, StructureFeature<? extends Configuration> structureFeature) {
        return biome.hasStructure(structureFeature);
    }

    @Nullable
    @Override
    public <C extends Configuration> C getStructureConfiguration(Biome biome, StructureFeature<C> structureFeature) {
        return biome.getStructureConfig(structureFeature);
    }

    @Override
    public BiomeSource getBiomeSource() {
        return this.biomeSource;
    }

    @Override
    public long getSeed() {
        return this.seed;
    }

    @Override
    public int getGenerationDepth() {
        return 256;
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
        return this.world.getBiome(blockPos).getSpawnEntries(mobCategory);
    }

    @Override
    public void m_49110382(WorldAccess worldAccess, ChunkAccess chunkAccess, ChunkGenerator<?> chunkGenerator) {
        for (StructureFeature<?> structureFeature : Feature.DEFAULT_SPAWN_ENTRIES.values()) {
            if (structureFeature.canGenerateStructures(worldAccess) && chunkGenerator.getBiomeSource().canGenerateStructure(structureFeature)) {
                WorldGenRandom worldGenRandom = new WorldGenRandom();
                ChunkPos chunkPos = chunkAccess.getPos();
                StructureStart structureStart = StructureFeature.INVALID;
                if (structureFeature.isFeatureChunk(chunkGenerator, worldGenRandom, chunkPos.x, chunkPos.z)) {
                    StructureStart structureStart2 = structureFeature.createStructure(worldAccess, chunkGenerator, worldGenRandom, chunkPos.x, chunkPos.z);
                    structureStart = structureStart2.isValid() ? structureStart2 : StructureFeature.INVALID;
                }

                chunkAccess.setStructureStart(structureFeature.getName(), structureStart);
            }
        }
    }

    @Override
    public void m_99640899(WorldAccess worldAccess, ChunkAccess chunkAccess, ChunkGenerator<?> chunkGenerator) {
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

    @Override
    public void m_56763669(WorldAccess worldAccess, ChunkAccess chunkAccess, ChunkGenerator<?> chunkGenerator) {
    }
}

