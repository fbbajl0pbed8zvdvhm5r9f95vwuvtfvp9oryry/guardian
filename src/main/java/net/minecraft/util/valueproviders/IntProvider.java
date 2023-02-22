package net.minecraft.util.valueproviders;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;

public abstract class IntProvider {
    private static final Codec<Either<Integer, IntProvider>> CONSTANT_OR_DISPATCH_CODEC;
    public static final Codec<IntProvider> CODEC;
    public static final Codec<IntProvider> NON_NEGATIVE_CODEC;
    public static final Codec<IntProvider> POSITIVE_CODEC;

    public static Codec<IntProvider> codec(int i, int j) {
        return codec(i, j, CODEC);
    }

    public static <T extends IntProvider> Codec<T> codec(int i, int j, Codec<T> codec) {
        return ExtraCodecs.validate(codec, (intProvider) -> {
            if (intProvider.getMinValue() < i) {
                return DataResult.error(() -> {
                    return "Value provider too low: " + i + " [" + intProvider.getMinValue() + "-" + intProvider.getMaxValue() + "]";
                });
            } else {
                return intProvider.getMaxValue() > j ? DataResult.error(() -> {
                    return "Value provider too high: " + j + " [" + intProvider.getMinValue() + "-" + intProvider.getMaxValue() + "]";
                }) : DataResult.success(intProvider);
            }
        });
    }

    public abstract int sample(RandomSource var1);

    public abstract int getMinValue();

    public abstract int getMaxValue();

    public abstract IntProviderType<?> getType();

    static {
        CONSTANT_OR_DISPATCH_CODEC = Codec.either(Codec.INT, BuiltInRegistries.INT_PROVIDER_TYPE.byNameCodec().dispatch(IntProvider::getType, IntProviderType::codec));
        CODEC = CONSTANT_OR_DISPATCH_CODEC.xmap((either) -> {
            return (IntProvider)either.map(ConstantInt::of, (intProvider) -> {
                return intProvider;
            });
        }, (intProvider) -> {
            return intProvider.getType() == IntProviderType.CONSTANT ? Either.left(((ConstantInt)intProvider).getValue()) : Either.right(intProvider);
        });
        NON_NEGATIVE_CODEC = codec(0, Integer.MAX_VALUE);
        POSITIVE_CODEC = codec(1, Integer.MAX_VALUE);
    }
}

