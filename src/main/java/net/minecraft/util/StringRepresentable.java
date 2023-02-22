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

    static <E extends Enum<E> & StringRepresentable> EnumCodec<E> fromEnum(Supplier<E[]> supplier) {
        return fromEnumWithMapping(supplier, (string) -> {
            return string;
        });
    }

    static <E extends Enum<E> & StringRepresentable> EnumCodec<E> fromEnumWithMapping(Supplier<E[]> supplier, Function<String, String> function) {
        E[] enums = (Enum[])supplier.get();
        if (enums.length > 16) {
            Map<String, E> map = (Map)Arrays.stream(enums).collect(Collectors.toMap((enum_) -> {
                return (String)function.apply(((StringRepresentable)enum_).getSerializedName());
            }, (enum_) -> {
                return enum_;
            }));
            return new EnumCodec(enums, (string) -> {
                return string == null ? null : (Enum)map.get(string);
            });
        } else {
            return new EnumCodec(enums, (string) -> {
                Enum[] var3 = enums;
                int var4 = enums.length;

                for(int var5 = 0; var5 < var4; ++var5) {
                    E enum_ = var3[var5];
                    if (((String)function.apply(((StringRepresentable)enum_).getSerializedName())).equals(string)) {
                        return enum_;
                    }
                }

                return null;
            });
        }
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

    /** @deprecated */
    @Deprecated
    public static class EnumCodec<E extends Enum<E> & StringRepresentable> implements Codec<E> {
        private final Codec<E> codec;
        private final Function<String, E> resolver;

        public EnumCodec(E[] enums, Function<String, E> function) {
            this.codec = ExtraCodecs.orCompressed(ExtraCodecs.stringResolverCodec((object) -> {
                return ((StringRepresentable)object).getSerializedName();
            }, function), ExtraCodecs.idResolverCodec((object) -> {
                return ((Enum)object).ordinal();
            }, (i) -> {
                return i >= 0 && i < enums.length ? enums[i] : null;
            }, -1));
            this.resolver = function;
        }

        public <T> DataResult<Pair<E, T>> decode(DynamicOps<T> dynamicOps, T object) {
            return this.codec.decode(dynamicOps, object);
        }

        public <T> DataResult<T> encode(E enum_, DynamicOps<T> dynamicOps, T object) {
            return this.codec.encode(enum_, dynamicOps, object);
        }

        @Nullable
        public E byName(@Nullable String string) {
            return (Enum)this.resolver.apply(string);
        }

        public E byName(@Nullable String string, E enum_) {
            return (Enum)Objects.requireNonNullElse(this.byName(string), enum_);
        }
    }
}

