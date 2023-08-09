package net.minecraft.advancements.critereon;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonParseException;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.BuiltInExceptionProvider;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.datafixers.Products;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;

public interface MinMaxBounds<T extends Number> {
    SimpleCommandExceptionType ERROR_EMPTY = new SimpleCommandExceptionType(Component.translatable("argument.range.empty"));
    SimpleCommandExceptionType ERROR_SWAPPED = new SimpleCommandExceptionType(Component.translatable("argument.range.swapped"));

    Optional<T> min();

    Optional<T> max();

    default boolean isAny() {
        return this.min().isEmpty() && this.max().isEmpty();
    }

    default Optional<T> unwrapPoint() {
        Optional<T> optional = this.min();
        Optional<T> optional2 = this.max();
        return optional.equals(optional2) ? optional : Optional.empty();
    }

    static <T extends Number, R extends MinMaxBounds<T>> Codec<R> createCodec(Codec<T> codec, BoundsFactory<T, R> boundsFactory) {
        Codec<R> codec2 = RecordCodecBuilder.create((instance) -> {
            Products.P2 var10000 = instance.group(ExtraCodecs.strictOptionalField(codec, "min").forGetter(MinMaxBounds::min), ExtraCodecs.strictOptionalField(codec, "max").forGetter(MinMaxBounds::max));
            Objects.requireNonNull(boundsFactory);
            return var10000.apply(instance, (BiFunction)(boundsFactory::create));
        });
        return Codec.either(codec2, codec).xmap((either) -> {
            return (MinMaxBounds)either.map((minMaxBounds) -> {
                return minMaxBounds;
            }, (number) -> {
                return boundsFactory.create(Optional.of(number), Optional.of(number));
            });
        }, (minMaxBounds) -> {
            Optional<T> optional = minMaxBounds.unwrapPoint();
            return optional.isPresent() ? Either.right((Number)optional.get()) : Either.left(minMaxBounds);
        });
    }

    static <T extends Number, R extends MinMaxBounds<T>> R fromReader(StringReader stringReader, BoundsFromReaderFactory<T, R> boundsFromReaderFactory, Function<String, T> function, Supplier<DynamicCommandExceptionType> supplier, Function<T, T> function2) throws CommandSyntaxException {
        if (!stringReader.canRead()) {
            throw ERROR_EMPTY.createWithContext(stringReader);
        } else {
            int i = stringReader.getCursor();

            try {
                Optional<T> optional = readNumber(stringReader, function, supplier).map(function2);
                Optional optional3;
                if (stringReader.canRead(2) && stringReader.peek() == '.' && stringReader.peek(1) == '.') {
                    stringReader.skip();
                    stringReader.skip();
                    optional3 = readNumber(stringReader, function, supplier).map(function2);
                    if (optional.isEmpty() && optional3.isEmpty()) {
                        throw ERROR_EMPTY.createWithContext(stringReader);
                    }
                } else {
                    optional3 = optional;
                }

                if (optional.isEmpty() && optional3.isEmpty()) {
                    throw ERROR_EMPTY.createWithContext(stringReader);
                } else {
                    return boundsFromReaderFactory.create(stringReader, optional, optional3);
                }
            } catch (CommandSyntaxException var8) {
                stringReader.setCursor(i);
                throw new CommandSyntaxException(var8.getType(), var8.getRawMessage(), var8.getInput(), i);
            }
        }
    }

    private static <T extends Number> Optional<T> readNumber(StringReader stringReader, Function<String, T> function, Supplier<DynamicCommandExceptionType> supplier) throws CommandSyntaxException {
        int i = stringReader.getCursor();

        while(stringReader.canRead() && isAllowedInputChat(stringReader)) {
            stringReader.skip();
        }

        String string = stringReader.getString().substring(i, stringReader.getCursor());
        if (string.isEmpty()) {
            return Optional.empty();
        } else {
            try {
                return Optional.of((Number)function.apply(string));
            } catch (NumberFormatException var6) {
                throw ((DynamicCommandExceptionType)supplier.get()).createWithContext(stringReader, string);
            }
        }
    }

