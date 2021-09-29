package net.minecraft.advancements.critereon;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.BuiltInExceptionProvider;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.util.GsonHelper;

public abstract class MinMaxBounds<T extends Number> {
    public static final SimpleCommandExceptionType ERROR_EMPTY = new SimpleCommandExceptionType(new TranslatableComponent("argument.range.empty"));
    public static final SimpleCommandExceptionType ERROR_SWAPPED = new SimpleCommandExceptionType(new TranslatableComponent("argument.range.swapped"));
    @Nullable
    protected final T min;
    @Nullable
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
        } else if (this.min != null && this.min.equals(this.max)) {
            return new JsonPrimitive(this.min);
        } else {
            JsonObject jsonObject = new JsonObject();
            if (this.min != null) {
                jsonObject.addProperty("min", this.min);
            }

            if (this.max != null) {
                jsonObject.addProperty("max", this.max);
            }

            return jsonObject;
        }
    }

    protected static <T extends Number, R extends MinMaxBounds<T>> R fromJson(@Nullable JsonElement jsonElement, R minMaxBounds, BiFunction<JsonElement, String, T> biFunction, BoundsFactory<T, R> boundsFactory) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            if (GsonHelper.isNumberValue(jsonElement)) {
                T number = (Number)biFunction.apply(jsonElement, "value");
                return boundsFactory.create(number, number);
            } else {
                JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "value");
                T number2 = jsonObject.has("min") ? (Number)biFunction.apply(jsonObject.get("min"), "min") : null;
                T number3 = jsonObject.has("max") ? (Number)biFunction.apply(jsonObject.get("max"), "max") : null;
                return boundsFactory.create(number2, number3);
            }
        } else {
            return minMaxBounds;
        }
    }

    protected static <T extends Number, R extends MinMaxBounds<T>> R fromReader(StringReader stringReader, BoundsFromReaderFactory<T, R> boundsFromReaderFactory, Function<String, T> function, Supplier<DynamicCommandExceptionType> supplier, Function<T, T> function2) throws CommandSyntaxException {
        if (!stringReader.canRead()) {
            throw ERROR_EMPTY.createWithContext(stringReader);
        } else {
            int i = stringReader.getCursor();

            try {
                T number = (Number)optionallyFormat(readNumber(stringReader, function, supplier), function2);
                Number number3;
                if (stringReader.canRead(2) && stringReader.peek() == '.' && stringReader.peek(1) == '.') {
                    stringReader.skip();
                    stringReader.skip();
                    number3 = (Number)optionallyFormat(readNumber(stringReader, function, supplier), function2);
                    if (number == null && number3 == null) {
                        throw ERROR_EMPTY.createWithContext(stringReader);
                    }
                } else {
                    number3 = number;
                }

                if (number == null && number3 == null) {
                    throw ERROR_EMPTY.createWithContext(stringReader);
                } else {
                    return boundsFromReaderFactory.create(stringReader, number, number3);
                }
            } catch (CommandSyntaxException var8) {
                stringReader.setCursor(i);
                throw new CommandSyntaxException(var8.getType(), var8.getRawMessage(), var8.getInput(), i);
            }
        }
    }

    @Nullable
    private static <T extends Number> T readNumber(StringReader stringReader, Function<String, T> function, Supplier<DynamicCommandExceptionType> supplier) throws CommandSyntaxException {
        int i = stringReader.getCursor();

        while(stringReader.canRead() && isAllowedInputChat(stringReader)) {
            stringReader.skip();
        }

        String string = stringReader.getString().substring(i, stringReader.getCursor());
        if (string.isEmpty()) {
            return null;
        } else {
            try {
                return (Number)function.apply(string);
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

    @Nullable
    private static <T> T optionallyFormat(@Nullable T object, Function<T, T> function) {
        return object == null ? null : function.apply(object);
    }

    @FunctionalInterface
    protected interface BoundsFactory<T extends Number, R extends MinMaxBounds<T>> {
        R create(@Nullable T var1, @Nullable T var2);
    }

    @FunctionalInterface
    protected interface BoundsFromReaderFactory<T extends Number, R extends MinMaxBounds<T>> {
        R create(StringReader var1, @Nullable T var2, @Nullable T var3) throws CommandSyntaxException;
    }

    public static class Doubles extends MinMaxBounds<Double> {
        public static final Doubles ANY = new Doubles((Double)null, (Double)null);
        @Nullable
        private final Double minSq;
        @Nullable
        private final Double maxSq;

        private static Doubles create(StringReader stringReader, @Nullable Double double_, @Nullable Double double_2) throws CommandSyntaxException {
            if (double_ != null && double_2 != null && double_ > double_2) {
                throw ERROR_SWAPPED.createWithContext(stringReader);
            } else {
                return new Doubles(double_, double_2);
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

        public static Doubles exactly(double d) {
            return new Doubles(d, d);
        }

        public static Doubles between(double d, double e) {
            return new Doubles(d, e);
        }

        public static Doubles atLeast(double d) {
            return new Doubles(d, (Double)null);
        }

        public static Doubles atMost(double d) {
            return new Doubles((Double)null, d);
        }

        public boolean matches(double d) {
            if (this.min != null && (Double)this.min > d) {
                return false;
            } else {
                return this.max == null || !((Double)this.max < d);
            }
        }

        public boolean matchesSqr(double d) {
            if (this.minSq != null && this.minSq > d) {
                return false;
            } else {
                return this.maxSq == null || !(this.maxSq < d);
            }
        }

        public static Doubles fromJson(@Nullable JsonElement jsonElement) {
            return (Doubles)fromJson(jsonElement, ANY, GsonHelper::convertToDouble, Doubles::new);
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
            return (Doubles)fromReader(stringReader, var10001, var10002, var10003::readerInvalidDouble, function);
        }
    }

    public static class Ints extends MinMaxBounds<Integer> {
        public static final Ints ANY = new Ints((Integer)null, (Integer)null);
        @Nullable
        private final Long minSq;
        @Nullable
        private final Long maxSq;

        private static Ints create(StringReader stringReader, @Nullable Integer integer, @Nullable Integer integer2) throws CommandSyntaxException {
            if (integer != null && integer2 != null && integer > integer2) {
                throw ERROR_SWAPPED.createWithContext(stringReader);
            } else {
                return new Ints(integer, integer2);
            }
        }

        @Nullable
        private static Long squareOpt(@Nullable Integer integer) {
            return integer == null ? null : integer.longValue() * integer.longValue();
        }

        private Ints(@Nullable Integer integer, @Nullable Integer integer2) {
            super(integer, integer2);
            this.minSq = squareOpt(integer);
            this.maxSq = squareOpt(integer2);
        }

        public static Ints exactly(int i) {
            return new Ints(i, i);
        }

        public static Ints between(int i, int j) {
            return new Ints(i, j);
        }

        public static Ints atLeast(int i) {
            return new Ints(i, (Integer)null);
        }

        public static Ints atMost(int i) {
            return new Ints((Integer)null, i);
        }

        public boolean matches(int i) {
            if (this.min != null && (Integer)this.min > i) {
                return false;
            } else {
                return this.max == null || (Integer)this.max >= i;
            }
        }

        public boolean matchesSqr(long l) {
            if (this.minSq != null && this.minSq > l) {
                return false;
            } else {
                return this.maxSq == null || this.maxSq >= l;
            }
        }

        public static Ints fromJson(@Nullable JsonElement jsonElement) {
            return (Ints)fromJson(jsonElement, ANY, GsonHelper::convertToInt, Ints::new);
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
            return (Ints)fromReader(stringReader, var10001, var10002, var10003::readerInvalidInt, function);
        }
    }
}

