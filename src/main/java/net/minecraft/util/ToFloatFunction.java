package net.minecraft.util;

import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import java.util.function.Function;

public interface ToFloatFunction<C> {
    ToFloatFunction<Float> IDENTITY = createUnlimited((f) -> {
        return f;
    });

    float apply(C var1);

    float minValue();

    float maxValue();

    static ToFloatFunction<Float> createUnlimited(final Float2FloatFunction float2FloatFunction) {
        return new ToFloatFunction<Float>() {
            public float apply(Float float_) {
                return (Float)float2FloatFunction.apply(float_);
            }

            public float minValue() {
                return Float.NEGATIVE_INFINITY;
            }

            public float maxValue() {
                return Float.POSITIVE_INFINITY;
            }
        };
    }

    default <C2> ToFloatFunction<C2> comap(final Function<C2, C> function) {
        return new ToFloatFunction<C2>() {
            public float apply(C2 object) {
                return ToFloatFunction.this.apply(function.apply(object));
            }

            public float minValue() {
                return ToFloatFunction.this.minValue();
            }

            public float maxValue() {
                return ToFloatFunction.this.maxValue();
            }
        };
    }
}

