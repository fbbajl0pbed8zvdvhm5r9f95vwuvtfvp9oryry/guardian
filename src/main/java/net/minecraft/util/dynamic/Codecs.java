package net.minecraft.util.dynamic;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.Codec.ResultFunction;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.util.Util;
import org.apache.commons.lang3.mutable.MutableObject;

/**
 * A few extensions for {@link Codec} or {@link DynamicOps}.
 * 
 * <p>It has a few methods to create checkers for {@code Codec.flatXmap} to add
 * extra value validation to encoding and decoding. See the implementation of
 * {@link #nonEmptyList(Codec)}.
 */
public class Codecs {
    public static final Codec<Integer> NONNEGATIVE_INT = rangedInt(0, Integer.MAX_VALUE, v -> "Value must be non-negative: " + v);
    public static final Codec<Integer> POSITIVE_INT = rangedInt(1, Integer.MAX_VALUE, v -> "Value must be positive: " + v);
    public static final Codec<Float> POSITIVE_FLOAT = method_37928(0.0F, Float.MAX_VALUE, float_ -> "Value must be positive: " + float_);

    /**
     * Returns an exclusive-or codec for {@link Either} instances.
     * 
     * <p>This returned codec fails if both the {@code first} and {@code second} codecs can
     * decode the input, while DFU's {@link com.mojang.serialization.codecs.EitherCodec}
     * will always take the first decoded result when it is available.
     * 
     * <p>Otherwise, this behaves the same as the either codec.
     * 
     * @param <F> the first type
     * @param <S> the second type
     * @return the xor codec for the two codecs
     * @see Codec#either(Codec, Codec)
     * @see com.mojang.serialization.codecs.EitherCodec
     * 
     * @param first the first codec
     * @param second the second codec
     */
    public static <F, S> Codec<Either<F, S>> xor(Codec<F> first, Codec<S> second) {
        return new Codecs.Xor<>(first, second);
    }

    public static <P, I> Codec<I> createCodecForPairObject(
        Codec<P> codec,
        String leftFieldName,
        String rightFieldName,
        BiFunction<P, P, DataResult<I>> combineFunction,
        Function<I, P> leftFunction,
        Function<I, P> rightFunction
    ) {
        Codec<I> codec2 = Codec.list(codec).comapFlatMap(list -> Util.toArray((List<P>)list, 2).flatMap(listx -> {
            P object = (P)listx.get(0);
            P object2 = (P)listx.get(1);
            return combineFunction.apply(object, object2);
        }), object -> ImmutableList.of(leftFunction.apply((I)object), rightFunction.apply((I)object)));
        Codec<I> codec3 = RecordCodecBuilder.<Pair>create(
                instance -> instance.group(codec.fieldOf(leftFieldName).forGetter(Pair::getFirst), codec.fieldOf(rightFieldName).forGetter(Pair::getSecond))
                    .apply(instance, Pair::of)
            )
            .comapFlatMap(
                pair -> combineFunction.apply((P)pair.getFirst(), (P)pair.getSecond()),
                object -> Pair.of(leftFunction.apply((I)object), rightFunction.apply((I)object))
            );
        Codec<I> codec4 = new Codecs.class_6495<>(codec2, codec3).xmap(either -> either.map(object -> (I)object, object -> (I)object), Either::left);
        return Codec.either(codec, codec4)
            .comapFlatMap(either -> either.map(object -> combineFunction.apply((P)object, (P)object), DataResult::success), object -> {
                P object2 = leftFunction.apply((I)object);
                P object3 = rightFunction.apply((I)object);
                return Objects.equals(object2, object3) ? Either.left(object2) : Either.right((I)object);
            });
    }

