package net.minecraft.world.gen;

import java.util.Random;

public class ChunkRandom extends Random {
    private int sampleCount;

    public ChunkRandom() {
    }

    public ChunkRandom(long seed) {
        super(seed);
    }

    public void consume(int count) {
        for (int i = 0; i < count; i++) {
            this.next(1);
        }
    }

    @Override
    protected int next(int bound) {
        this.sampleCount++;
        return super.next(bound);
    }

    public long setSeed(int x, int z) {
        long l = x * 341873128712L + z * 132897987541L;
        this.setSeed(l);
        return l;
    }

    public long setSeed(long worldSeed, int x, int z) {
        this.setSeed(worldSeed);
        long l = this.nextLong() | 1L;
        long m = this.nextLong() | 1L;
        long n = x * l + z * m ^ worldSeed;
        this.setSeed(n);
        return n;
    }

    public long setFeatureSeed(long worldSeed, int index, int step) {
        long l = worldSeed + index + 10000 * step;
        this.setSeed(l);
        return l;
    }

    public long setStructureSeed(long worldSeed, int x, int z) {
        this.setSeed(worldSeed);
        long l = this.nextLong();
        long m = this.nextLong();
        long n = x * l ^ z * m ^ worldSeed;
        this.setSeed(n);
        return n;
    }

    public long setStructureSeed(long worldSeed, int x, int z, int seedModifier) {
        long l = x * 341873128712L + z * 132897987541L + worldSeed + seedModifier;
        this.setSeed(l);
        return l;
    }

    public static Random create(int x, int z, long worldSeed, long localSeed) {
        return new Random(worldSeed + x * x * 4987142 + x * 5947611 + z * z * 4392871L + z * 389711 ^ localSeed);
    }
}

