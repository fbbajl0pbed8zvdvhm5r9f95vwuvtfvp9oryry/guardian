package net.minecraft.predicate;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public interface NumberRange<T extends Number & Comparable<T>> {
    SimpleCommandExceptionType EXCEPTION_EMPTY = new SimpleCommandExceptionType(Text.translatable("argument.range.empty"));
    SimpleCommandExceptionType EXCEPTION_SWAPPED = new SimpleCommandExceptionType(Text.translatable("argument.range.swapped"));

    NumberRange.class_11893<T> bounds();

    default Optional<T> method_74106() {
        return this.bounds().min;
    }

    default Optional<T> method_74107() {
        return this.bounds().max;
    }

    default boolean isDummy() {
        return this.bounds().method_74108();
    }

    record DoubleRange(NumberRange.class_11893<Double> bounds, NumberRange.class_11893<Double> boundsSqr) implements NumberRange<Double> {
        public static final NumberRange.DoubleRange ANY = new NumberRange.DoubleRange(NumberRange.class_11893.method_74127());
        public static final Codec<NumberRange.DoubleRange> CODEC = NumberRange.class_11893.method_74113(Codec.DOUBLE)
            .validate(NumberRange.class_11893::method_74120)
            .xmap(NumberRange.DoubleRange::new, NumberRange.DoubleRange::bounds);
        public static final PacketCodec<ByteBuf, NumberRange.DoubleRange> PACKET_CODEC = NumberRange.class_11893.method_74109(PacketCodecs.DOUBLE)
            .xmap(NumberRange.DoubleRange::new, NumberRange.DoubleRange::bounds);

        private DoubleRange(NumberRange.class_11893<Double> record) {
            this(record, record.method_74119(MathHelper::square));
        }

        public static NumberRange.DoubleRange exactly(double value) {
            return new NumberRange.DoubleRange(NumberRange.class_11893.method_74116(value));
        }

        public static NumberRange.DoubleRange between(double min, double max) {
            return new NumberRange.DoubleRange(NumberRange.class_11893.method_74117(min, max));
        }

        public static NumberRange.DoubleRange atLeast(double value) {
            return new NumberRange.DoubleRange(NumberRange.class_11893.method_74123(value));
        }

        public static NumberRange.DoubleRange atMost(double value) {
            return new NumberRange.DoubleRange(NumberRange.class_11893.method_74125(value));
        }

        public boolean test(double value) {
            return this.bounds.min.isPresent() && this.bounds.min.get() > value ? false : this.bounds.max.isEmpty() || !(this.bounds.max.get() < value);
        }

        public boolean testSqrt(double value) {
            return this.boundsSqr.min.isPresent() && this.boundsSqr.min.get() > value
                ? false
                : this.boundsSqr.max.isEmpty() || !(this.boundsSqr.max.get() < value);
        }

        public static NumberRange.DoubleRange parse(StringReader reader) throws CommandSyntaxException {
            int i = reader.getCursor();
            NumberRange.class_11893<Double> record = NumberRange.class_11893.method_74111(
                reader, Double::parseDouble, CommandSyntaxException.BUILT_IN_EXCEPTIONS::readerInvalidDouble
            );
            if (record.method_74124()) {
                reader.setCursor(i);
                throw EXCEPTION_SWAPPED.createWithContext(reader);
            } else {
                return new NumberRange.DoubleRange(record);
            }
        }
    }

    record IntRange(NumberRange.class_11893<Integer> bounds, NumberRange.class_11893<Long> boundsSqr) implements NumberRange<Integer> {
        public static final NumberRange.IntRange ANY = new NumberRange.IntRange(NumberRange.class_11893.method_74127());
        public static final Codec<NumberRange.IntRange> CODEC = NumberRange.class_11893.method_74113(Codec.INT)
            .validate(NumberRange.class_11893::method_74120)
            .xmap(NumberRange.IntRange::new, NumberRange.IntRange::bounds);
        public static final PacketCodec<ByteBuf, NumberRange.IntRange> PACKET_CODEC = NumberRange.class_11893.method_74109(PacketCodecs.INTEGER)
            .xmap(NumberRange.IntRange::new, NumberRange.IntRange::bounds);

        private IntRange(NumberRange.class_11893<Integer> record) {
            this(record, record.method_74119(i -> MathHelper.square(i.longValue())));
        }

        public static NumberRange.IntRange exactly(int value) {
            return new NumberRange.IntRange(NumberRange.class_11893.method_74116(value));
        }

        public static NumberRange.IntRange between(int min, int max) {
            return new NumberRange.IntRange(NumberRange.class_11893.method_74117(min, max));
        }

        public static NumberRange.IntRange atLeast(int value) {
            return new NumberRange.IntRange(NumberRange.class_11893.method_74123(value));
        }

        public static NumberRange.IntRange atMost(int value) {
            return new NumberRange.IntRange(NumberRange.class_11893.method_74125(value));
        }

        public boolean test(int value) {
            return this.bounds.min.isPresent() && this.bounds.min.get() > value ? false : this.bounds.max.isEmpty() || this.bounds.max.get() >= value;
        }

        public boolean testSqrt(long value) {
            return this.boundsSqr.min.isPresent() && this.boundsSqr.min.get() > value
                ? false
                : this.boundsSqr.max.isEmpty() || this.boundsSqr.max.get() >= value;
        }

        public static NumberRange.IntRange parse(StringReader reader) throws CommandSyntaxException {
            int i = reader.getCursor();
            NumberRange.class_11893<Integer> record = NumberRange.class_11893.method_74111(
                reader, Integer::parseInt, CommandSyntaxException.BUILT_IN_EXCEPTIONS::readerInvalidInt
            );
            if (record.method_74124()) {
                reader.setCursor(i);
                throw EXCEPTION_SWAPPED.createWithContext(reader);
            } else {
                return new NumberRange.IntRange(record);
            }
        }
    }

    record class_11893<T extends Number & Comparable<T>>(Optional<T> min, Optional<T> max) {
        public boolean method_74108() {
            return this.min().isEmpty() && this.max().isEmpty();
        }

        public DataResult<NumberRange.class_11893<T>> method_74120() {
            return this.method_74124()
                ? DataResult.error(() -> "Swapped bounds in range: " + this.min() + " is higher than " + this.max())
                : DataResult.success(this);
        }

        public boolean method_74124() {
            return this.min.isPresent() && this.max.isPresent() && this.min.get().compareTo(this.max.get()) > 0;
        }

        public Optional<T> method_74126() {
            Optional<T> optional = this.min();
            Optional<T> optional2 = this.max();
            return optional.equals(optional2) ? optional : Optional.empty();
        }

        public static <T extends Number & Comparable<T>> NumberRange.class_11893<T> method_74127() {
            return new NumberRange.class_11893<>(Optional.empty(), Optional.empty());
        }

        public static <T extends Number & Comparable<T>> NumberRange.class_11893<T> method_74116(T number) {
            Optional<T> optional = Optional.of(number);
            return new NumberRange.class_11893<>(optional, optional);
        }

        public static <T extends Number & Comparable<T>> NumberRange.class_11893<T> method_74117(T number, T number2) {
            return new NumberRange.class_11893<>(Optional.of(number), Optional.of(number2));
        }

        public static <T extends Number & Comparable<T>> NumberRange.class_11893<T> method_74123(T number) {
            return new NumberRange.class_11893<>(Optional.of(number), Optional.empty());
        }

        public static <T extends Number & Comparable<T>> NumberRange.class_11893<T> method_74125(T number) {
            return new NumberRange.class_11893<>(Optional.empty(), Optional.of(number));
        }

        public <U extends Number & Comparable<U>> NumberRange.class_11893<U> method_74119(Function<T, U> function) {
            return new NumberRange.class_11893<>(this.min.map(function), this.max.map(function));
        }

        static <T extends Number & Comparable<T>> Codec<NumberRange.class_11893<T>> method_74113(Codec<T> codec) {
            Codec<NumberRange.class_11893<T>> codec2 = RecordCodecBuilder.create(
                instance -> instance.group(
                        codec.optionalFieldOf("min").forGetter(NumberRange.class_11893::min),
                        codec.optionalFieldOf("max").forGetter(NumberRange.class_11893::max)
                    )
                    .apply(instance, NumberRange.class_11893::new)
            );
            return Codec.either(codec2, codec).xmap(either -> either.map(record -> record, object -> method_74116((T)object)), record -> {
                Optional<T> optional = record.method_74126();
                return optional.isPresent() ? Either.right(optional.get()) : Either.left((NumberRange.class_11893<T>)record);
            });
        }

        static <B extends ByteBuf, T extends Number & Comparable<T>> PacketCodec<B, NumberRange.class_11893<T>> method_74109(
            final PacketCodec<B, T> packetCodec
        ) {
            return new PacketCodec<B, NumberRange.class_11893<T>>() {
                private static final int field_56292 = 1;
                private static final int field_56289 = 2;

                public NumberRange.class_11893<T> decode(B byteBuf) {
                    byte b = byteBuf.readByte();
                    Optional<T> optional = (b & 1) != 0 ? Optional.of(packetCodec.decode(byteBuf)) : Optional.empty();
                    Optional<T> optional2 = (b & 2) != 0 ? Optional.of(packetCodec.decode(byteBuf)) : Optional.empty();
                    return new NumberRange.class_11893<>(optional, optional2);
                }

                public void encode(B byteBuf, NumberRange.class_11893<T> record) {
                    Optional<T> optional = record.min();
                    Optional<T> optional2 = record.max();
                    byteBuf.writeByte((optional.isPresent() ? 1 : 0) | (optional2.isPresent() ? 2 : 0));
                    optional.ifPresent(number -> packetCodec.encode(byteBuf, (T)number));
                    optional2.ifPresent(number -> packetCodec.encode(byteBuf, (T)number));
                }
            };
        }

        public static <T extends Number & Comparable<T>> NumberRange.class_11893<T> method_74111(
            StringReader stringReader, Function<String, T> function, Supplier<DynamicCommandExceptionType> supplier
        ) throws CommandSyntaxException {
            if (!stringReader.canRead()) {
                throw NumberRange.EXCEPTION_EMPTY.createWithContext(stringReader);
            }

            int i = stringReader.getCursor();

            try {
                Optional<T> optional = method_74121(stringReader, function, supplier);
                Optional<T> optional2;
                if (stringReader.canRead(2) && stringReader.peek() == '.' && stringReader.peek(1) == '.') {
                    stringReader.skip();
                    stringReader.skip();
                    optional2 = method_74121(stringReader, function, supplier);
                } else {
                    optional2 = optional;
                }

                if (optional.isEmpty() && optional2.isEmpty()) {
                    throw NumberRange.EXCEPTION_EMPTY.createWithContext(stringReader);
                } else {
                    return new NumberRange.class_11893<>(optional, optional2);
                }
            } catch (CommandSyntaxException commandSyntaxException) {
                stringReader.setCursor(i);
                throw new CommandSyntaxException(commandSyntaxException.getType(), commandSyntaxException.getRawMessage(), commandSyntaxException.getInput(), i);
            }
        }

        private static <T extends Number> Optional<T> method_74121(
            StringReader stringReader, Function<String, T> function, Supplier<DynamicCommandExceptionType> supplier
        ) throws CommandSyntaxException {
            int i = stringReader.getCursor();

            while (stringReader.canRead() && method_74110(stringReader)) {
                stringReader.skip();
            }

            String string = stringReader.getString().substring(i, stringReader.getCursor());
            if (string.isEmpty()) {
                return Optional.empty();
            }

            try {
                return Optional.of(function.apply(string));
            } catch (NumberFormatException numberFormatException) {
                throw supplier.get().createWithContext(stringReader, string);
            }
        }

        private static boolean method_74110(StringReader stringReader) {
            char c = stringReader.peek();
            if ((c < '0' || c > '9') && c != '-') {
                return c != '.' ? false : !stringReader.canRead(2) || stringReader.peek(1) != '.';
            } else {
                return true;
            }
        }
    }

    record class_11894(NumberRange.class_11893<Float> bounds) implements NumberRange<Float> {
        public static final NumberRange.class_11894 field_62527 = new NumberRange.class_11894(NumberRange.class_11893.method_74127());
        public static final Codec<NumberRange.class_11894> field_62528 = NumberRange.class_11893.method_74113(Codec.FLOAT)
            .xmap(NumberRange.class_11894::new, NumberRange.class_11894::bounds);
        public static final PacketCodec<ByteBuf, NumberRange.class_11894> field_62529 = NumberRange.class_11893.method_74109(PacketCodecs.FLOAT)
            .xmap(NumberRange.class_11894::new, NumberRange.class_11894::bounds);

        public static NumberRange.class_11894 method_74129(StringReader stringReader) throws CommandSyntaxException {
            NumberRange.class_11893<Float> record = NumberRange.class_11893.method_74111(
                stringReader, Float::parseFloat, CommandSyntaxException.BUILT_IN_EXCEPTIONS::readerInvalidFloat
            );
            return new NumberRange.class_11894(record);
        }
    }
}

