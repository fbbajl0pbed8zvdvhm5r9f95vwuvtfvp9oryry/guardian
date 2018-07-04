package net.minecraft.advancement.criterion;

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
import net.minecraft.text.TranslatableText;
import net.minecraft.util.JsonUtils;

public abstract class NumberPredicate<T extends Number> {
    public static final SimpleCommandExceptionType EMPTY_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.range.empty"));
    public static final SimpleCommandExceptionType DECIMAL_NOT_ALLOWED_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("argument.range.swapped")
    );
    protected final T min;
    protected final T max;

    protected NumberPredicate(@Nullable T number, @Nullable T number2) {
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

    public JsonElement toJson() {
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
            jsonObject.addProperty("max", this.min);
        }

        return jsonObject;
    }

    protected static <T extends Number, R extends NumberPredicate<T>> R fromJson(
        @Nullable JsonElement jsonElement, R numberPredicate, BiFunction<JsonElement, String, T> biFunction, NumberPredicate.Factory<T, R> factory
    ) {
        if (jsonElement == null || jsonElement.isJsonNull()) {
            return numberPredicate;
        } else if (JsonUtils.isNumber(jsonElement)) {
            T number = (T)biFunction.apply(jsonElement, "value");
            return factory.create(number, number);
        } else {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "value");
            T number2 = jsonObject.has("min") ? biFunction.apply(jsonObject.get("min"), "min") : null;
            T number3 = jsonObject.has("max") ? biFunction.apply(jsonObject.get("max"), "max") : null;
            return factory.create(number2, number3);
        }
    }

    protected static <T extends Number, R extends NumberPredicate<T>> R fromString(
        StringReader stringReader,
        NumberPredicate.FactoryFromString<T, R> factoryFromString,
        Function<String, T> function,
        Supplier<DynamicCommandExceptionType> supplier,
        Function<T, T> function2
    ) throws CommandSyntaxException {
        if (!stringReader.canRead()) {
            throw EMPTY_EXCEPTION.createWithContext(stringReader);
        }

        int i = stringReader.getCursor();

        try {
            T number = (T)process(valueFromString(stringReader, function, supplier), function2);
            T number2;
            if (stringReader.canRead(2) && stringReader.peek() == '.' && stringReader.peek(1) == '.') {
                stringReader.skip();
                stringReader.skip();
                number2 = (T)process(valueFromString(stringReader, function, supplier), function2);
                if (number == null && number2 == null) {
                    throw EMPTY_EXCEPTION.createWithContext(stringReader);
                }
            } else {
                number2 = number;
            }

            if (number == null && number2 == null) {
                throw EMPTY_EXCEPTION.createWithContext(stringReader);
            } else {
                return factoryFromString.create(stringReader, number, number2);
            }
        } catch (CommandSyntaxException commandSyntaxException) {
            stringReader.setCursor(i);
            throw new CommandSyntaxException(commandSyntaxException.getType(), commandSyntaxException.getRawMessage(), commandSyntaxException.getInput(), i);
        }
    }

    @Nullable
    private static <T extends Number> T valueFromString(StringReader stringReader, Function<String, T> function, Supplier<DynamicCommandExceptionType> supplier) throws CommandSyntaxException {
        int i = stringReader.getCursor();

        while (stringReader.canRead() && isValidInput(stringReader)) {
            stringReader.skip();
        }

        String string = stringReader.getString().substring(i, stringReader.getCursor());
        if (string.isEmpty()) {
            return null;
        }

        try {
            return function.apply(string);
        } catch (NumberFormatException numberFormatException) {
            throw supplier.get().createWithContext(stringReader, string);
        }
    }

    private static boolean isValidInput(StringReader stringReader) {
        char c = stringReader.peek();
        if ((c < '0' || c > '9') && c != '-') {
            return c != '.' ? false : !stringReader.canRead(2) || stringReader.peek(1) != '.';
        } else {
            return true;
        }
    }

    @Nullable
    private static <T> T process(@Nullable T object, Function<T, T> function) {
        return object == null ? null : function.apply(object);
    }

    @FunctionalInterface
    public interface Factory<T extends Number, R extends NumberPredicate<T>> {
        R create(@Nullable T number, @Nullable T number2);
    }

    @FunctionalInterface
    public interface FactoryFromString<T extends Number, R extends NumberPredicate<T>> {
        R create(StringReader stringReader, @Nullable T number, @Nullable T number2) throws CommandSyntaxException;
    }

    public static class Floats extends NumberPredicate<Float> {
        public static final NumberPredicate.Floats ANY = new NumberPredicate.Floats(null, null);
        private final Double min;
        private final Double max;

        private static NumberPredicate.Floats create(StringReader stringReader, @Nullable Float float_, @Nullable Float float_2) throws CommandSyntaxException {
            if (float_ != null && float_2 != null && float_ > float_2) {
                throw DECIMAL_NOT_ALLOWED_EXCEPTION.createWithContext(stringReader);
            } else {
                return new NumberPredicate.Floats(float_, float_2);
            }
        }

        @Nullable
        private static Double square(@Nullable Float float_) {
            return float_ == null ? null : float_.doubleValue() * float_.doubleValue();
        }

        private Floats(@Nullable Float float_, @Nullable Float float_2) {
            super(float_, float_2);
            this.min = square(float_);
            this.max = square(float_2);
        }

        public static NumberPredicate.Floats ofAtLeast(float f) {
            return new NumberPredicate.Floats(f, null);
        }

        public boolean test(float f) {
            return this.min != null && this.min > f ? false : this.max == null || !(this.max < f);
        }

        public boolean test(double d) {
            return this.min != null && this.min > d ? false : this.max == null || !(this.max < d);
        }

        public static NumberPredicate.Floats fromJson(@Nullable JsonElement jsonElement) {
            return fromJson(jsonElement, ANY, JsonUtils::asFloat, NumberPredicate.Floats::new);
        }

        public static NumberPredicate.Floats fromString(StringReader stringReader) throws CommandSyntaxException {
            return fromString(stringReader, float_ -> float_);
        }

        public static NumberPredicate.Floats fromString(StringReader stringReader, Function<Float, Float> function) throws CommandSyntaxException {
            return fromString(
                stringReader, NumberPredicate.Floats::create, Float::parseFloat, CommandSyntaxException.BUILT_IN_EXCEPTIONS::readerInvalidFloat, function
            );
        }
    }

    public static class Ints extends NumberPredicate<Integer> {
        public static final NumberPredicate.Ints ANY = new NumberPredicate.Ints(null, null);
        private final Long minSquared;
        private final Long maxSquared;

        private static NumberPredicate.Ints create(StringReader stringReader, @Nullable Integer integer, @Nullable Integer integer2) throws CommandSyntaxException {
            if (integer != null && integer2 != null && integer > integer2) {
                throw DECIMAL_NOT_ALLOWED_EXCEPTION.createWithContext(stringReader);
            } else {
                return new NumberPredicate.Ints(integer, integer2);
            }
        }

        @Nullable
        private static Long square(@Nullable Integer integer) {
            return integer == null ? null : integer.longValue() * integer.longValue();
        }

        private Ints(@Nullable Integer integer, @Nullable Integer integer2) {
            super(integer, integer2);
            this.minSquared = square(integer);
            this.maxSquared = square(integer2);
        }

        public static NumberPredicate.Ints of(int i) {
            return new NumberPredicate.Ints(i, i);
        }

        public static NumberPredicate.Ints ofAtLeast(int i) {
            return new NumberPredicate.Ints(i, null);
        }

        public boolean test(int i) {
            return this.min != null && this.min > i ? false : this.max == null || this.max >= i;
        }

        public static NumberPredicate.Ints fromJson(@Nullable JsonElement jsonElement) {
            return fromJson(jsonElement, ANY, JsonUtils::asInteger, NumberPredicate.Ints::new);
        }

        public static NumberPredicate.Ints fromString(StringReader stringReader) throws CommandSyntaxException {
            return fromString(stringReader, integer -> integer);
        }

        public static NumberPredicate.Ints fromString(StringReader stringReader, Function<Integer, Integer> function) throws CommandSyntaxException {
            return fromString(
                stringReader, NumberPredicate.Ints::create, Integer::parseInt, CommandSyntaxException.BUILT_IN_EXCEPTIONS::readerInvalidInt, function
            );
        }
    }
}

