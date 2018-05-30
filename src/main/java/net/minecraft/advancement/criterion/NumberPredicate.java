package net.minecraft.advancement.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.JsonUtils;

public class NumberPredicate {
    public static final NumberPredicate ANY = new NumberPredicate(null, null);
    public static final SimpleCommandExceptionType EMPTY_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.range.empty"));
    public static final SimpleCommandExceptionType DECIMAL_NOT_ALLOWED_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.range.ints"));
    public static final SimpleCommandExceptionType RANGE_SWAPPED_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.range.swapped"));
    private final Float min;
    private final Float max;

    public NumberPredicate(@Nullable Float float_, @Nullable Float float_2) {
        this.min = float_;
        this.max = float_2;
    }

    public static NumberPredicate m_68246994(float f) {
        return new NumberPredicate(f, f);
    }

    public static NumberPredicate min(float f) {
        return new NumberPredicate(f, null);
    }

    public boolean matches(float f) {
        return this.min != null && this.min > f ? false : this.max == null || !(this.max < f);
    }

    public boolean matches(double d) {
        return this.min != null && this.min * this.min > d ? false : this.max == null || !(this.max * this.max < d);
    }

    @Nullable
    public Float getMin() {
        return this.min;
    }

    @Nullable
    public Float getMax() {
        return this.max;
    }

    public JsonElement toJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        }

        if (this.min != null && this.max != null && this.min.equals(this.max)) {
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

    public static NumberPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement == null || jsonElement.isJsonNull()) {
            return ANY;
        } else if (JsonUtils.isNumber(jsonElement)) {
            float f = JsonUtils.asFloat(jsonElement, "value");
            return new NumberPredicate(f, f);
        } else {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "value");
            Float float_ = jsonObject.has("min") ? JsonUtils.getFloat(jsonObject, "min") : null;
            Float float_2 = jsonObject.has("max") ? JsonUtils.getFloat(jsonObject, "max") : null;
            return new NumberPredicate(float_, float_2);
        }
    }

    public static NumberPredicate fromString(StringReader stringReader, boolean bl) throws CommandSyntaxException {
        return fromString(stringReader, bl, float_ -> float_);
    }

    public static NumberPredicate fromString(StringReader stringReader, boolean bl, Function<Float, Float> function) throws CommandSyntaxException {
        if (!stringReader.canRead()) {
            throw EMPTY_EXCEPTION.createWithContext(stringReader);
        }

        int i = stringReader.getCursor();
        Float float_ = process(valueFromString(stringReader, bl), function);
        Float float_2;
        if (stringReader.canRead(2) && stringReader.peek() == '.' && stringReader.peek(1) == '.') {
            stringReader.skip();
            stringReader.skip();
            float_2 = process(valueFromString(stringReader, bl), function);
            if (float_ == null && float_2 == null) {
                stringReader.setCursor(i);
                throw EMPTY_EXCEPTION.createWithContext(stringReader);
            }
        } else {
            if (!bl && stringReader.canRead() && stringReader.peek() == '.') {
                stringReader.setCursor(i);
                throw DECIMAL_NOT_ALLOWED_EXCEPTION.createWithContext(stringReader);
            }

            float_2 = float_;
        }

        if (float_ != null && float_2 != null && float_ > float_2) {
            stringReader.setCursor(i);
            throw RANGE_SWAPPED_EXCEPTION.createWithContext(stringReader);
        } else if (float_ == null && float_2 == null) {
            stringReader.setCursor(i);
            throw EMPTY_EXCEPTION.createWithContext(stringReader);
        } else {
            return new NumberPredicate(float_, float_2);
        }
    }

    @Nullable
    private static Float valueFromString(StringReader stringReader, boolean bl) throws CommandSyntaxException {
        int i = stringReader.getCursor();

        while (stringReader.canRead() && isValidInput(stringReader, bl)) {
            stringReader.skip();
        }

        String string = stringReader.getString().substring(i, stringReader.getCursor());
        if (string.isEmpty()) {
            return null;
        }

        try {
            return Float.parseFloat(string);
        } catch (NumberFormatException numberFormatException) {
            if (bl) {
                throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerInvalidDouble().createWithContext(stringReader, string);
            } else {
                throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerInvalidInt().createWithContext(stringReader, string);
            }
        }
    }

    private static boolean isValidInput(StringReader stringReader, boolean bl) {
        char c = stringReader.peek();
        if ((c < '0' || c > '9') && c != '-') {
            return bl && c == '.' ? !stringReader.canRead(2) || stringReader.peek(1) != '.' : false;
        } else {
            return true;
        }
    }

    @Nullable
    private static Float process(@Nullable Float float_, Function<Float, Float> function) {
        return float_ == null ? null : function.apply(float_);
    }
}

