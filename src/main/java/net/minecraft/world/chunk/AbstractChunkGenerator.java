package net.minecraft.world.chunk;

import java.util.BitSet;
import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.carver.AbstractWorldCarver;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.structure.StructureFeature;

public abstract class AbstractChunkGenerator<C extends ChunkGeneratorSettings> implements ChunkGenerator<C> {
    protected final World world;
    protected final long seed;
    protected final BiomeSource biomeSource;

    public AbstractChunkGenerator(World world, BiomeSource biomeSource) {
        this.world = world;
        this.seed = world.getSeed();
        this.biomeSource = biomeSource;
    }

    @Override
    public void carve(WorldGenRegion worldGenRegion) {
        WorldGenRandom worldGenRandom = new WorldGenRandom(this.seed);
        int i = 8;
        int j = worldGenRegion.getChunkX();
        int k = worldGenRegion.getChunkZ();
        BitSet bitSet = new BitSet(65536);

        for (int l = j - 8; l <= j + 8; l++) {
            for (int m = k - 8; m <= k + 8; m++) {
                for (AbstractWorldCarver abstractWorldCarver : worldGenRegion.getChunkSource()
                    .getGenerator()
                    .getBiomeSource()
                    .getBiome(new BlockPos(l * 16, 0, m * 16), null)
                    .getCarvers()) {
                    worldGenRandom.setLargeFeatureSeed(worldGenRegion.getWorld().getSeed(), l, m);
                    if (abstractWorldCarver.m_50809553(worldGenRegion, worldGenRandom, l, m)) {
                        abstractWorldCarver.m_51978137(worldGenRegion, worldGenRandom, l, m, j, k, bitSet);
                    }
                }
            }
        }
    }

    @Nullable
    @Override
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos, boolean bl) {
        StructureFeature structureFeature = StructureFeature.STRUCTURES.get(string);
        return structureFeature != null ? structureFeature.findNearestPosition(world, this, blockPos, bl) : null;
    }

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
}

