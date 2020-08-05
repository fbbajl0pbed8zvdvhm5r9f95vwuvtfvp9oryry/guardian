package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;

public class FixedBiomeSource extends BiomeSource {
    public static final Codec<FixedBiomeSource> CODEC;
    private final Supplier<Biome> biome;

    public FixedBiomeSource(Biome biome) {
        this(() -> {
            return biome;
        });
    }

    public FixedBiomeSource(Supplier<Biome> supplier) {
        super((List)ImmutableList.of(supplier.get()));
        this.biome = supplier;
    }

    protected Codec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Environment(EnvType.CLIENT)
    public BiomeSource withSeed(long l) {
        return this;
    }

    public Biome getNoiseBiome(int i, int j, int k) {
        return (Biome)this.biome.get();
    }

    @Nullable
    public BlockPos findBiomeHorizontal(int i, int j, int k, int l, int m, Predicate<Biome> predicate, Random random, boolean bl) {
        if (predicate.test(this.biome.get())) {
            return bl ? new BlockPos(i, j, k) : new BlockPos(i - l + random.nextInt(l * 2 + 1), j, k - l + random.nextInt(l * 2 + 1));
        } else {
            return null;
        }
    }

    public Set<Biome> getBiomesWithin(int i, int j, int k, int l) {
        return Sets.newHashSet((Object[])((Biome)this.biome.get()));
    }

    static {
        CODEC = Biome.CODEC.fieldOf("biome").xmap(FixedBiomeSource::new, (fixedBiomeSource) -> {
            return fixedBiomeSource.biome;
        }).stable().codec();
    }
}

