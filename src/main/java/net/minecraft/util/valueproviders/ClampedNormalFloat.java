package net.minecraft.util.valueproviders;

import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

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
        return clampedNormalFloat.max < clampedNormalFloat.min ? DataResult.error(() -> {
            return "Max must be larger than min: [" + clampedNormalFloat.min + ", " + clampedNormalFloat.max + "]";
        }) : DataResult.success(clampedNormalFloat);
    }, Function.identity());
    private final float mean;
    private final float deviation;
    private final float min;
    private final float max;

    public static ClampedNormalFloat of(float f, float g, float h, float i) {
        return new ClampedNormalFloat(f, g, h, i);
    }

    private ClampedNormalFloat(float f, float g, float h, float i) {
        this.mean = f;
        this.deviation = g;
        this.min = h;
        this.max = i;
    }

    public float sample(RandomSource randomSource) {
        return sample(randomSource, this.mean, this.deviation, this.min, this.max);
    }

    public static float sample(RandomSource randomSource, float f, float g, float h, float i) {
        return Mth.clamp(Mth.normal(randomSource, f, g), h, i);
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

    public String toString() {
        return "normal(" + this.mean + ", " + this.deviation + ") in [" + this.min + "-" + this.max + "]";
    }
}