    private static boolean isAllowedInputChat(StringReader stringReader) {
        char c = stringReader.peek();
        if ((c < '0' || c > '9') && c != '-') {
            if (c != '.') {
                return false;
            } else {
                return !stringReader.canRead(2) || stringReader.peek(1) != '.';
            }
        } else {
            return true;
        }
    }

    @FunctionalInterface
    public interface BoundsFactory<T extends Number, R extends MinMaxBounds<T>> {
        R create(Optional<T> var1, Optional<T> var2);
    }

    @FunctionalInterface
    public interface BoundsFromReaderFactory<T extends Number, R extends MinMaxBounds<T>> {
        R create(StringReader var1, Optional<T> var2, Optional<T> var3) throws CommandSyntaxException;
    }

    public static record Doubles(Optional<Double> min, Optional<Double> max, Optional<Double> minSq, Optional<Double> maxSq) implements MinMaxBounds<Double> {
        public static final Doubles ANY = new Doubles(Optional.empty(), Optional.empty());
        public static final Codec<Doubles> CODEC;

        private Doubles(Optional<Double> optional, Optional<Double> optional2) {
            this(optional, optional2, squareOpt(optional), squareOpt(optional2));
        }

        public Doubles(Optional<Double> optional, Optional<Double> optional2, Optional<Double> optional3, Optional<Double> optional4) {
            this.min = optional;
            this.max = optional2;
            this.minSq = optional3;
            this.maxSq = optional4;
        }

        private static Doubles create(StringReader stringReader, Optional<Double> optional, Optional<Double> optional2) throws CommandSyntaxException {
            if (optional.isPresent() && optional2.isPresent() && (Double)optional.get() > (Double)optional2.get()) {
                throw ERROR_SWAPPED.createWithContext(stringReader);
            } else {
                return new Doubles(optional, optional2);
            }
        }

        private static Optional<Double> squareOpt(Optional<Double> optional) {
            return optional.map((double_) -> {
                return double_ * double_;
            });
        }

        public static Doubles exactly(double d) {
            return new Doubles(Optional.of(d), Optional.of(d));
        }

        public static Doubles between(double d, double e) {
            return new Doubles(Optional.of(d), Optional.of(e));
        }

        public static Doubles atLeast(double d) {
            return new Doubles(Optional.of(d), Optional.empty());
        }

        public static Doubles atMost(double d) {
            return new Doubles(Optional.empty(), Optional.of(d));
        }

        public boolean matches(double d) {
            if (this.min.isPresent() && (Double)this.min.get() > d) {
                return false;
            } else {
                return this.max.isEmpty() || !((Double)this.max.get() < d);
            }
        }

        public boolean matchesSqr(double d) {
            if (this.minSq.isPresent() && (Double)this.minSq.get() > d) {
                return false;
            } else {
                return this.maxSq.isEmpty() || !((Double)this.maxSq.get() < d);
            }
        }

        public static Doubles fromJson(@Nullable JsonElement jsonElement) {
            return jsonElement != null && !jsonElement.isJsonNull() ? (Doubles)Util.getOrThrow(CODEC.parse(JsonOps.INSTANCE, jsonElement), JsonParseException::new) : ANY;
        }

        public JsonElement serializeToJson() {
            return (JsonElement)(this.isAny() ? JsonNull.INSTANCE : (JsonElement)Util.getOrThrow(CODEC.encodeStart(JsonOps.INSTANCE, this), IllegalStateException::new));
        }

        public static Doubles fromReader(StringReader stringReader) throws CommandSyntaxException {
            return fromReader(stringReader, (double_) -> {
                return double_;
            });
        }

        public static Doubles fromReader(StringReader stringReader, Function<Double, Double> function) throws CommandSyntaxException {
            BoundsFromReaderFactory var10001 = Doubles::create;
            Function var10002 = Double::parseDouble;
            BuiltInExceptionProvider var10003 = CommandSyntaxException.BUILT_IN_EXCEPTIONS;
            Objects.requireNonNull(var10003);
            return (Doubles)MinMaxBounds.fromReader(stringReader, var10001, var10002, var10003::readerInvalidDouble, function);
        }

        public Optional<Double> min() {
            return this.min;
        }

