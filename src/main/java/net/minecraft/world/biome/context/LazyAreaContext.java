package net.minecraft.world.biome.context;

import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import java.util.Random;
import net.minecraft.unmapped.C_5077341;
import net.minecraft.world.biome.area.LazyArea;
import net.minecraft.world.biome.layer.traits.PixelTransformer;

public class LazyAreaContext implements BigContext<LazyArea> {
    private final Long2IntLinkedOpenHashMap cache;
    private final int maxCache;
    protected long f_3954112;
    protected C_5077341 f_3932039;
    private long f_1909944;
    private long f_0691639;

    public LazyAreaContext(int i, long l, long m) {
        this.f_3954112 = m;
        this.f_3954112 = this.f_3954112 * (this.f_3954112 * 6364136223846793005L + 1442695040888963407L);
        this.f_3954112 += m;
        this.f_3954112 = this.f_3954112 * (this.f_3954112 * 6364136223846793005L + 1442695040888963407L);
        this.f_3954112 += m;
        this.f_3954112 = this.f_3954112 * (this.f_3954112 * 6364136223846793005L + 1442695040888963407L);
        this.f_3954112 += m;
        this.cache = new Long2IntLinkedOpenHashMap(16, 0.25F);
        this.cache.defaultReturnValue(Integer.MIN_VALUE);
        this.maxCache = i;
        this.m_6324400(l);
    }

    public LazyArea createResult(PixelTransformer pixelTransformer) {
        return new LazyArea(this.cache, this.maxCache, pixelTransformer);
    }

    public LazyArea createResult(PixelTransformer pixelTransformer, LazyArea lazyArea) {
        return new LazyArea(this.cache, Math.min(1024, lazyArea.getMaxCache() * 4), pixelTransformer);
    }

    public LazyArea createResult(PixelTransformer pixelTransformer, LazyArea lazyArea, LazyArea lazyArea2) {
        return new LazyArea(this.cache, Math.min(1024, Math.max(lazyArea.getMaxCache(), lazyArea2.getMaxCache()) * 4), pixelTransformer);
    }

    public void m_6324400(long l) {
        this.f_1909944 = l;
        this.f_1909944 = this.f_1909944 * (this.f_1909944 * 6364136223846793005L + 1442695040888963407L);
        this.f_1909944 = this.f_1909944 + this.f_3954112;
        this.f_1909944 = this.f_1909944 * (this.f_1909944 * 6364136223846793005L + 1442695040888963407L);
        this.f_1909944 = this.f_1909944 + this.f_3954112;
        this.f_1909944 = this.f_1909944 * (this.f_1909944 * 6364136223846793005L + 1442695040888963407L);
        this.f_1909944 = this.f_1909944 + this.f_3954112;
        this.f_3932039 = new C_5077341(new Random(l));
    }

    @Override
    public void initRandom(long l, long m) {
        this.f_0691639 = this.f_1909944;
        this.f_0691639 = this.f_0691639 * (this.f_0691639 * 6364136223846793005L + 1442695040888963407L);
        this.f_0691639 += l;
        this.f_0691639 = this.f_0691639 * (this.f_0691639 * 6364136223846793005L + 1442695040888963407L);
        this.f_0691639 += m;
        this.f_0691639 = this.f_0691639 * (this.f_0691639 * 6364136223846793005L + 1442695040888963407L);
        this.f_0691639 += l;
        this.f_0691639 = this.f_0691639 * (this.f_0691639 * 6364136223846793005L + 1442695040888963407L);
        this.f_0691639 += m;
    }

    @Override
    public int nextInt(int i) {
        int j = (int)((this.f_0691639 >> 24) % i);
        if (j < 0) {
            j += i;
        }

        this.f_0691639 = this.f_0691639 * (this.f_0691639 * 6364136223846793005L + 1442695040888963407L);
        this.f_0691639 = this.f_0691639 + this.f_1909944;
        return j;
    }

    @Override
    public C_5077341 getBiomeNoise() {
        return this.f_3932039;
    }
}

