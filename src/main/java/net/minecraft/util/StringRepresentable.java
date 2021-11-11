package net.minecraft.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Keyable;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

public interface StringRepresentable {
    String getSerializedName();

    static <E extends Enum<E> & StringRepresentable> Codec<E> fromEnum(Supplier<E[]> supplier, Function<String, E> function) {
        E[] enums = (Enum[])supplier.get();
        return ExtraCodecs.orCompressed(ExtraCodecs.stringResolverCodec((object) -> {
            return ((StringRepresentable)object).getSerializedName();
        }, function), ExtraCodecs.idResolverCodec((object) -> {
            return ((Enum)object).ordinal();
        }, (i) -> {
            return i >= 0 && i < enums.length ? enums[i] : null;
        }, -1));
    }

    static Keyable keys(final StringRepresentable[] stringRepresentables) {
        return new Keyable() {
            public <T> Stream<T> keys(DynamicOps<T> dynamicOps) {
                Stream var10000 = Arrays.stream(stringRepresentables).map(StringRepresentable::getSerializedName);
                Objects.requireNonNull(dynamicOps);
                return var10000.map(dynamicOps::createString);
            }
        };
    }
}

