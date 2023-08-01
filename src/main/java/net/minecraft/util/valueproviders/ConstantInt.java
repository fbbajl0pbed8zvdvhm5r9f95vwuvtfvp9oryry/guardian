package net.minecraft.util.valueproviders;

import com.mojang.serialization.Codec;
import net.minecraft.util.ExtraCodecs;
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
        CODEC = ExtraCodecs.withAlternative(Codec.INT, Codec.INT.fieldOf("value").codec()).xmap(ConstantInt::new, ConstantInt::getValue);
    }
}

