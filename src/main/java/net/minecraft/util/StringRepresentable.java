package net.minecraft.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Keyable;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public interface StringRepresentable {
    String getSerializedName();

    static <E extends Enum<E> & StringRepresentable> Codec<E> fromEnum(Supplier<E[]> elementSupplier, Function<? super String, ? extends E> namingFunction) {
        E[] enums = (E[])elementSupplier.get();
        return fromStringResolver(object -> object.ordinal(), i -> enums[i], namingFunction);
    }

    static <E extends StringRepresentable> Codec<E> fromStringResolver(
        final ToIntFunction<E> elementSupplier, final IntFunction<E> selectorFunction, final Function<? super String, ? extends E> namingFunction
    ) {
        return new Codec<E>() {
            public <T> DataResult<T> encode(E stringRepresentable, DynamicOps<T> dynamicOps, T object) {
                return dynamicOps.compressMaps()
                    ? dynamicOps.mergeToPrimitive(object, dynamicOps.createInt(elementSupplier.applyAsInt(stringRepresentable)))
                    : dynamicOps.mergeToPrimitive(object, dynamicOps.createString(stringRepresentable.getSerializedName()));
            }

            @Override
            public <T> DataResult<Pair<E, T>> decode(DynamicOps<T> dynamicOps, T object) {
                return dynamicOps.compressMaps()
                    ? dynamicOps.getNumberValue(object)
                        .flatMap(
                            number -> Optional.ofNullable(selectorFunction.apply(number.intValue()))
                                .map(DataResult::success)
                                .orElseGet(() -> DataResult.error("Unknown element id: " + number))
                        )
                        .map(stringRepresentable -> Pair.of((E)stringRepresentable, dynamicOps.empty()))
                    : dynamicOps.getStringValue(object)
                        .flatMap(
                            string -> Optional.ofNullable(namingFunction.apply(string))
                                .map(DataResult::success)
                                .orElseGet(() -> DataResult.error("Unknown element name: " + string))
                        )
                        .map(stringRepresentable -> Pair.of((E)stringRepresentable, dynamicOps.empty()));
            }

            @Override
            public String toString() {
                return "StringRepresentable[" + elementSupplier + "]";
            }
        };
    }

    static Keyable keys(final StringRepresentable[] serializables) {
        return new Keyable() {
            @Override
            public <T> Stream<T> keys(DynamicOps<T> dynamicOps) {
                return dynamicOps.compressMaps()
                    ? IntStream.range(0, serializables.length).mapToObj(dynamicOps::createInt)
                    : Arrays.stream(serializables).map(StringRepresentable::getSerializedName).map(dynamicOps::createString);
            }
        };
    }
}