        public Optional<Double> max() {
            return this.max;
        }

        public Optional<Double> minSq() {
            return this.minSq;
        }

        public Optional<Double> maxSq() {
            return this.maxSq;
        }

        static {
            CODEC = MinMaxBounds.createCodec(Codec.DOUBLE, Doubles::new);
        }
    }

    public static record Ints(Optional<Integer> min, Optional<Integer> max, Optional<Long> minSq, Optional<Long> maxSq) implements MinMaxBounds<Integer> {
        public static final Ints ANY = new Ints(Optional.empty(), Optional.empty());
        public static final Codec<Ints> CODEC;

        private Ints(Optional<Integer> optional, Optional<Integer> optional2) {
            this(optional, optional2, optional.map((integer) -> {
                return integer.longValue() * integer.longValue();
            }), squareOpt(optional2));
        }

        public Ints(Optional<Integer> optional, Optional<Integer> optional2, Optional<Long> optional3, Optional<Long> optional4) {
            this.min = optional;
            this.max = optional2;
            this.minSq = optional3;
            this.maxSq = optional4;
        }

        private static Ints create(StringReader stringReader, Optional<Integer> optional, Optional<Integer> optional2) throws CommandSyntaxException {
            if (optional.isPresent() && optional2.isPresent() && (Integer)optional.get() > (Integer)optional2.get()) {
                throw ERROR_SWAPPED.createWithContext(stringReader);
            } else {
                return new Ints(optional, optional2);
            }
        }

        private static Optional<Long> squareOpt(Optional<Integer> optional) {
            return optional.map((integer) -> {
                return integer.longValue() * integer.longValue();
            });
        }

        public static Ints exactly(int i) {
            return new Ints(Optional.of(i), Optional.of(i));
        }

        public static Ints between(int i, int j) {
            return new Ints(Optional.of(i), Optional.of(j));
        }

        public static Ints atLeast(int i) {
            return new Ints(Optional.of(i), Optional.empty());
        }

        public static Ints atMost(int i) {
            return new Ints(Optional.empty(), Optional.of(i));
        }

        public boolean matches(int i) {
            if (this.min.isPresent() && (Integer)this.min.get() > i) {
                return false;
            } else {
                return this.max.isEmpty() || (Integer)this.max.get() >= i;
            }
        }

        public boolean matchesSqr(long l) {
            if (this.minSq.isPresent() && (Long)this.minSq.get() > l) {
                return false;
            } else {
                return this.maxSq.isEmpty() || (Long)this.maxSq.get() >= l;
            }
        }

        public static Ints fromJson(@Nullable JsonElement jsonElement) {
            return jsonElement != null && !jsonElement.isJsonNull() ? (Ints)Util.getOrThrow(CODEC.parse(JsonOps.INSTANCE, jsonElement), JsonParseException::new) : ANY;
        }

        public JsonElement serializeToJson() {
            return (JsonElement)(this.isAny() ? JsonNull.INSTANCE : (JsonElement)Util.getOrThrow(CODEC.encodeStart(JsonOps.INSTANCE, this), IllegalStateException::new));
        }

        public static Ints fromReader(StringReader stringReader) throws CommandSyntaxException {
            return fromReader(stringReader, (integer) -> {
                return integer;
            });
        }

        public static Ints fromReader(StringReader stringReader, Function<Integer, Integer> function) throws CommandSyntaxException {
            BoundsFromReaderFactory var10001 = Ints::create;
            Function var10002 = Integer::parseInt;
            BuiltInExceptionProvider var10003 = CommandSyntaxException.BUILT_IN_EXCEPTIONS;
            Objects.requireNonNull(var10003);
            return (Ints)MinMaxBounds.fromReader(stringReader, var10001, var10002, var10003::readerInvalidInt, function);
        }

        public Optional<Integer> min() {
            return this.min;
        }

        public Optional<Integer> max() {
            return this.max;
        }

        public Optional<Long> minSq() {
            return this.minSq;
        }

        public Optional<Long> maxSq() {
            return this.maxSq;
        }

        static {
            CODEC = MinMaxBounds.createCodec(Codec.INT, Ints::new);
        }
    }
}

