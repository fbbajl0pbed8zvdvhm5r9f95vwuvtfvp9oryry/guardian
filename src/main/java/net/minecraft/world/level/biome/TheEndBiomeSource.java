package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryLookupCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

public class TheEndBiomeSource extends BiomeSource {
    public static final Codec<TheEndBiomeSource> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                RegistryLookupCodec.create(Registry.BIOME_REGISTRY).forGetter(theEndBiomeSource -> theEndBiomeSource.biomes),
                Codec.LONG.fieldOf("seed").stable().forGetter(theEndBiomeSource -> theEndBiomeSource.seed)
            )
            .apply(instance, instance.stable(TheEndBiomeSource::new))
    );
    private static final float ISLAND_THRESHOLD = -0.9F;
    public static final int ISLAND_CHUNK_DISTANCE = 64;
    private static final long ISLAND_CHUNK_DISTANCE_SQR = 4096L;
    private final SimplexNoise islandNoise;
    private final Registry<Biome> biomes;
    private final long seed;
    private final Biome end;
    private final Biome highlands;
    private final Biome midlands;
    private final Biome islands;
    private final Biome barrens;

    public TheEndBiomeSource(Registry<Biome> biomes, long seed) {
        this(
            biomes,
            seed,
            biomes.getOrThrow(Biomes.THE_END),
            biomes.getOrThrow(Biomes.END_HIGHLANDS),
            biomes.getOrThrow(Biomes.END_MIDLANDS),
            biomes.getOrThrow(Biomes.SMALL_END_ISLANDS),
            biomes.getOrThrow(Biomes.END_BARRENS)
        );
    }

    private TheEndBiomeSource(Registry<Biome> biomes, long seed, Biome end, Biome highlands, Biome midlands, Biome islands, Biome barrens) {
        super(ImmutableList.of(end, highlands, midlands, islands, barrens));
        this.biomes = biomes;
        this.seed = seed;
        this.end = end;
        this.highlands = highlands;
        this.midlands = midlands;
        this.islands = islands;
        this.barrens = barrens;
        WorldgenRandom worldgenRandom = new WorldgenRandom(seed);
        worldgenRandom.consumeCount(17292);
        this.islandNoise = new SimplexNoise(worldgenRandom);
    }

    @Override
    protected Codec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    public BiomeSource withSeed(long seed) {
        return new TheEndBiomeSource(this.biomes, seed, this.end, this.highlands, this.midlands, this.islands, this.barrens);
    }

    /**
     * Gets the biome at the given quart positions.
     * Note that the coordinates passed into this method are 1/4 the scale of block coordinates. The noise biome is then used by the {@link net.minecraft.world.level.biome.BiomeZoomer} to produce a biome for each unique position, whilst only saving the biomes once per each 4x4x4 cube.
     */
    @Override
    public Biome getNoiseBiome(int x, int y, int z) {
        int i = x >> 2;
        int j = z >> 2;
        if ((long)i * i + (long)j * j <= 4096L) {
            return this.end;
        } else {
            float f = getHeightValue(this.islandNoise, i * 2 + 1, j * 2 + 1);
            if (f > 40.0F) {
                return this.highlands;
            } else if (f >= 0.0F) {
                return this.midlands;
            } else {
                return f < -20.0F ? this.islands : this.barrens;
            }
        }
    }

    public boolean stable(long seed) {
        return this.seed == seed;
    }

    public static float getHeightValue(SimplexNoise noise, int x, int z) {
        int i = x / 2;
        int j = z / 2;
        int k = x % 2;
        int l = z % 2;
        float f = 100.0F - Mth.sqrt(x * x + z * z) * 8.0F;
        f = Mth.clamp(f, -100.0F, 80.0F);

        for (int m = -12; m <= 12; m++) {
            for (int n = -12; n <= 12; n++) {
                long o = i + m;
                long p = j + n;
                if (o * o + p * p > 4096L && noise.getValue(o, p) < -0.9F) {
                    float g = (Mth.abs((float)o) * 3439.0F + Mth.abs((float)p) * 147.0F) % 13.0F + 9.0F;
                    float h = k - m * 2;
                    float q = l - n * 2;
                    float r = 100.0F - Mth.sqrt(h * h + q * q) * g;
                    r = Mth.clamp(r, -100.0F, 80.0F);
                    f = Math.max(f, r);
                }
            }
        }

        return f;
    }
}

