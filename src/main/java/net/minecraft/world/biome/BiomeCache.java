package net.minecraft.world.biome;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import java.util.concurrent.TimeUnit;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.biome.source.BiomeSource;

public class BiomeCache {
    private final BiomeSource source;
    private final LoadingCache<ChunkPos, BiomeCache.Entry> entries = CacheBuilder.newBuilder()
        .expireAfterAccess(30000L, TimeUnit.MILLISECONDS)
        .build(new CacheLoader<ChunkPos, BiomeCache.Entry>() {
            public BiomeCache.Entry load(ChunkPos chunkPos) throws Exception {
                return BiomeCache.this.new Entry(chunkPos.x, chunkPos.z);
            }
        });

    public BiomeCache(BiomeSource biomeSource) {
        this.source = biomeSource;
    }

    public BiomeCache.Entry getEntry(int i, int j) {
        i >>= 4;
        j >>= 4;
        return this.entries.getUnchecked(new ChunkPos(i, j));
    }

    public Biome getBiome(int i, int j, Biome biome) {
        Biome biome2 = this.getEntry(i, j).getBiome(i, j);
        return biome2 == null ? biome : biome2;
    }

    public void tick() {
    }

    public Biome[] getBiomes(int i, int j) {
        return this.getEntry(i, j).biomes;
    }

    public class Entry {
        private final Biome[] biomes;
        private final int chunkX;
        private final int chunkZ;

        public Entry(int i, int j) {
            this.chunkX = i;
            this.chunkZ = j;
            this.biomes = BiomeCache.this.source.getBiomes(i << 4, j << 4, 16, 16, false);
        }

        public Biome getBiome(int i, int j) {
            return this.biomes[i & 15 | (j & 15) << 4];
        }
    }
}

