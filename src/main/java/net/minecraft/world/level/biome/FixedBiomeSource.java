package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;

public class FixedBiomeSource extends BiomeSource {
    public static final Codec<FixedBiomeSource> CODEC = Biome.CODEC
        .fieldOf("biome")
        .xmap(FixedBiomeSource::new, fixedBiomeSource -> fixedBiomeSource.biome)
        .stable()
        .codec();
    private final Supplier<Biome> biome;

    public FixedBiomeSource(Biome biome) {
        this(() -> biome);
    }

    public FixedBiomeSource(Supplier<Biome> biome) {
        super(ImmutableList.of(biome.get()));
        this.biome = biome;
    }

    @Override
    protected Codec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    public BiomeSource withSeed(long seed) {
        return this;
    }

    /**
     * Gets the biome at the given quart positions.
     * Note that the coordinates passed into this method are 1/4 the scale of block coordinates. The noise biome is then used by the {@link net.minecraft.world.level.biome.BiomeZoomer} to produce a biome for each unique position, whilst only saving the biomes once per each 4x4x4 cube.
     */
    @Override
    public Biome getNoiseBiome(int x, int y, int z) {
        return this.biome.get();
    }

    @Nullable
    @Override
    public BlockPos findBiomeHorizontal(int x, int y, int z, int radius, int increment, Predicate<Biome> biomes, Random random, boolean findClosest) {
        if (biomes.test(this.biome.get())) {
            return findClosest
                ? new BlockPos(x, y, z)
                : new BlockPos(x - radius + random.nextInt(radius * 2 + 1), y, z - radius + random.nextInt(radius * 2 + 1));
        } else {
            return null;
        }
    }

    /**
     * @return The set of all biomes within a distance of {@code radius} blocks from the provided position.
     */
    @Override
    public Set<Biome> getBiomesWithin(int x, int y, int z, int radius) {
        return Sets.newHashSet(this.biome.get());
    }
}

