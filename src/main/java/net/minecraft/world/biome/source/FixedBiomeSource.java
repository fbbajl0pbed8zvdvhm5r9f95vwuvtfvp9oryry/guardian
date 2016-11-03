package net.minecraft.world.biome.source;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;

public class FixedBiomeSource extends BiomeSource {
    private final Biome biome;

    public FixedBiomeSource(Biome biome) {
        this.biome = biome;
    }

    @Override
    public Biome getBiome(BlockPos blockPos) {
        return this.biome;
    }

    @Override
    public Biome[] getNoiseBiomes(Biome[] biomes, int i, int j, int k, int l) {
        if (biomes == null || biomes.length < k * l) {
            biomes = new Biome[k * l];
        }

        Arrays.fill(biomes, 0, k * l, this.biome);
        return biomes;
    }

    @Override
    public Biome[] getBiomes(@Nullable Biome[] biomes, int i, int j, int k, int l) {
        if (biomes == null || biomes.length < k * l) {
            biomes = new Biome[k * l];
        }

        Arrays.fill(biomes, 0, k * l, this.biome);
        return biomes;
    }

    @Override
    public Biome[] getBiomes(@Nullable Biome[] biomes, int i, int j, int k, int l, boolean bl) {
        return this.getBiomes(biomes, i, j, k, l);
    }

    @Nullable
    @Override
    public BlockPos findBiome(int i, int j, int k, List<Biome> list, Random random) {
        return list.contains(this.biome) ? new BlockPos(i - k + random.nextInt(k * 2 + 1), 0, j - k + random.nextInt(k * 2 + 1)) : null;
    }

    @Override
    public boolean isBiomeWithin(int i, int j, int k, List<Biome> list) {
        return list.contains(this.biome);
    }

    @Override
    public boolean isFixed() {
        return true;
    }

    @Override
    public Biome getFixedBiome() {
        return this.biome;
    }
}

