package net.minecraft.world.level.storage.loot.providers.number;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;

public class NumberProviders {
    private static final Codec<NumberProvider> TYPED_CODEC;
    public static final Codec<NumberProvider> CODEC;
    public static final LootNumberProviderType CONSTANT;
    public static final LootNumberProviderType UNIFORM;
    public static final LootNumberProviderType BINOMIAL;
    public static final LootNumberProviderType SCORE;

    private static LootNumberProviderType register(String string, Codec<? extends NumberProvider> codec) {
        return (LootNumberProviderType)Registry.register(BuiltInRegistries.LOOT_NUMBER_PROVIDER_TYPE, (ResourceLocation)(new ResourceLocation(string)), new LootNumberProviderType(codec));
    }

    static {
        TYPED_CODEC = BuiltInRegistries.LOOT_NUMBER_PROVIDER_TYPE.byNameCodec().dispatch(NumberProvider::getType, LootNumberProviderType::codec);
        CODEC = ExtraCodecs.lazyInitializedCodec(() -> {
            Codec<NumberProvider> codec = ExtraCodecs.withAlternative(TYPED_CODEC, UniformGenerator.CODEC);
            return Codec.either(ConstantValue.INLINE_CODEC, codec).xmap((either) -> {
                return (NumberProvider)either.map(Function.identity(), Function.identity());
            }, (numberProvider) -> {
                Either var10000;
                if (numberProvider instanceof ConstantValue constantValue) {
                    var10000 = Either.left(constantValue);
                } else {
                    var10000 = Either.right(numberProvider);
                }

                return var10000;
            });
        });
        CONSTANT = register("constant", ConstantValue.CODEC);
        UNIFORM = register("uniform", UniformGenerator.CODEC);
        BINOMIAL = register("binomial", BinomialDistributionGenerator.CODEC);
        SCORE = register("score", ScoreboardValue.CODEC);
    }
}

