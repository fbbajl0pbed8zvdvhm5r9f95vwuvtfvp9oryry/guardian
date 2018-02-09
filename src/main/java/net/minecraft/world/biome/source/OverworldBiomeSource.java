package net.minecraft.world.biome.source;

import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldData;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeCache;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.layer.Layer;
import net.minecraft.world.biome.layer.Layers;
import net.minecraft.world.gen.chunk.settings.OverworldGeneratorSettings;

public class OverworldBiomeSource extends BiomeSource {
    private final OverworldGeneratorSettings settings;
    private final BiomeCache cache = new BiomeCache(this);
    private final Layer noiseBiomes;
    private final Layer biomes;

    public OverworldBiomeSource(WorldData worldData, OverworldGeneratorSettings overworldGeneratorSettings) {
        this.settings = overworldGeneratorSettings;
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
    public void tick() {
        this.cache.tick();
    }
}

