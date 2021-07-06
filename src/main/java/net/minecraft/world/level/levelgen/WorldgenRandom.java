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
    public int next(int bits) {
        this.count++;
        return super.next(bits);
    }

    /**
     * Seeds the current random for surface building and bedrock placement. Notably, this does not depend on the level seed and only uses the chunk positions.
     * @return The seed.
     */
    public long setBaseChunkSeed(int chunkX, int chunkZ) {
        long l = chunkX * 341873128712L + chunkZ * 132897987541L;
        this.setSeed(l);
        return l;
    }

    /**
     * Seeds the current random for chunk decoration, including spawning mobs and for use in feature placement.
     * The coordinates correspond to the minimum block position within a given chunk.
     * @return The seed.
     */
    public long setDecorationSeed(long levelSeed, int minChunkBlockX, int minChunkBlockZ) {
        this.setSeed(levelSeed);
        long l = this.nextLong() | 1L;
        long m = this.nextLong() | 1L;
        long n = minChunkBlockX * l + minChunkBlockZ * m ^ levelSeed;
        this.setSeed(n);
        return n;
    }

    /**
     * Seeds the current random for placing features.
     * Each feature is seeded differently in order to seem more random. However it does not do a good job of this, and issues can arise from the salt being small with features that have the same decoration step and are close together in the feature lists.
     * @return The seed.
     * 
     * @param decorationSeed The seed computed by {@link #setDecorationSeed(long, int, int)}
     * @param index The cumulative index of the generating feature within the biome's list of features.
     * @param decorationStep The ordinal of the {@link net.minecraft.world.level.levelgen.GenerationStep.Decoration} of the generating feature.
     */
    public long setFeatureSeed(long decorationSeed, int index, int decorationStep) {
        long l = decorationSeed + index + 10000 * decorationStep;
        this.setSeed(l);
        return l;
    }

    /**
     * Seeds the current random for placing large features such as caves, strongholds, and mineshafts.
     * @return The seed.
     * 
     * @param baseSeed This is passed in as the level seed, or in some cases such as carvers, as an offset from the level seed unique to each carver.
     */
    public long setLargeFeatureSeed(long baseSeed, int chunkX, int chunkZ) {
        this.setSeed(baseSeed);
        long l = this.nextLong();
        long m = this.nextLong();
        long n = chunkX * l ^ chunkZ * m ^ baseSeed;
        this.setSeed(n);
        return n;
    }

    /**
     * Seeds the current random for placing the base stone of an area (either stone or deepslate).
     * @return The seed.
     */
    public long setBaseStoneSeed(long levelSeed, int x, int y, int z) {
        this.setSeed(levelSeed);
        long l = this.nextLong();
        long m = this.nextLong();
        long n = this.nextLong();
        long o = x * l ^ y * m ^ z * n ^ levelSeed;
        this.setSeed(o);
        return o;
    }

    /**
     * Seeds the current random for placing the starts of structure features.
     * The region coordinates are the region which the target chunk lies in. For example, witch hut regions are 32x32 chunks, so all chunks within that region would be seeded identically.
     * The size of the regions themselves are determined by the {@code spacing} of the structure settings.
     * @return The seed.
     * 
     * @param salt A salt unique to each structure.
     */
    public long setLargeFeatureWithSalt(long levelSeed, int regionX, int regionZ, int salt) {
        long l = regionX * 341873128712L + regionZ * 132897987541L + levelSeed + salt;
        this.setSeed(l);
        return l;
    }

    /**
     * Creates a new {@code Random}, seeded for determining wether a chunk is a slime chunk or not.
     * 
     * @param salt For vanilla slimes this is always {@code 987234911L}
     */
    public static Random seedSlimeChunk(int chunkX, int chunkZ, long levelSeed, long salt) {
        return new Random(levelSeed + chunkX * chunkX * 4987142 + chunkX * 5947611 + chunkZ * chunkZ * 4392871L + chunkZ * 389711 ^ salt);
    }
}

