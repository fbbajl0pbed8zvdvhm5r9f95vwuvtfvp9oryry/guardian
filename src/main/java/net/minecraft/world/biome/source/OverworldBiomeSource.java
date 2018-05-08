package net.minecraft.world.biome.source;

import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldData;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeCache;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.layer.Layer;
import net.minecraft.world.biome.layer.Layers;
import net.minecraft.world.biome.source.settings.LayeredBiomeSourceSettings;
import net.minecraft.world.gen.chunk.settings.OverworldGeneratorSettings;
import net.minecraft.world.gen.structure.StructureFeature;

public class OverworldBiomeSource extends BiomeSource {
    private final BiomeCache cache = new BiomeCache(this);
    private final Layer noiseBiomes;
    private final Layer biomes;
    private final Biome[] possibleBiomes = new Biome[]{
        Biomes.OCEAN,
        Biomes.PLAINS,
        Biomes.DESERT,
        Biomes.EXTREME_HILLS,
        Biomes.FOREST,
        Biomes.TAIGA,
        Biomes.SWAMPLAND,
        Biomes.RIVER,
        Biomes.FROZEN_OCEAN,
        Biomes.FROZEN_RIVER,
        Biomes.ICE_FLATS,
        Biomes.ICE_MOUNTAINS,
        Biomes.MUSHROOM_ISLAND,
        Biomes.MUSHROOM_ISLAND_SHORE,
        Biomes.BEACHES,
        Biomes.DESERT_HILLS,
        Biomes.FOREST_HILLS,
        Biomes.TAIGA_HILLS,
        Biomes.SMALLER_EXTREME_HILLS,
        Biomes.JUNGLE,
        Biomes.JUNGLE_HILLS,
        Biomes.JUNGLE_EDGE,
        Biomes.DEEP_OCEAN,
        Biomes.STONE_BEACH,
        Biomes.COLD_BEACH,
        Biomes.BIRCH_FOREST,
        Biomes.BIRCH_FOREST_HILLS,
        Biomes.ROOFED_FOREST,
        Biomes.TAIGA_COLD,
        Biomes.TAIGA_COLD_HILLS,
        Biomes.REDWOOD_TAIGA,
        Biomes.REDWOOD_TAIGA_HILLS,
        Biomes.EXTREME_HILLS_WITH_TREES,
        Biomes.SAVANNA,
        Biomes.SAVANNA_ROCK,
        Biomes.MESA,
        Biomes.MESA_ROCK,
        Biomes.MESA_CLEAR_ROCK,
        Biomes.WARM_OCEAN,
        Biomes.LUKEWARM_OCEAN,
        Biomes.COLD_OCEAN,
        Biomes.DEEP_WARM_OCEAN,
        Biomes.DEEP_LUKEWARM_OCEAN,
        Biomes.DEEP_COLD_OCEAN,
        Biomes.DEEP_FROZEN_OCEAN,
        Biomes.MUTATED_PLAINS,
        Biomes.MUTATED_DESERT,
        Biomes.MUTATED_EXTREME_HILLS,
        Biomes.MUTATED_FOREST,
        Biomes.MUTATED_TAIGA,
        Biomes.MUTATED_SWAMPLAND,
        Biomes.MUTATED_ICE_FLATS,
        Biomes.MUTATED_JUNGLE,
        Biomes.MUTATED_JUNGLE_EDGE,
        Biomes.MUTATED_BIRCH_FOREST,
        Biomes.MUTATED_BIRCH_FOREST_HILLS,
        Biomes.MUTATED_ROOFED_FOREST,
        Biomes.MUTATED_TAIGA_COLD,
        Biomes.MUTATED_REDWOOD_TAIGA,
        Biomes.MUTATED_REDWOOD_TAIGA_HILLS,
        Biomes.MUTATED_EXTREME_HILLS_WITH_TREES,
        Biomes.MUTATED_SAVANNA,
        Biomes.MUTATED_SAVANNA_ROCK,
        Biomes.MUTATED_MESA,
        Biomes.MUTATED_MESA_ROCK,
        Biomes.MUTATED_MESA_CLEAR_ROCK
    };

    public OverworldBiomeSource(LayeredBiomeSourceSettings layeredBiomeSourceSettings) {
        WorldData worldData = layeredBiomeSourceSettings.getWorldData();
        OverworldGeneratorSettings overworldGeneratorSettings = layeredBiomeSourceSettings.getGeneratorOptions();
        Layer[] layers = Layers.init(worldData.getSeed(), worldData.getGeneratorType(), overworldGeneratorSettings);
        this.noiseBiomes = layers[0];
        this.biomes = layers[1];
    }

    @Nullable
    @Override
    public Biome getBiome(BlockPos blockPos, @Nullable Biome biome) {
        return this.cache.getBiome(blockPos.getX(), blockPos.getZ(), biome);
    }

    @Override
    public Biome[] getNoiseBiomes(int i, int j, int k, int l) {
        return this.noiseBiomes.getArea(i, j, k, l, Biomes.DEFAULT);
    }

    @Override
    public Biome[] getBiomes(int i, int j, int k, int l, boolean bl) {
        return bl && k == 16 && l == 16 && (i & 15) == 0 && (j & 15) == 0 ? this.cache.getBiomes(i, j) : this.biomes.getArea(i, j, k, l, Biomes.DEFAULT);
    }

    @Override
    public Set<Biome> getBiomesWithin(int i, int j, int k) {
        int l = i - k >> 2;
        int m = j - k >> 2;
        int n = i + k >> 2;
        int o = j + k >> 2;
        int p = n - l + 1;
        int q = o - m + 1;
        Set<Biome> set = Sets.newHashSet();
        Collections.addAll(set, this.noiseBiomes.getArea(l, m, p, q, null));
        return set;
    }

    @Nullable
    @Override
    public BlockPos findBiome(int i, int j, int k, List<Biome> list, Random random) {
        int l = i - k >> 2;
        int m = j - k >> 2;
        int n = i + k >> 2;
        int o = j + k >> 2;
        int p = n - l + 1;
        int q = o - m + 1;
        Biome[] biomes = this.noiseBiomes.getArea(l, m, p, q, null);
        BlockPos blockPos = null;
        int r = 0;

        for (int s = 0; s < p * q; s++) {
            int t = l + s % p << 2;
            int u = m + s / p << 2;
            if (list.contains(biomes[s])) {
                if (blockPos == null || random.nextInt(r + 1) == 0) {
                    blockPos = new BlockPos(t, 0, u);
                }

                r++;
            }
        }

        return blockPos;
    }

    @Override
    public boolean canGenerateStructure(StructureFeature<?> structureFeature) {
        return this.allowedStructures.computeIfAbsent(structureFeature, structureFeaturex -> {
            for (Biome biome : this.possibleBiomes) {
                if (biome.hasStructure(structureFeaturex)) {
                    return true;
                }
            }

            return false;
        });
    }

    @Override
    public Set<BlockState> getSurfaceBlocks() {
        if (this.surfaceBlocks.isEmpty()) {
            for (Biome biome : this.possibleBiomes) {
                this.surfaceBlocks.add(biome.getSurfaceBuilderConfig().getTopMaterial());
            }
        }

        return this.surfaceBlocks;
    }

    @Override
    public void tick() {
        this.cache.tick();
    }
}

