package net.minecraft.world.level.newbiome.area;

import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.newbiome.layer.traits.PixelTransformer;

public final class LazyArea implements Area {
    private final PixelTransformer transformer;
    private final Long2IntLinkedOpenHashMap cache;
    private final int maxCache;

    public LazyArea(Long2IntLinkedOpenHashMap long2IntLinkedOpenHashMap, int i, PixelTransformer pixelTransformer) {
        this.cache = long2IntLinkedOpenHashMap;
        this.maxCache = i;
        this.transformer = pixelTransformer;
    }

    @Override
    public int get(int x, int z) {
        long l = ChunkPos.asLong(x, z);
        synchronized (this.cache) {
            int i = this.cache.get(l);
            if (i != Integer.MIN_VALUE) {
                return i;
            }

            int j = this.transformer.apply(x, z);
            this.cache.put(l, j);
            if (this.cache.size() > this.maxCache) {
                for (int k = 0; k < this.maxCache / 16; k++) {
                    this.cache.removeFirstInt();
                }
            }

            return j;
        }
    }

    public int getMaxCache() {
        return this.maxCache;
    }
}

