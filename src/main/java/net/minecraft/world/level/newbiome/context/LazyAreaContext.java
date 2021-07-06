package net.minecraft.world.level.newbiome.context;

import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import net.minecraft.util.LinearCongruentialGenerator;
import net.minecraft.world.level.levelgen.SimpleRandomSource;
import net.minecraft.world.level.levelgen.synth.ImprovedNoise;
import net.minecraft.world.level.newbiome.area.LazyArea;
import net.minecraft.world.level.newbiome.layer.traits.PixelTransformer;

public class LazyAreaContext implements BigContext<LazyArea> {
    private static final int MAX_CACHE = 1024;
    private final Long2IntLinkedOpenHashMap cache;
    private final int maxCache;
    private final ImprovedNoise biomeNoise;
    private final long seed;
    private long rval;

    public LazyAreaContext(int maxCache, long seed, long seedModifier) {
        this.seed = mixSeed(seed, seedModifier);
        this.biomeNoise = new ImprovedNoise(new SimpleRandomSource(seed));
        this.cache = new Long2IntLinkedOpenHashMap(16, 0.25F);
        this.cache.defaultReturnValue(Integer.MIN_VALUE);
        this.maxCache = maxCache;
    }

    public LazyArea createResult(PixelTransformer pixelTransformer) {
        return new LazyArea(this.cache, this.maxCache, pixelTransformer);
    }

    public LazyArea createResult(PixelTransformer pixelTransformer, LazyArea area) {
        return new LazyArea(this.cache, Math.min(1024, area.getMaxCache() * 4), pixelTransformer);
    }

    public LazyArea createResult(PixelTransformer transformer, LazyArea firstArea, LazyArea secondArea) {
        return new LazyArea(this.cache, Math.min(1024, Math.max(firstArea.getMaxCache(), secondArea.getMaxCache()) * 4), transformer);
    }

    @Override
    public void initRandom(long x, long z) {
        long l = this.seed;
        l = LinearCongruentialGenerator.next(l, x);
        l = LinearCongruentialGenerator.next(l, z);
        l = LinearCongruentialGenerator.next(l, x);
        l = LinearCongruentialGenerator.next(l, z);
        this.rval = l;
    }

    @Override
    public int nextRandom(int bound) {
        int i = Math.floorMod(this.rval >> 24, bound);
        this.rval = LinearCongruentialGenerator.next(this.rval, this.seed);
        return i;
    }

    @Override
    public ImprovedNoise getBiomeNoise() {
        return this.biomeNoise;
    }

    private static long mixSeed(long left, long right) {
        long l = right;
        l = LinearCongruentialGenerator.next(l, right);
        l = LinearCongruentialGenerator.next(l, right);
        l = LinearCongruentialGenerator.next(l, right);
        long m = left;
        m = LinearCongruentialGenerator.next(m, l);
        m = LinearCongruentialGenerator.next(m, l);
        return LinearCongruentialGenerator.next(m, l);
    }
}

