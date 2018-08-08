package net.minecraft.world.chunk;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.BitSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.util.Long2ObjectCache;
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

public abstract class AbstractChunkGenerator<C extends ChunkGeneratorSettings> implements ChunkGenerator<C> {
    protected final WorldAccess world;
    protected final long seed;
    protected final BiomeSource biomeSource;
    protected final Map<StructureFeature<? extends Configuration>, Long2ObjectMap<StructureStart>> structures = Maps.newHashMap();
    protected final Map<StructureFeature<? extends Configuration>, Long2ObjectMap<LongSet>> structureReferences = Maps.newHashMap();

    public AbstractChunkGenerator(WorldAccess worldAccess, BiomeSource biomeSource) {
        this.world = worldAccess;
        this.seed = worldAccess.getSeed();
        this.biomeSource = biomeSource;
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
                    if (configuredWorldCarver.isStartChunk(worldGenRegion, worldGenRandom, l, m, Configuration.NONE)) {
                        configuredWorldCarver.carve(worldGenRegion, worldGenRandom, l, m, j, k, bitSet, Configuration.NONE);
                    }
                }
            }
        }
    }

    @Nullable
    @Override
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos, int i, boolean bl) {
        StructureFeature<?> structureFeature = Feature.STRUCTURES.get(string.toLowerCase(Locale.ROOT));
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

    public void buildSurfaces(ChunkAccess chunkAccess, Biome[] biomes, WorldGenRandom worldGenRandom, int i) {
        double d = 0.03125;
        ChunkPos chunkPos = chunkAccess.getPos();
        int j = chunkPos.getMinBlockPosX();
        int k = chunkPos.getMinBlockPosZ();
        double[] ds = this.getSurfaceNoise(chunkPos.x, chunkPos.z);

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
    public abstract C getSettings();

    public abstract double[] getSurfaceNoise(int i, int j);

    @Override
    public boolean canGenerateStructure(Biome biome, StructureFeature<? extends Configuration> structureFeature) {
        return biome.hasStructure(structureFeature);
    }

    @Nullable
    @Override
    public Configuration getStructureConfiguration(Biome biome, StructureFeature<? extends Configuration> structureFeature) {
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
    public Long2ObjectMap<StructureStart> getStructureStarts(StructureFeature<? extends Configuration> structureFeature) {
        return this.structures.computeIfAbsent(structureFeature, structureFeaturex -> Long2ObjectMaps.synchronize(new Long2ObjectCache<>(8192, 10000)));
    }

    @Override
    public Long2ObjectMap<LongSet> getStructureReferences(StructureFeature<? extends Configuration> structureFeature) {
        return this.structureReferences
            .computeIfAbsent(structureFeature, structureFeaturex -> Long2ObjectMaps.synchronize(new Long2ObjectCache<>(8192, 10000)));
    }

    @Override
    public int getGenerationDepth() {
        return 256;
    }
}

