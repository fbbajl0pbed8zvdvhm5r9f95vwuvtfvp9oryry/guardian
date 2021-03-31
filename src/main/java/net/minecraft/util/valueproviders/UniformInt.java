package net.minecraft.util.valueproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.util.Mth;

public class UniformInt extends IntProvider {
    public static final Codec<UniformInt> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.INT.fieldOf("min_inclusive").forGetter((uniformInt) -> {
            return uniformInt.minInclusive;
        }), Codec.INT.fieldOf("max_inclusive").forGetter((uniformInt) -> {
            return uniformInt.maxInclusive;
        })).apply(instance, (BiFunction)(UniformInt::new));
    }).comapFlatMap((uniformInt) -> {
        return uniformInt.maxInclusive < uniformInt.minInclusive ? DataResult.error("Max must be at least min, min_inclusive: " + uniformInt.minInclusive + ", max_inclusive: " + uniformInt.maxInclusive) : DataResult.success(uniformInt);
    }, Function.identity());
    private final int minInclusive;
    private final int maxInclusive;

    private UniformInt(int i, int j) {
        this.minInclusive = i;
        this.maxInclusive = j;
    }

    public static UniformInt of(int i, int j) {
        return new UniformInt(i, j);
    }

    public int sample(Random random) {
        return Mth.randomBetweenInclusive(random, this.minInclusive, this.maxInclusive);
    }

    public int getMinValue() {
        return this.minInclusive;
    }

    public int getMaxValue() {
        return this.maxInclusive;
    }

    public IntProviderType<?> getType() {
        return IntProviderType.UNIFORM;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            UniformInt uniformInt = (UniformInt)object;
            return this.minInclusive == uniformInt.minInclusive && this.maxInclusive == uniformInt.maxInclusive;
        } else {
            return false;
        }
    }

    public int hashCode() {
        return Objects.hash(new Object[]{this.minInclusive, this.maxInclusive});
    }

    public String toString() {
        return "[" + this.minInclusive + '-' + this.maxInclusive + ']';
    }
}

