package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.List;
import java.util.function.BiFunction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Registry;
import net.minecraft.util.Codecs;

public class CheckerboardColumnBiomeSource extends BiomeSource {
    public static final Codec<CheckerboardColumnBiomeSource> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Registry.BIOME.listOf().fieldOf("biomes").forGetter((checkerboardColumnBiomeSource) -> {
            return checkerboardColumnBiomeSource.allowedBiomes;
        }), Codecs.intRange(0, 62).fieldOf("scale").withDefault((int)2).forGetter((checkerboardColumnBiomeSource) -> {
            return checkerboardColumnBiomeSource.size;
        })).apply(instance, (BiFunction)(CheckerboardColumnBiomeSource::new));
    });
    private final List<Biome> allowedBiomes;
    private final int bitShift;
    private final int size;

    public CheckerboardColumnBiomeSource(List<Biome> list, int i) {
        super(ImmutableList.copyOf((Collection)list));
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
        return (Biome)this.allowedBiomes.get(Math.floorMod((i >> this.bitShift) + (k >> this.bitShift), this.allowedBiomes.size()));
    }
}

