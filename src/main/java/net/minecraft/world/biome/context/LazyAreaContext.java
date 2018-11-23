package net.minecraft.world.biome.context;

import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import java.util.Random;
import net.minecraft.unmapped.C_44925771;
import net.minecraft.world.biome.area.LazyArea;
import net.minecraft.world.biome.layer.traits.PixelTransformer;

public class LazyAreaContext implements BigContext<LazyArea> {
    private final Long2IntLinkedOpenHashMap cache;
    private final int maxCache;
    protected long f_75200467;
    protected C_44925771 f_33527675;
    private long f_38273642;
    private long f_44290767;

    public LazyAreaContext(int i, long l, long m) {
        this.f_75200467 = m;
        this.f_75200467 = this.f_75200467 * (this.f_75200467 * 6364136223846793005L + 1442695040888963407L);
        this.f_75200467 += m;
        this.f_75200467 = this.f_75200467 * (this.f_75200467 * 6364136223846793005L + 1442695040888963407L);
        this.f_75200467 += m;
        this.f_75200467 = this.f_75200467 * (this.f_75200467 * 6364136223846793005L + 1442695040888963407L);
        this.f_75200467 += m;
        this.cache = new Long2IntLinkedOpenHashMap(16, 0.25F);
        this.cache.defaultReturnValue(Integer.MIN_VALUE);
        this.maxCache = i;
        this.m_54719959(l);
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

    public void m_54719959(long l) {
        this.f_38273642 = l;
        this.f_38273642 = this.f_38273642 * (this.f_38273642 * 6364136223846793005L + 1442695040888963407L);
        this.f_38273642 = this.f_38273642 + this.f_75200467;
        this.f_38273642 = this.f_38273642 * (this.f_38273642 * 6364136223846793005L + 1442695040888963407L);
        this.f_38273642 = this.f_38273642 + this.f_75200467;
        this.f_38273642 = this.f_38273642 * (this.f_38273642 * 6364136223846793005L + 1442695040888963407L);
        this.f_38273642 = this.f_38273642 + this.f_75200467;
        this.f_33527675 = new C_44925771(new Random(l));
    }

    @Override
    public void initRandom(long l, long m) {
        this.f_44290767 = this.f_38273642;
        this.f_44290767 = this.f_44290767 * (this.f_44290767 * 6364136223846793005L + 1442695040888963407L);
        this.f_44290767 += l;
        this.f_44290767 = this.f_44290767 * (this.f_44290767 * 6364136223846793005L + 1442695040888963407L);
        this.f_44290767 += m;
        this.f_44290767 = this.f_44290767 * (this.f_44290767 * 6364136223846793005L + 1442695040888963407L);
        this.f_44290767 += l;
        this.f_44290767 = this.f_44290767 * (this.f_44290767 * 6364136223846793005L + 1442695040888963407L);
        this.f_44290767 += m;
    }

    @Override
    public int nextInt(int i) {
        int j = (int)((this.f_44290767 >> 24) % i);
        if (j < 0) {
            j += i;
        }

        this.f_44290767 = this.f_44290767 * (this.f_44290767 * 6364136223846793005L + 1442695040888963407L);
        this.f_44290767 = this.f_44290767 + this.f_38273642;
        return j;
    }

    @Override
    public C_44925771 getBiomeNoise() {
        return this.f_33527675;
    }
}

