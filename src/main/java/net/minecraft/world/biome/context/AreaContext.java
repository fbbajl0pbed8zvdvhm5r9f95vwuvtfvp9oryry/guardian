package net.minecraft.world.biome.context;

import java.util.Random;
import net.minecraft.world.biome.area.Area;
import net.minecraft.world.gen.noise.ImprovedNoise;

public abstract class AreaContext<R extends Area> implements BigContext<R> {
    private long seed;
    private long rval;
    protected long seedMixup;
    protected ImprovedNoise biomeNoise;

    public AreaContext(long l) {
        this.seedMixup = l;
        this.seedMixup = this.seedMixup * (this.seedMixup * 6364136223846793005L + 1442695040888963407L);
        this.seedMixup += l;
        this.seedMixup = this.seedMixup * (this.seedMixup * 6364136223846793005L + 1442695040888963407L);
        this.seedMixup += l;
        this.seedMixup = this.seedMixup * (this.seedMixup * 6364136223846793005L + 1442695040888963407L);
        this.seedMixup += l;
    }

    public void init(long l) {
        this.seed = l;
        this.seed = this.seed * (this.seed * 6364136223846793005L + 1442695040888963407L);
        this.seed = this.seed + this.seedMixup;
        this.seed = this.seed * (this.seed * 6364136223846793005L + 1442695040888963407L);
        this.seed = this.seed + this.seedMixup;
        this.seed = this.seed * (this.seed * 6364136223846793005L + 1442695040888963407L);
        this.seed = this.seed + this.seedMixup;
        this.biomeNoise = new ImprovedNoise(new Random(l));
    }

    @Override
    public void initRandom(long l, long m) {
        this.rval = this.seed;
        this.rval = this.rval * (this.rval * 6364136223846793005L + 1442695040888963407L);
        this.rval += l;
        this.rval = this.rval * (this.rval * 6364136223846793005L + 1442695040888963407L);
        this.rval += m;
        this.rval = this.rval * (this.rval * 6364136223846793005L + 1442695040888963407L);
        this.rval += l;
        this.rval = this.rval * (this.rval * 6364136223846793005L + 1442695040888963407L);
        this.rval += m;
    }

    @Override
    public int nextInt(int i) {
        int j = (int)((this.rval >> 24) % i);
        if (j < 0) {
            j += i;
        }

        this.rval = this.rval * (this.rval * 6364136223846793005L + 1442695040888963407L);
        this.rval = this.rval + this.seed;
        return j;
    }

    @Override
    public int pickInt(int... is) {
        return is[this.nextInt(is.length)];
    }

    @Override
    public ImprovedNoise getBiomeNoise() {
        return this.biomeNoise;
    }
}

