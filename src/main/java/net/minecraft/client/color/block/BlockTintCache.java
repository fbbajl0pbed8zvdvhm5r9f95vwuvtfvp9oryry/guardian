package net.minecraft.client.color.block;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.util.Arrays;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.IntSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;

@Environment(EnvType.CLIENT)
public class BlockTintCache {
    private static final int MAX_CACHE_ENTRIES = 256;
    private final ThreadLocal<LatestCacheInfo> latestChunkOnThread = ThreadLocal.withInitial(() -> {
        return new LatestCacheInfo();
    });
    private final Long2ObjectLinkedOpenHashMap<int[]> cache = new Long2ObjectLinkedOpenHashMap(256, 0.25F);
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public int getColor(BlockPos blockPos, IntSupplier intSupplier) {
        int i = SectionPos.blockToSectionCoord(blockPos.getX());
        int j = SectionPos.blockToSectionCoord(blockPos.getZ());
        LatestCacheInfo latestCacheInfo = (LatestCacheInfo)this.latestChunkOnThread.get();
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
        } else {
            int o = intSupplier.getAsInt();
            latestCacheInfo.cache[m] = o;
            return o;
        }
    }

    public void invalidateForChunk(int i, int j) {
        try {
            this.lock.writeLock().lock();

            for(int k = -1; k <= 1; ++k) {
                for(int l = -1; l <= 1; ++l) {
                    long m = ChunkPos.asLong(i + k, j + l);
                    this.cache.remove(m);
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

    private int[] findOrCreateChunkCache(int i, int j) {
        long l = ChunkPos.asLong(i, j);
        this.lock.readLock().lock();

        int[] js;
        try {
            js = (int[])this.cache.get(l);
        } finally {
            this.lock.readLock().unlock();
        }

        if (js != null) {
            return js;
        } else {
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
    }

    @Environment(EnvType.CLIENT)
    static class LatestCacheInfo {
        public int x;
        public int z;
        public int[] cache;

        private LatestCacheInfo() {
            this.x = Integer.MIN_VALUE;
            this.z = Integer.MIN_VALUE;
        }
    }
}

