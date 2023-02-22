package net.minecraft.util.valueproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class UniformFloat extends FloatProvider {
    public static final Codec<UniformFloat> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.FLOAT.fieldOf("min_inclusive").forGetter((uniformFloat) -> {
            return uniformFloat.minInclusive;
        }), Codec.FLOAT.fieldOf("max_exclusive").forGetter((uniformFloat) -> {
            return uniformFloat.maxExclusive;
        })).apply(instance, (BiFunction)(UniformFloat::new));
    }).comapFlatMap((uniformFloat) -> {
        return uniformFloat.maxExclusive <= uniformFloat.minInclusive ? DataResult.error(() -> {
            return "Max must be larger than min, min_inclusive: " + uniformFloat.minInclusive + ", max_exclusive: " + uniformFloat.maxExclusive;
        }) : DataResult.success(uniformFloat);
    }, Function.identity());
    private final float minInclusive;
    private final float maxExclusive;

    private UniformFloat(float f, float g) {
        this.minInclusive = f;
        this.maxExclusive = g;
    }

    public static UniformFloat of(float f, float g) {
        if (g <= f) {
            throw new IllegalArgumentException("Max must exceed min");
        } else {
            return new UniformFloat(f, g);
        }
    }

    public float sample(RandomSource randomSource) {
        return Mth.randomBetween(randomSource, this.minInclusive, this.maxExclusive);
    }

    public float getMinValue() {
        return this.minInclusive;
    }

    public float getMaxValue() {
        return this.maxExclusive;
    }

    public FloatProviderType<?> getType() {
        return FloatProviderType.UNIFORM;
    }

    public String toString() {
        return "[" + this.minInclusive + "-" + this.maxExclusive + "]";
    }
}

