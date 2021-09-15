package net.minecraft.client.world;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.ToIntFunction;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4700$class_6598;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;

@Environment(EnvType.CLIENT)
public class BiomeColorCache {
    private static final int field_32164 = 256;
    private final ThreadLocal<BiomeColorCache.Last> last = ThreadLocal.withInitial(BiomeColorCache.Last::new);
    private final Long2ObjectLinkedOpenHashMap<class_4700$class_6598> colors = new Long2ObjectLinkedOpenHashMap<>(256, 0.25F);
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private final ToIntFunction<BlockPos> field_34795;

    public BiomeColorCache(ToIntFunction<BlockPos> toIntFunction) {
        this.field_34795 = toIntFunction;
    }

    public int getBiomeColor(BlockPos pos) {
        int i = ChunkSectionPos.getSectionCoord(pos.getX());
        int j = ChunkSectionPos.getSectionCoord(pos.getZ());
        BiomeColorCache.Last last = this.last.get();
        if (last.x != i || last.z != j || last.colors == null) {
            last.x = i;
            last.z = j;
            last.colors = this.getColorArray(i, j);
        }

        int[] is = last.colors.method_38528(pos.getY());
        int k = pos.getX() & 15;
        int l = pos.getZ() & 15;
        int m = l << 4 | k;
        int n = is[m];
        if (n != -1) {
            return n;
        }

        int o = this.field_34795.applyAsInt(pos);
        is[m] = o;
        return o;
    }

    public void reset(int chunkX, int chunkZ) {
        try {
            this.lock.writeLock().lock();

            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    long l = ChunkPos.toLong(chunkX + i, chunkZ + j);
                    this.colors.remove(l);
                }
            }
        } finally {
            this.lock.writeLock().unlock();
        }
    }

    public void reset() {
        try {
            this.lock.writeLock().lock();
            this.colors.clear();
        } finally {
            this.lock.writeLock().unlock();
        }
    }

    private class_4700$class_6598 getColorArray(int chunkX, int chunkZ) {
        long l = ChunkPos.toLong(chunkX, chunkZ);
        this.lock.readLock().lock();

        try {
            class_4700$class_6598 lvt5 = this.colors.get(l);
            if (lvt5 != null) {
                return lvt5;
            }
        } finally {
            this.lock.readLock().unlock();
        }

        this.lock.writeLock().lock();

        try {
            class_4700$class_6598 lvt5 = this.colors.get(l);
            if (lvt5 != null) {
                return lvt5;
            }

            class_4700$class_6598 lvt6 = new class_4700$class_6598();
            if (this.colors.size() >= 256) {
                this.colors.removeFirst();
            }

            this.colors.put(l, lvt6);
            return lvt6;
        } finally {
            this.lock.writeLock().unlock();
        }
    }

    @Environment(EnvType.CLIENT)
    static class Last {
        public int x = Integer.MIN_VALUE;
        public int z = Integer.MIN_VALUE;
        @Nullable
        class_4700$class_6598 colors;

        private Last() {
        }
    }
}

