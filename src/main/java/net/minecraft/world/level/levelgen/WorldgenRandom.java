package net.minecraft.world.level.levelgen;

import java.util.Random;

public class WorldgenRandom extends Random implements RandomSource {
    private int count;

    public WorldgenRandom() {
    }

    public WorldgenRandom(long seed) {
        super(seed);
    }

    public int getCount() {
        return this.count;
    }

    @Override
    public int next(int i) {
        this.count++;
        return super.next(i);
    }

    public long setBaseChunkSeed(int x, int z) {
        long l = x * 341873128712L + z * 132897987541L;
        this.setSeed(l);
        return l;
    }

    public long setDecorationSeed(long baseSeed, int x, int z) {
        this.setSeed(baseSeed);
        long l = this.nextLong() | 1L;
        long m = this.nextLong() | 1L;
        long n = x * l + z * m ^ baseSeed;
        this.setSeed(n);
        return n;
    }

    public long setFeatureSeed(long baseSeed, int x, int z) {
        long l = baseSeed + x + 10000 * z;
        this.setSeed(l);
        return l;
    }

    public long setLargeFeatureSeed(long seed, int x, int z) {
        this.setSeed(seed);
        long l = this.nextLong();
        long m = this.nextLong();
        long n = x * l ^ z * m ^ seed;
        this.setSeed(n);
        return n;
    }

    public long setBaseStoneSeed(long seed, int x, int y, int z) {
        this.setSeed(seed);
        long l = this.nextLong();
        long m = this.nextLong();
        long n = this.nextLong();
        long o = x * l ^ y * m ^ z * n ^ seed;
        this.setSeed(o);
        return o;
    }

    public long setLargeFeatureWithSalt(long baseSeed, int x, int z, int modifier) {
        long l = x * 341873128712L + z * 132897987541L + baseSeed + modifier;
        this.setSeed(l);
        return l;
    }

    public static Random seedSlimeChunk(int chunkX, int chunkZ, long seed, long l) {
        return new Random(seed + chunkX * chunkX * 4987142 + chunkX * 5947611 + chunkZ * chunkZ * 4392871L + chunkZ * 389711 ^ l);
    }
}

