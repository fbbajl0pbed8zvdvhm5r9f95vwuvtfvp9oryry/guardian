package net.minecraft.client.color.block;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.util.Arrays;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.IntSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

@Environment(EnvType.CLIENT)
public class BlockTintCache {
    private final ThreadLocal<BlockTintCache.LatestCacheInfo> latestChunkOnThread = ThreadLocal.withInitial(() -> new BlockTintCache.LatestCacheInfo());
    private final Long2ObjectLinkedOpenHashMap<int[]> cache = new Long2ObjectLinkedOpenHashMap<>(256, 0.25F);
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public int getColor(BlockPos blockPos, IntSupplier colorSupplier) {
        int i = blockPos.getX() >> 4;
        int j = blockPos.getZ() >> 4;
        BlockTintCache.LatestCacheInfo latestCacheInfo = this.latestChunkOnThread.get();
        if (latestCacheInfo.x != i || latestCacheInfo.z != j) {
            latestCacheInfo.x = i;
            latestCacheInfo.z = j;
            latestCacheInfo.cache = this.findOrCreateChunkCache(i, j);
        }

        int k = blockPos.getX() & 15;
        int l = blockPos.getZ() & 15;
        int m = l << 4 | k;
        int n = latestCacheInfo.cache[m];
        if (n != -1) {
            return n;
        }

        int o = colorSupplier.getAsInt();
        latestCacheInfo.cache[m] = o;
        return o;
    }

    public void invalidateForChunk(int chunkX, int chunkZ) {
        try {
            this.lock.writeLock().lock();

            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    long l = ChunkPos.asLong(chunkX + i, chunkZ + j);
                    this.cache.remove(l);
                }
            }
        } finally {
            this.lock.writeLock().unlock();
        }
    }

    public void invalidateAll() {
        try {
            this.lock.writeLock().lock();
            this.cache.clear();
        } finally {
            this.lock.writeLock().unlock();
        }
    }

    private int[] findOrCreateChunkCache(int chunkX, int chunkZ) {
        long l = ChunkPos.asLong(chunkX, chunkZ);
        this.lock.readLock().lock();

        int[] is;
        try {
            is = this.cache.get(l);
        } finally {
            this.lock.readLock().unlock();
        }

        if (is != null) {
            return is;
        }

        int[] ks = new int[256];
        Arrays.fill(ks, -1);

        try {
            this.lock.writeLock().lock();
            if (this.cache.size() >= 256) {
                this.cache.removeFirst();
            }

            this.cache.put(l, ks);
        } finally {
            this.lock.writeLock().unlock();
        }

        return ks;
    }

    @Environment(EnvType.CLIENT)
    static class LatestCacheInfo {
        public int x = Integer.MIN_VALUE;
        public int z = Integer.MIN_VALUE;
        public int[] cache;

        private LatestCacheInfo() {
        }
    }
}

