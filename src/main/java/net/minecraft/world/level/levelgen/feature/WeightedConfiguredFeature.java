package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Random;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;

public class WeightedConfiguredFeature {
    public static final Codec<WeightedConfiguredFeature> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                ConfiguredFeature.CODEC
                    .fieldOf("feature")
                    .flatXmap(ExtraCodecs.nonNullSupplierCheck(), ExtraCodecs.nonNullSupplierCheck())
                    .forGetter(weightedConfiguredFeature -> weightedConfiguredFeature.feature),
                Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(weightedConfiguredFeature -> weightedConfiguredFeature.chance)
            )
            .apply(instance, WeightedConfiguredFeature::new)
    );
    public final Supplier<ConfiguredFeature<?, ?>> feature;
    public final float chance;

    public WeightedConfiguredFeature(ConfiguredFeature<?, ?> feature, float chance) {
        this(() -> feature, chance);
    }

    private WeightedConfiguredFeature(Supplier<ConfiguredFeature<?, ?>> feature, float chance) {
        this.feature = feature;
        this.chance = chance;
    }

    public boolean place(WorldGenLevel reader, ChunkGenerator chunkGenerator, Random random, BlockPos pos) {
        return this.feature.get().place(reader, chunkGenerator, random, pos);
    }
}

