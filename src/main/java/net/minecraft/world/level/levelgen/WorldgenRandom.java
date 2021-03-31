package net.minecraft.world.level.levelgen;

import java.util.Random;

public class WorldgenRandom extends Random implements RandomSource {
    private int count;

    public WorldgenRandom() {
    }

    public WorldgenRandom(long l) {
        super(l);
    }

    public int getCount() {
        return this.count;
    }

    @Override
    public int next(int i) {
        this.count++;
        return super.next(i);
    }

    public long setBaseChunkSeed(int i, int j) {
        long l = i * 341873128712L + j * 132897987541L;
        this.setSeed(l);
        return l;
    }

    public long setDecorationSeed(long l, int i, int j) {
        this.setSeed(l);
        long m = this.nextLong() | 1L;
        long n = this.nextLong() | 1L;
        long o = i * m + j * n ^ l;
        this.setSeed(o);
        return o;
    }

    public long setFeatureSeed(long l, int i, int j) {
        long m = l + i + 10000 * j;
        this.setSeed(m);
        return m;
    }

    public long setLargeFeatureSeed(long l, int i, int j) {
        this.setSeed(l);
        long m = this.nextLong();
        long n = this.nextLong();
        long o = i * m ^ j * n ^ l;
        this.setSeed(o);
        return o;
    }

    public long setBaseStoneSeed(long l, int i, int j, int k) {
        this.setSeed(l);
        long m = this.nextLong();
        long n = this.nextLong();
        long o = this.nextLong();
        long p = i * m ^ j * n ^ k * o ^ l;
        this.setSeed(p);
        return p;
    }

    public long setLargeFeatureWithSalt(long l, int i, int j, int k) {
        long m = i * 341873128712L + j * 132897987541L + l + k;
        this.setSeed(m);
        return m;
    }

    public static Random seedSlimeChunk(int i, int j, long l, long m) {
        return new Random(l + i * i * 4987142 + i * 5947611 + j * j * 4392871L + j * 389711 ^ m);
    }
}

