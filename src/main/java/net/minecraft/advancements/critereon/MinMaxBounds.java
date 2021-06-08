package net.minecraft.advancements.critereon;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.util.GsonHelper;

public abstract class MinMaxBounds<T extends Number> {
    public static final SimpleCommandExceptionType ERROR_EMPTY = new SimpleCommandExceptionType(new TranslatableComponent("argument.range.empty"));
    public static final SimpleCommandExceptionType ERROR_SWAPPED = new SimpleCommandExceptionType(new TranslatableComponent("argument.range.swapped"));
    protected final T min;
    protected final T max;

    protected MinMaxBounds(@Nullable T number, @Nullable T number2) {
        this.min = number;
        this.max = number2;
    }

    @Nullable
    public T getMin() {
        return this.min;
    }

    @Nullable
    public T getMax() {
        return this.max;
    }

    public boolean isAny() {
        return this.min == null && this.max == null;
    }

    public JsonElement serializeToJson() {
        if (this.isAny()) {
            return JsonNull.INSTANCE;
        }

        if (this.min != null && this.min.equals(this.max)) {
            return new JsonPrimitive(this.min);
        }

        JsonObject jsonObject = new JsonObject();
        if (this.min != null) {
            jsonObject.addProperty("min", this.min);
        }

        if (this.max != null) {
            jsonObject.addProperty("max", this.max);
        }

        return jsonObject;
    }

    protected static <T extends Number, R extends MinMaxBounds<T>> R fromJson(
        @Nullable JsonElement element, R defaultValue, BiFunction<JsonElement, String, T> biFunction, MinMaxBounds.BoundsFactory<T, R> boundedFactory
    ) {
        if (element == null || element.isJsonNull()) {
            return defaultValue;
        } else if (GsonHelper.isNumberValue(element)) {
            T number = (T)biFunction.apply(element, "value");
            return boundedFactory.create(number, number);
        } else {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(element, "value");
            T number2 = jsonObject.has("min") ? biFunction.apply(jsonObject.get("min"), "min") : null;
            T number3 = jsonObject.has("max") ? biFunction.apply(jsonObject.get("max"), "max") : null;
            return boundedFactory.create(number2, number3);
        }
    }

    protected static <T extends Number, R extends MinMaxBounds<T>> R fromReader(
        StringReader reader,
        MinMaxBounds.BoundsFromReaderFactory<T, R> minMaxReader,
        Function<String, T> valueFunction,
        Supplier<DynamicCommandExceptionType> commandExceptionSupplier,
        Function<T, T> function
    ) throws CommandSyntaxException {
        if (!reader.canRead()) {
            throw ERROR_EMPTY.createWithContext(reader);
        }

        int i = reader.getCursor();

        try {
            T number = (T)optionallyFormat(readNumber(reader, valueFunction, commandExceptionSupplier), function);
            T number2;
            if (reader.canRead(2) && reader.peek() == '.' && reader.peek(1) == '.') {
                reader.skip();
                reader.skip();
                number2 = (T)optionallyFormat(readNumber(reader, valueFunction, commandExceptionSupplier), function);
                if (number == null && number2 == null) {
                    throw ERROR_EMPTY.createWithContext(reader);
                }
            } else {
                number2 = number;
            }

            if (number == null && number2 == null) {
                throw ERROR_EMPTY.createWithContext(reader);
            } else {
                return minMaxReader.create(reader, number, number2);
            }
        } catch (CommandSyntaxException commandSyntaxException) {
            reader.setCursor(i);
            throw new CommandSyntaxException(commandSyntaxException.getType(), commandSyntaxException.getRawMessage(), commandSyntaxException.getInput(), i);
        }
    }

    @Nullable
    private static <T extends Number> T readNumber(
        StringReader reader, Function<String, T> stringToValueFunction, Supplier<DynamicCommandExceptionType> commandExceptionSupplier
    ) throws CommandSyntaxException {
        int i = reader.getCursor();

        while (reader.canRead() && isAllowedInputChat(reader)) {
            reader.skip();
        }

        String string = reader.getString().substring(i, reader.getCursor());
        if (string.isEmpty()) {
            return null;
        }

        try {
            return stringToValueFunction.apply(string);
        } catch (NumberFormatException numberFormatException) {
            throw commandExceptionSupplier.get().createWithContext(reader, string);
        }
    }

    private static boolean isAllowedInputChat(StringReader reader) {
        char c = reader.peek();
        if ((c < '0' || c > '9') && c != '-') {
            return c != '.' ? false : !reader.canRead(2) || reader.peek(1) != '.';
        } else {
            return true;
        }
    }

    @Nullable
    private static <T> T optionallyFormat(@Nullable T value, Function<T, T> formatterFunction) {
        return value == null ? null : formatterFunction.apply(value);
    }

    @FunctionalInterface
    protected interface BoundsFactory<T extends Number, R extends MinMaxBounds<T>> {
        R create(@Nullable T number, @Nullable T number2);
    }

