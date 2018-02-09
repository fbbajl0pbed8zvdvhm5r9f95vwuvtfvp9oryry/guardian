package net.minecraft.world.biome.area;

import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import net.minecraft.world.biome.layer.traits.PixelTransformer;

public final class LazyArea implements Area {
    private final PixelTransformer transformer;
    private final Long2IntLinkedOpenHashMap cache;
    private final int maxCache;
    private final ParentArea parent;

    public LazyArea(Long2IntLinkedOpenHashMap long2IntLinkedOpenHashMap, int i, ParentArea parentArea, PixelTransformer pixelTransformer) {
        this.cache = long2IntLinkedOpenHashMap;
        this.maxCache = i;
        this.parent = parentArea;
        this.transformer = pixelTransformer;
    }

    @Override
    public int get(int i, int j) {
        long l = this.asLong(i, j);
        synchronized (this.cache) {
            int k = this.cache.get(l);
            if (k != Integer.MIN_VALUE) {
                return k;
            }

            int m = this.transformer.apply(i, j);
            this.cache.put(l, m);
            if (this.cache.size() > this.maxCache) {
                for (int n = 0; n < this.maxCache / 16; n++) {
                    this.cache.removeFirstInt();
                }
            }

            return m;
        }
    }

    private long asLong(int i, int j) {
        long l = 1L;
        l <<= 26;
        l |= i + this.parent.getX() & 67108863L;
        l <<= 26;
        return l | j + this.parent.getZ() & 67108863L;
    }

    public int getMaxCache() {
        return this.maxCache;
    }
}

