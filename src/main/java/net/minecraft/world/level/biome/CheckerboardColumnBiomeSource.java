package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class CheckerboardColumnBiomeSource extends BiomeSource {
    public static final Codec<CheckerboardColumnBiomeSource> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Biome.CODEC.listOf().fieldOf("biomes").forGetter((checkerboardColumnBiomeSource) -> {
            return checkerboardColumnBiomeSource.allowedBiomes;
        }), Codec.intRange(0, 62).fieldOf("scale").orElse(2).forGetter((checkerboardColumnBiomeSource) -> {
            return checkerboardColumnBiomeSource.size;
        })).apply(instance, (BiFunction)(CheckerboardColumnBiomeSource::new));
    });
    private final List<Supplier<Biome>> allowedBiomes;
    private final int bitShift;
    private final int size;

    public CheckerboardColumnBiomeSource(List<Supplier<Biome>> list, int i) {
        super((List)list.stream().map(Supplier::get).collect(ImmutableList.toImmutableList()));
        this.allowedBiomes = list;
        this.bitShift = i + 2;
        this.size = i;
    }

    protected Codec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Environment(EnvType.CLIENT)
    public BiomeSource withSeed(long l) {
        return this;
    }

    public Biome getNoiseBiome(int i, int j, int k) {
        return (Biome)((Supplier)this.allowedBiomes.get(Math.floorMod((i >> this.bitShift) + (k >> this.bitShift), this.allowedBiomes.size()))).get();
    }
}

