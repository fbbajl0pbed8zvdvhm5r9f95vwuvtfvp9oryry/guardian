package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Long2ObjectHashMap;
import net.minecraft.world.biome.source.BiomeSource;

public class BiomeCache {
    private final BiomeSource source;
    private long timeOfLastCleanUp;
    private Long2ObjectHashMap entriesByChunkPos = new Long2ObjectHashMap();
    private List entries = Lists.newArrayList();

    public BiomeCache(BiomeSource var1) {
        this.source = var1;
    }

    public BiomeCache__Entry getEntry(int var1, int var2) {
        var1 >>= 4;
        var2 >>= 4;
        long var3 = var1 & 4294967295L | (var2 & 4294967295L) << 32;
        BiomeCache__Entry var5 = (BiomeCache__Entry)this.entriesByChunkPos.get(var3);
        if (var5 == null) {
            var5 = new BiomeCache__Entry(this, var1, var2);
            this.entriesByChunkPos.put(var3, var5);
            this.entries.add(var5);
        }

        var5.timeOfCreation = MinecraftServer.getTimeMillis();
        return var5;
    }

    public Biome getBiome(int var1, int var2, Biome var3) {
        Biome var4 = this.getEntry(var1, var2).getBiome(var1, var2);
        return var4 == null ? var3 : var4;
    }

    public void tick() {
        long var1 = MinecraftServer.getTimeMillis();
        long var3 = var1 - this.timeOfLastCleanUp;
        if (var3 > 7500L || var3 < 0L) {
            this.timeOfLastCleanUp = var1;

            for (int var5 = 0; var5 < this.entries.size(); var5++) {
                BiomeCache__Entry var6 = (BiomeCache__Entry)this.entries.get(var5);
                long var7 = var1 - var6.timeOfCreation;
                if (var7 > 30000L || var7 < 0L) {
                    this.entries.remove(var5--);
                    long var9 = var6.chunkX & 4294967295L | (var6.chunkZ & 4294967295L) << 32;
                    this.entriesByChunkPos.remove(var9);
                }
            }
        }
    }

    public Biome[] getBiomes(int var1, int var2) {
        return this.getEntry(var1, var2).biomes;
    }
}

