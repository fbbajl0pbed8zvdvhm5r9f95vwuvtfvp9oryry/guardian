package net.minecraft.util.valueproviders;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.util.RandomSource;

public class ConstantInt extends IntProvider {
    public static final ConstantInt ZERO = new ConstantInt(0);
    public static final Codec<ConstantInt> CODEC;
    private final int value;

    public static ConstantInt of(int i) {
        return i == 0 ? ZERO : new ConstantInt(i);
    }

    private ConstantInt(int i) {
        this.value = i;
    }

    public int getValue() {
        return this.value;
    }

    public int sample(RandomSource randomSource) {
        return this.value;
    }

    public int getMinValue() {
        return this.value;
    }

    public int getMaxValue() {
        return this.value;
    }

    public IntProviderType<?> getType() {
        return IntProviderType.CONSTANT;
    }

    public String toString() {
        return Integer.toString(this.value);
    }

    static {
        CODEC = Codec.either(Codec.INT, RecordCodecBuilder.create((instance) -> {
            return instance.group(Codec.INT.fieldOf("value").forGetter((constantInt) -> {
                return constantInt.value;
            })).apply(instance, (Function)(ConstantInt::new));
        })).xmap((either) -> {
            return (ConstantInt)either.map(ConstantInt::of, (constantInt) -> {
                return constantInt;
            });
        }, (constantInt) -> {
            return Either.left(constantInt.value);
        });
    }
}

