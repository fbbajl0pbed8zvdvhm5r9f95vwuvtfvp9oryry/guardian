package net.minecraft.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Keyable;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;

public interface StringRepresentable {
    int PRE_BUILT_MAP_THRESHOLD = 16;

    String getSerializedName();

    static <E extends Enum<E> & StringRepresentable> StringRepresentable.EnumCodec<E> fromEnum(Supplier<E[]> elementsSupplier) {
        return fromEnumWithMapping(elementsSupplier, string -> string);
    }

    static <E extends Enum<E> & StringRepresentable> StringRepresentable.EnumCodec<E> fromEnumWithMapping(
        Supplier<E[]> enumValues, Function<String, String> keyFunction
    ) {
        E[] enums = (E[])enumValues.get();
        if (enums.length > 16) {
            Map<String, E> map = Arrays.stream(enums).collect(Collectors.toMap(enum_ -> keyFunction.apply(enum_.getSerializedName()), enum_ -> (E)enum_));
            return new StringRepresentable.EnumCodec<>(enums, string -> string == null ? null : map.get(string));
        } else {
            return new StringRepresentable.EnumCodec<>(enums, string -> {
                for (E enum_ : enums) {
                    if (keyFunction.apply(enum_.getSerializedName()).equals(string)) {
                        return enum_;
                    }
                }

                return null;
            });
        }
    }

    static Keyable keys(final StringRepresentable[] serializables) {
        return new Keyable() {
            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return Arrays.stream(serializables).map(StringRepresentable::getSerializedName).map(ops::createString);
            }
        };
    }

    @Deprecated
    class EnumCodec<E extends Enum<E> & StringRepresentable> implements Codec<E> {
        private final Codec<E> codec;
        private final Function<String, E> resolver;

        public EnumCodec(E[] values, Function<String, E> resolver) {
            this.codec = ExtraCodecs.orCompressed(
                ExtraCodecs.stringResolverCodec(object -> object.getSerializedName(), resolver),
                ExtraCodecs.idResolverCodec(object -> object.ordinal(), i -> i >= 0 && i < values.length ? values[i] : null, -1)
            );
            this.resolver = resolver;
        }

        @Override
        public <T> DataResult<Pair<E, T>> decode(DynamicOps<T> ops, T input) {
            return this.codec.decode(ops, input);
        }

        public <T> DataResult<T> encode(E input, DynamicOps<T> ops, T prefix) {
            return this.codec.encode(input, ops, prefix);
        }

        @Nullable
        public E byName(@Nullable String name) {
            return this.resolver.apply(name);
        }

        public E byName(@Nullable String name, E defaultValue) {
            return Objects.requireNonNullElse(this.byName(name), defaultValue);
        }
    }
}