    @FunctionalInterface
    protected interface BoundsFromReaderFactory<T extends Number, R extends MinMaxBounds<T>> {
        R create(StringReader stringReader, @Nullable T number, @Nullable T number2) throws CommandSyntaxException;
    }

    public static class Doubles extends MinMaxBounds<Double> {
        public static final MinMaxBounds.Doubles ANY = new MinMaxBounds.Doubles(null, null);
        private final Double minSq;
        private final Double maxSq;

        private static MinMaxBounds.Doubles create(StringReader stringReader, @Nullable Double double_, @Nullable Double double_2) throws CommandSyntaxException {
            if (double_ != null && double_2 != null && double_ > double_2) {
                throw ERROR_SWAPPED.createWithContext(stringReader);
            } else {
                return new MinMaxBounds.Doubles(double_, double_2);
            }
        }

        @Nullable
        private static Double squareOpt(@Nullable Double double_) {
            return double_ == null ? null : double_ * double_;
        }

        private Doubles(@Nullable Double double_, @Nullable Double double_2) {
            super(double_, double_2);
            this.minSq = squareOpt(double_);
            this.maxSq = squareOpt(double_2);
        }

        public static MinMaxBounds.Doubles exactly(double d) {
            return new MinMaxBounds.Doubles(d, d);
        }

        public static MinMaxBounds.Doubles between(double d, double e) {
            return new MinMaxBounds.Doubles(d, e);
        }

        public static MinMaxBounds.Doubles atLeast(double d) {
            return new MinMaxBounds.Doubles(d, null);
        }

        public static MinMaxBounds.Doubles atMost(double d) {
            return new MinMaxBounds.Doubles(null, d);
        }

        public boolean matches(double d) {
            return this.min != null && this.min > d ? false : this.max == null || !(this.max < d);
        }

        public boolean matchesSqr(double d) {
            return this.minSq != null && this.minSq > d ? false : this.maxSq == null || !(this.maxSq < d);
        }

        public static MinMaxBounds.Doubles fromJson(@Nullable JsonElement jsonElement) {
            return fromJson(jsonElement, ANY, GsonHelper::convertToDouble, MinMaxBounds.Doubles::new);
        }

        public static MinMaxBounds.Doubles fromReader(StringReader stringReader) throws CommandSyntaxException {
            return fromReader(stringReader, double_ -> double_);
        }

        public static MinMaxBounds.Doubles fromReader(StringReader stringReader, Function<Double, Double> function) throws CommandSyntaxException {
            return fromReader(
                stringReader, MinMaxBounds.Doubles::create, Double::parseDouble, CommandSyntaxException.BUILT_IN_EXCEPTIONS::readerInvalidDouble, function
            );
        }
    }

    public static class Ints extends MinMaxBounds<Integer> {
        public static final MinMaxBounds.Ints ANY = new MinMaxBounds.Ints(null, null);
        private final Long minSq;
        private final Long maxSq;

        private static MinMaxBounds.Ints create(StringReader reader, @Nullable Integer min, @Nullable Integer max) throws CommandSyntaxException {
            if (min != null && max != null && min > max) {
                throw ERROR_SWAPPED.createWithContext(reader);
            } else {
                return new MinMaxBounds.Ints(min, max);
            }
        }

        @Nullable
        private static Long squareOpt(@Nullable Integer value) {
            return value == null ? null : value.longValue() * value.longValue();
        }

        private Ints(@Nullable Integer integer, @Nullable Integer integer2) {
            super(integer, integer2);
            this.minSq = squareOpt(integer);
            this.maxSq = squareOpt(integer2);
        }

        public static MinMaxBounds.Ints exactly(int value) {
            return new MinMaxBounds.Ints(value, value);
        }

        public static MinMaxBounds.Ints between(int i, int j) {
            return new MinMaxBounds.Ints(i, j);
        }

        public static MinMaxBounds.Ints atLeast(int value) {
            return new MinMaxBounds.Ints(value, null);
        }

        public static MinMaxBounds.Ints atMost(int i) {
            return new MinMaxBounds.Ints(null, i);
        }

        public boolean matches(int value) {
            return this.min != null && this.min > value ? false : this.max == null || this.max >= value;
        }

        public boolean matchesSqr(long l) {
            return this.minSq != null && this.minSq > l ? false : this.maxSq == null || this.maxSq >= l;
        }

        public static MinMaxBounds.Ints fromJson(@Nullable JsonElement element) {
            return fromJson(element, ANY, GsonHelper::convertToInt, MinMaxBounds.Ints::new);
        }

        public static MinMaxBounds.Ints fromReader(StringReader reader) throws CommandSyntaxException {
            return fromReader(reader, integer -> integer);
        }

        public static MinMaxBounds.Ints fromReader(StringReader reader, Function<Integer, Integer> valueFunction) throws CommandSyntaxException {
            return fromReader(reader, MinMaxBounds.Ints::create, Integer::parseInt, CommandSyntaxException.BUILT_IN_EXCEPTIONS::readerInvalidInt, valueFunction);
        }
    }
}

