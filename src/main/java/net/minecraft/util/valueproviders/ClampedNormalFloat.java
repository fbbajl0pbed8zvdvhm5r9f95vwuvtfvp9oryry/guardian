package net.minecraft.util.valueproviders;

import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.Mth;

public class ClampedNormalFloat extends FloatProvider {
    public static final Codec<ClampedNormalFloat> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.FLOAT.fieldOf("mean").forGetter((clampedNormalFloat) -> {
            return clampedNormalFloat.mean;
        }), Codec.FLOAT.fieldOf("deviation").forGetter((clampedNormalFloat) -> {
            return clampedNormalFloat.deviation;
        }), Codec.FLOAT.fieldOf("min").forGetter((clampedNormalFloat) -> {
            return clampedNormalFloat.min;
        }), Codec.FLOAT.fieldOf("max").forGetter((clampedNormalFloat) -> {
            return clampedNormalFloat.max;
        })).apply(instance, (Function4)(ClampedNormalFloat::new));
    }).comapFlatMap((clampedNormalFloat) -> {
        return clampedNormalFloat.max < clampedNormalFloat.min ? DataResult.error("Max must be larger than min: [" + clampedNormalFloat.min + ", " + clampedNormalFloat.max + "]") : DataResult.success(clampedNormalFloat);
    }, Function.identity());
    private float mean;
    private float deviation;
    private float min;
    private float max;

    public static ClampedNormalFloat of(float f, float g, float h, float i) {
        return new ClampedNormalFloat(f, g, h, i);
    }

    private ClampedNormalFloat(float f, float g, float h, float i) {
        this.mean = f;
        this.deviation = g;
        this.min = h;
        this.max = i;
    }

    public float sample(Random random) {
        return sample(random, this.mean, this.deviation, this.min, this.max);
    }

    public static float sample(Random random, float f, float g, float h, float i) {
        return Mth.clamp(Mth.normal(random, f, g), h, i);
    }

    public float getMinValue() {
        return this.min;
    }

    public float getMaxValue() {
        return this.max;
    }

    public FloatProviderType<?> getType() {
        return FloatProviderType.CLAMPED_NORMAL;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            ClampedNormalFloat clampedNormalFloat = (ClampedNormalFloat)object;
            return this.mean == clampedNormalFloat.mean && this.deviation == clampedNormalFloat.deviation && this.min == clampedNormalFloat.min && this.max == clampedNormalFloat.max;
        } else {
            return false;
        }
    }

    public int hashCode() {
        return Objects.hash(new Object[]{this.mean, this.deviation, this.min, this.max});
    }

    public String toString() {
        return "normal(" + this.mean + ", " + this.deviation + ") in [" + this.min + '-' + this.max + ']';
    }
}

