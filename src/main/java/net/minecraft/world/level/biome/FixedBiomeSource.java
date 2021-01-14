package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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

    @Environment(EnvType.CLIENT)
    @Override
    public BiomeSource withSeed(long seed) {
        return this;
    }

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
     * Returns the set of biomes contained in cube of side length 2 * radius + 1 centered at (xIn, yIn, zIn)
     */
    @Override
    public Set<Biome> getBiomesWithin(int x, int y, int z, int radius) {
        return Sets.newHashSet(this.biome.get());
    }
}