    public static <A> ResultFunction<A> method_39028(final A object) {
        return new ResultFunction<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> apply(DynamicOps<T> dynamicOps, T objectx, DataResult<Pair<A, T>> dataResult) {
                MutableObject<String> mutableObject = new MutableObject<>();
                Optional<Pair<A, T>> optional = dataResult.resultOrPartial(mutableObject::setValue);
                return optional.isPresent() ? dataResult : DataResult.error("(" + mutableObject.getValue() + " -> using default)", Pair.of(object, object));
            }

            @Override
            public <T> DataResult<T> coApply(DynamicOps<T> dynamicOps, A objectx, DataResult<T> dataResult) {
                return dataResult;
            }

            @Override
            public String toString() {
                return "OrElsePartial[" + object + "]";
            }
        };
    }

    private static <N extends Number & Comparable<N>> Function<N, DataResult<N>> createRangeChecker(N min, N max, Function<N, String> messageFactory) {
        return value -> value.compareTo(min) >= 0 && value.compareTo(max) <= 0 ? DataResult.success(value) : DataResult.error(messageFactory.apply(value));
    }

    private static Codec<Integer> rangedInt(int min, int max, Function<Integer, String> messageFactory) {
        Function<Integer, DataResult<Integer>> function = createRangeChecker(min, max, messageFactory);
        return Codec.INT.flatXmap(function, function);
    }

    private static <N extends Number & Comparable<N>> Function<N, DataResult<N>> method_37940(N number, N number2, Function<N, String> function) {
        return number3 -> number3.compareTo(number) > 0 && number3.compareTo(number2) <= 0
            ? DataResult.success(number3)
            : DataResult.error(function.apply(number3));
    }

    private static Codec<Float> method_37928(float f, float g, Function<Float, String> function) {
        Function<Float, DataResult<Float>> function2 = method_37940(f, g, function);
        return Codec.FLOAT.flatXmap(function2, function2);
    }

    public static <T> Function<List<T>, DataResult<List<T>>> createNonEmptyListChecker() {
        return list -> list.isEmpty() ? DataResult.error("List must have contents") : DataResult.success(list);
    }

    public static <T> Codec<List<T>> nonEmptyList(Codec<List<T>> originalCodec) {
        return originalCodec.flatXmap(createNonEmptyListChecker(), createNonEmptyListChecker());
    }

    public static <T> Function<List<Supplier<T>>, DataResult<List<Supplier<T>>>> createPresentValuesChecker() {
        return suppliers -> {
            List<String> list = Lists.newArrayList();

            for (int i = 0; i < suppliers.size(); i++) {
                Supplier<T> supplier = suppliers.get(i);

                try {
                    if (supplier.get() == null) {
                        list.add("Missing value [" + i + "] : " + supplier);
                    }
                } catch (Exception exception) {
                    list.add("Invalid value [" + i + "]: " + supplier + ", message: " + exception.getMessage());
                }
            }

            return !list.isEmpty() ? DataResult.error(String.join("; ", list)) : DataResult.success(suppliers, Lifecycle.stable());
        };
    }

    public static <T> Function<Supplier<T>, DataResult<Supplier<T>>> createPresentValueChecker() {
        return supplier -> {
            try {
                if (supplier.get() == null) {
                    return DataResult.error("Missing value: " + supplier);
                }
            } catch (Exception exception) {
                return DataResult.error("Invalid value: " + supplier + ", message: " + exception.getMessage());
            }

            return DataResult.success(supplier, Lifecycle.stable());
        };
    }

    public static <A> Codec<A> method_39240(Supplier<Codec<A>> supplier) {
        return new Codecs.class_6739<>(supplier);
    }

    /**
     * An xor codec that only permits exactly one of the two data choices to be
     * present.
     * 
     * @see Codecs#xor(Codec, Codec)
     * @see com.mojang.serialization.codecs.EitherCodec
     */
    static final class Xor<F, S> implements Codec<Either<F, S>> {
        private final Codec<F> first;
        private final Codec<S> second;

        public Xor(Codec<F> first, Codec<S> second) {
            this.first = first;
            this.second = second;
        }

        @Override
        public <T> DataResult<Pair<Either<F, S>, T>> decode(DynamicOps<T> ops, T input) {
            DataResult<Pair<Either<F, S>, T>> dataResult = this.first.decode(ops, input).map(pair -> pair.mapFirst(Either::left));
            DataResult<Pair<Either<F, S>, T>> dataResult2 = this.second.decode(ops, input).map(pair -> pair.mapFirst(Either::right));
            Optional<Pair<Either<F, S>, T>> optional = dataResult.result();
            Optional<Pair<Either<F, S>, T>> optional2 = dataResult2.result();
            if (optional.isPresent() && optional2.isPresent()) {
                return DataResult.error(
                    "Both alternatives read successfully, can not pick the correct one; first: " + optional.get() + " second: " + optional2.get(),
                    optional.get()
                );
            } else {
                return optional.isPresent() ? dataResult : dataResult2;
            }
        }

        public <T> DataResult<T> encode(Either<F, S> either, DynamicOps<T> dynamicOps, T object) {
            return either.map(left -> this.first.encode((F)left, dynamicOps, object), right -> this.second.encode((S)right, dynamicOps, object));
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            } else if (o != null && this.getClass() == o.getClass()) {
                Codecs.Xor<?, ?> xor = (Codecs.Xor<?, ?>)o;
                return Objects.equals(this.first, xor.first) && Objects.equals(this.second, xor.second);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.first, this.second);
        }

        @Override
        public String toString() {
            return "XorCodec[" + this.first + ", " + this.second + "]";
        }
    }

    static final class class_6495<F, S> implements Codec<Either<F, S>> {
        private final Codec<F> field_34388;
        private final Codec<S> field_34389;

        public class_6495(Codec<F> codec, Codec<S> codec2) {
            this.field_34388 = codec;
            this.field_34389 = codec2;
        }

        @Override
        public <T> DataResult<Pair<Either<F, S>, T>> decode(DynamicOps<T> dynamicOps, T object) {
            DataResult<Pair<Either<F, S>, T>> dataResult = this.field_34388.decode(dynamicOps, object).map(pair -> pair.mapFirst(Either::left));
            if (!dataResult.error().isPresent()) {
                return dataResult;
            }

            DataResult<Pair<Either<F, S>, T>> dataResult2 = this.field_34389.decode(dynamicOps, object).map(pair -> pair.mapFirst(Either::right));
            return !dataResult2.error().isPresent() ? dataResult2 : dataResult.apply2((pair, pair2) -> pair2, dataResult2);
        }

        public <T> DataResult<T> encode(Either<F, S> either, DynamicOps<T> dynamicOps, T object) {
            return either.map(
                object2 -> this.field_34388.encode((F)object2, dynamicOps, object), object2 -> this.field_34389.encode((S)object2, dynamicOps, object)
            );
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                Codecs.class_6495<?, ?> codec = (Codecs.class_6495<?, ?>)object;
                return Objects.equals(this.field_34388, codec.field_34388) && Objects.equals(this.field_34389, codec.field_34389);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.field_34388, this.field_34389);
        }

        @Override
        public String toString() {
            return "EitherCodec[" + this.field_34388 + ", " + this.field_34389 + "]";
        }
    }

    record class_6739<A>(Supplier<Codec<A>> delegate) implements Codec {
        class_6739 {
            delegate = Suppliers.memoize(delegate::get);
        }

        @Override
        public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> dynamicOps, T object) {
            return this.delegate.get().decode(dynamicOps, object);
        }

        @Override
        public <T> DataResult<T> encode(A object, DynamicOps<T> dynamicOps, T object2) {
            return this.delegate.get().encode(object, dynamicOps, object2);
        }
    }
}

