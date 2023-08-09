package net.minecraft.world.level.storage.loot;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public class IntRange {
    private static final Codec<IntRange> RECORD_CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ExtraCodecs.strictOptionalField(NumberProviders.CODEC, "min").forGetter((intRange) -> {
            return Optional.ofNullable(intRange.min);
        }), ExtraCodecs.strictOptionalField(NumberProviders.CODEC, "max").forGetter((intRange) -> {
            return Optional.ofNullable(intRange.max);
        })).apply(instance, (BiFunction)(IntRange::new));
    });
    public static final Codec<IntRange> CODEC;
    @Nullable
    private final NumberProvider min;
    @Nullable
    private final NumberProvider max;
    private final IntLimiter limiter;
    private final IntChecker predicate;

    public Set<LootContextParam<?>> getReferencedContextParams() {
        ImmutableSet.Builder<LootContextParam<?>> builder = ImmutableSet.builder();
        if (this.min != null) {
            builder.addAll((Iterable)this.min.getReferencedContextParams());
        }

        if (this.max != null) {
            builder.addAll((Iterable)this.max.getReferencedContextParams());
        }

        return builder.build();
    }

    private IntRange(Optional<NumberProvider> optional, Optional<NumberProvider> optional2) {
        this((NumberProvider)optional.orElse((Object)null), (NumberProvider)optional2.orElse((Object)null));
    }

    private IntRange(@Nullable NumberProvider numberProvider, @Nullable NumberProvider numberProvider2) {
        this.min = numberProvider;
        this.max = numberProvider2;
        if (numberProvider == null) {
            if (numberProvider2 == null) {
                this.limiter = (lootContext, i) -> {
                    return i;
                };
                this.predicate = (lootContext, i) -> {
                    return true;
                };
            } else {
                this.limiter = (lootContext, i) -> {
                    return Math.min(numberProvider2.getInt(lootContext), i);
                };
                this.predicate = (lootContext, i) -> {
                    return i <= numberProvider2.getInt(lootContext);
                };
            }
        } else if (numberProvider2 == null) {
            this.limiter = (lootContext, i) -> {
                return Math.max(numberProvider.getInt(lootContext), i);
            };
            this.predicate = (lootContext, i) -> {
                return i >= numberProvider.getInt(lootContext);
            };
        } else {
            this.limiter = (lootContext, i) -> {
                return Mth.clamp(i, numberProvider.getInt(lootContext), numberProvider2.getInt(lootContext));
            };
            this.predicate = (lootContext, i) -> {
                return i >= numberProvider.getInt(lootContext) && i <= numberProvider2.getInt(lootContext);
            };
        }

    }

    public static IntRange exact(int i) {
        ConstantValue constantValue = ConstantValue.exactly((float)i);
        return new IntRange(Optional.of(constantValue), Optional.of(constantValue));
    }

    public static IntRange range(int i, int j) {
        return new IntRange(Optional.of(ConstantValue.exactly((float)i)), Optional.of(ConstantValue.exactly((float)j)));
    }

    public static IntRange lowerBound(int i) {
        return new IntRange(Optional.of(ConstantValue.exactly((float)i)), Optional.empty());
    }

    public static IntRange upperBound(int i) {
        return new IntRange(Optional.empty(), Optional.of(ConstantValue.exactly((float)i)));
    }

    public int clamp(LootContext lootContext, int i) {
        return this.limiter.apply(lootContext, i);
    }

    public boolean test(LootContext lootContext, int i) {
        return this.predicate.test(lootContext, i);
    }

    private OptionalInt unpackExact() {
        if (Objects.equals(this.min, this.max)) {
            NumberProvider var2 = this.min;
            if (var2 instanceof ConstantValue) {
                ConstantValue constantValue = (ConstantValue)var2;
                if (Math.floor((double)constantValue.value()) == (double)constantValue.value()) {
                    return OptionalInt.of((int)constantValue.value());
                }
            }
        }

        return OptionalInt.empty();
    }

    static {
        CODEC = Codec.either(Codec.INT, RECORD_CODEC).xmap((either) -> {
            return (IntRange)either.map(IntRange::exact, Function.identity());
        }, (intRange) -> {
            OptionalInt optionalInt = intRange.unpackExact();
            return optionalInt.isPresent() ? Either.left(optionalInt.getAsInt()) : Either.right(intRange);
        });
    }

    @FunctionalInterface
    private interface IntLimiter {
        int apply(LootContext var1, int var2);
    }

    @FunctionalInterface
    interface IntChecker {
        boolean test(LootContext var1, int var2);
    }
}

