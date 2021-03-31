package net.minecraft.util.valueproviders;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Random;
import java.util.function.Function;

public class ConstantFloat extends FloatProvider {
    public static final ConstantFloat ZERO = new ConstantFloat(0.0F);
    public static final Codec<ConstantFloat> CODEC;
    private final float value;

    public static ConstantFloat of(float f) {
        return f == 0.0F ? ZERO : new ConstantFloat(f);
    }

    private ConstantFloat(float f) {
        this.value = f;
    }

    public float getValue() {
        return this.value;
    }

    public float sample(Random random) {
        return this.value;
    }

    public float getMinValue() {
        return this.value;
    }

    public float getMaxValue() {
        return this.value + 1.0F;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            ConstantFloat constantFloat = (ConstantFloat)object;
            return this.value == constantFloat.value;
        } else {
            return false;
        }
    }

    public int hashCode() {
        return Float.hashCode(this.value);
    }

    public FloatProviderType<?> getType() {
        return FloatProviderType.CONSTANT;
    }

    public String toString() {
        return Float.toString(this.value);
    }

    static {
        CODEC = Codec.either(Codec.FLOAT, RecordCodecBuilder.create((instance) -> {
            return instance.group(Codec.FLOAT.fieldOf("value").forGetter((constantFloat) -> {
                return constantFloat.value;
            })).apply(instance, (Function)(ConstantFloat::new));
        })).xmap((either) -> {
            return (ConstantFloat)either.map(ConstantFloat::of, (constantFloat) -> {
                return constantFloat;
            });
        }, (constantFloat) -> {
            return Either.left(constantFloat.value);
        });
    }
}

