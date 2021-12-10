package net.minecraft.util.valueproviders;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.core.Registry;

public abstract class FloatProvider {
    private static final Codec<Either<Float, FloatProvider>> CONSTANT_OR_DISPATCH_CODEC = Codec.either(
        Codec.FLOAT, Registry.FLOAT_PROVIDER_TYPES.byNameCodec().dispatch(FloatProvider::getType, FloatProviderType::codec)
    );
    public static final Codec<FloatProvider> CODEC = CONSTANT_OR_DISPATCH_CODEC.xmap(
        either -> either.map(ConstantFloat::of, floatProvider -> (FloatProvider)floatProvider),
        floatProvider -> floatProvider.getType() == FloatProviderType.CONSTANT
            ? Either.left(((ConstantFloat)floatProvider).getValue())
            : Either.right(floatProvider)
    );

    /**
     * Creates a codec for a FloatProvider that only accepts numbers in the given range.
     */
    public static Codec<FloatProvider> codec(float minInclusive, float maxInclusive) {
        Function<FloatProvider, DataResult<FloatProvider>> function = floatProvider -> {
            if (floatProvider.getMinValue() < minInclusive) {
                return DataResult.error(
                    "Value provider too low: " + minInclusive + " [" + floatProvider.getMinValue() + "-" + floatProvider.getMaxValue() + "]"
                );
            } else {
                return floatProvider.getMaxValue() > maxInclusive
                    ? DataResult.error(
                        "Value provider too high: " + maxInclusive + " [" + floatProvider.getMinValue() + "-" + floatProvider.getMaxValue() + "]"
                    )
                    : DataResult.success(floatProvider);
            }
        };
        return CODEC.flatXmap(function, function);
    }

    public abstract float sample(Random random);

    public abstract float getMinValue();

    public abstract float getMaxValue();

    public abstract FloatProviderType<?> getType();
}

