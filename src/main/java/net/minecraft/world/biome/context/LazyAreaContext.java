package net.minecraft.world.biome.context;

import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import net.minecraft.world.biome.area.LazyArea;
import net.minecraft.world.biome.area.ParentArea;
import net.minecraft.world.biome.layer.traits.PixelTransformer;

public class LazyAreaContext extends AreaContext<LazyArea> {
    private final Long2IntLinkedOpenHashMap cache = new Long2IntLinkedOpenHashMap(16, 0.25F);
    private final int maxCache;
    private final int f_08402819;

    public LazyAreaContext(int i, int j, long l, long m) {
        super(m);
        this.cache.defaultReturnValue(Integer.MIN_VALUE);
        this.maxCache = i;
        this.f_08402819 = j;
        this.init(l);
    }

    public LazyArea createResult(ParentArea parentArea, PixelTransformer pixelTransformer) {
        return new LazyArea(this.cache, this.maxCache, parentArea, pixelTransformer);
    }

    public LazyArea createResult(ParentArea parentArea, PixelTransformer pixelTransformer, LazyArea lazyArea) {
        return new LazyArea(this.cache, Math.min(256, lazyArea.getMaxCache() * 4), parentArea, pixelTransformer);
    }

    public LazyArea createResult(ParentArea parentArea, PixelTransformer pixelTransformer, LazyArea lazyArea, LazyArea lazyArea2) {
        return new LazyArea(this.cache, Math.min(256, Math.max(lazyArea.getMaxCache(), lazyArea2.getMaxCache()) * 4), parentArea, pixelTransformer);
    }
}

