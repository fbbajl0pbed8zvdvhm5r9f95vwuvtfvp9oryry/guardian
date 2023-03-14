package net.minecraft.util.valueproviders;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;

public abstract class IntProvider {
    private static final Codec<Either<Integer, IntProvider>> CONSTANT_OR_DISPATCH_CODEC = Codec.either(
        Codec.INT, BuiltInRegistries.INT_PROVIDER_TYPE.byNameCodec().dispatch(IntProvider::getType, IntProviderType::codec)
    );
    public static final Codec<IntProvider> CODEC = CONSTANT_OR_DISPATCH_CODEC.xmap(
        either -> either.map(ConstantInt::of, intProvider -> (IntProvider)intProvider),
        intProvider -> intProvider.getType() == IntProviderType.CONSTANT ? Either.left(((ConstantInt)intProvider).getValue()) : Either.right(intProvider)
    );
    public static final Codec<IntProvider> NON_NEGATIVE_CODEC = codec(0, Integer.MAX_VALUE);
    public static final Codec<IntProvider> POSITIVE_CODEC = codec(1, Integer.MAX_VALUE);

    /**
     * Creates a codec for an IntProvider that only accepts numbers in the given range.
     */
    public static Codec<IntProvider> codec(int minInclusive, int maxInclusive) {
        return codec(minInclusive, maxInclusive, CODEC);
    }

    public static <T extends IntProvider> Codec<T> codec(int minInclusive, int maxInclusive, Codec<T> codec) {
        return ExtraCodecs.validate(
            codec,
            intProvider -> {
                if (intProvider.getMinValue() < minInclusive) {
                    return DataResult.error(
                        () -> "Value provider too low: " + minInclusive + " [" + intProvider.getMinValue() + "-" + intProvider.getMaxValue() + "]"
                    );
                } else {
                    return intProvider.getMaxValue() > maxInclusive
                        ? DataResult.error(
                            () -> "Value provider too high: " + maxInclusive + " [" + intProvider.getMinValue() + "-" + intProvider.getMaxValue() + "]"
                        )
                        : DataResult.success(intProvider);
                }
            }
        );
    }

    public abstract int sample(RandomSource random);

    public abstract int getMinValue();

    public abstract int getMaxValue();

    public abstract IntProviderType<?> getType();
}

