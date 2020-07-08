package net.minecraft;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Random;
import java.util.function.Function;

public class class_5428 {
    public static final Codec<class_5428> field_25809 = Codec.either(
            Codec.INT,
            RecordCodecBuilder.<class_5428>create(
                    instance -> instance.group(
                            Codec.INT.fieldOf("base").forGetter(lvt0 -> lvt0.field_25810), Codec.INT.fieldOf("spread").forGetter(lvt0 -> lvt0.field_25811)
                        )
                        .apply(instance, class_5428::new)
                )
                .comapFlatMap(
                    lvt0 -> lvt0.field_25811 < 0
                        ? DataResult.error("Spread must be non-negative, got: " + lvt0.field_25811)
                        : DataResult.success((class_5428)lvt0),
                    Function.identity()
                )
        )
        .xmap(
            either -> either.map(class_5428::method_30314, lvt0 -> (class_5428)lvt0),
            lvt0 -> lvt0.field_25811 == 0 ? Either.left(lvt0.field_25810) : Either.right((class_5428)lvt0)
        );
    private final int field_25810;
    private final int field_25811;

    public static Codec<class_5428> method_30316(int i, int j, int k) {
        Function<class_5428, DataResult<class_5428>> function = lvt3 -> {
            if (lvt3.field_25810 < i || lvt3.field_25810 > j) {
                return DataResult.error("Base value out of range: " + lvt3.field_25810 + " [" + i + "-" + j + "]");
            } else {
                return lvt3.field_25811 <= k ? DataResult.success(lvt3) : DataResult.error("Spread too big: " + lvt3.field_25811 + " > " + k);
            }
        };
        return field_25809.flatXmap(function, function);
    }

    private class_5428(int i, int j) {
        this.field_25810 = i;
        this.field_25811 = j;
    }

    public static class_5428 method_30314(int i) {
        return new class_5428(i, 0);
    }

    public static class_5428 method_30315(int i, int j) {
        return new class_5428(i, j);
    }

    public int method_30321(Random random) {
        return this.field_25811 == 0 ? this.field_25810 : this.field_25810 + random.nextInt(this.field_25811 + 1);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            class_5428 lvt2 = (class_5428)object;
            return this.field_25810 == lvt2.field_25810 && this.field_25811 == lvt2.field_25811;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.field_25810, this.field_25811);
    }

    @Override
    public String toString() {
        return "[" + this.field_25810 + '-' + (this.field_25810 + this.field_25811) + ']';
    }
}

