package net.minecraft.util.valueproviders;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class ClampedInt extends IntProvider {
    public static final Codec<ClampedInt> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(IntProvider.CODEC.fieldOf("source").forGetter((clampedInt) -> {
            return clampedInt.source;
        }), Codec.INT.fieldOf("min_inclusive").forGetter((clampedInt) -> {
            return clampedInt.minInclusive;
        }), Codec.INT.fieldOf("max_inclusive").forGetter((clampedInt) -> {
            return clampedInt.maxInclusive;
        })).apply(instance, (Function3)(ClampedInt::new));
    }).comapFlatMap((clampedInt) -> {
        return clampedInt.maxInclusive < clampedInt.minInclusive ? DataResult.error(() -> {
            return "Max must be at least min, min_inclusive: " + clampedInt.minInclusive + ", max_inclusive: " + clampedInt.maxInclusive;
        }) : DataResult.success(clampedInt);
    }, Function.identity());
    private final IntProvider source;
    private final int minInclusive;
    private final int maxInclusive;

    public static ClampedInt of(IntProvider intProvider, int i, int j) {
        return new ClampedInt(intProvider, i, j);
    }

    public ClampedInt(IntProvider intProvider, int i, int j) {
        this.source = intProvider;
        this.minInclusive = i;
        this.maxInclusive = j;
    }

    public int sample(RandomSource randomSource) {
        return Mth.clamp(this.source.sample(randomSource), this.minInclusive, this.maxInclusive);
    }

    public int getMinValue() {
        return Math.max(this.minInclusive, this.source.getMinValue());
    }

    public int getMaxValue() {
        return Math.min(this.maxInclusive, this.source.getMaxValue());
    }

    public IntProviderType<?> getType() {
        return IntProviderType.CLAMPED;
    }
}

