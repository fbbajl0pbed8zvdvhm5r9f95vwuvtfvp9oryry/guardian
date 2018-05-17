package net.minecraft.advancement.criterion;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.function.Function;
import javax.annotation.Nullable;

public class WrappedNumberPredicate {
    public static final WrappedNumberPredicate ANY = new WrappedNumberPredicate(null, null);
    public static final SimpleCommandExceptionType f_98227263 = new SimpleCommandExceptionType("argument.range.empty", "Expected value or range of values");
    public static final SimpleCommandExceptionType f_41532075 = new SimpleCommandExceptionType(
        "argument.range.ints", "Only whole numbers allowed, not decimals"
    );
    private final Float min;
    private final Float max;

    public WrappedNumberPredicate(@Nullable Float float_, @Nullable Float float_2) {
        this.min = float_;
        this.max = float_2;
    }

    @Nullable
    public Float getMin() {
        return this.min;
    }

    @Nullable
    public Float getMax() {
        return this.max;
    }

    public static WrappedNumberPredicate fromString(StringReader stringReader, boolean bl, Function<Float, Float> function) throws CommandSyntaxException {
        if (!stringReader.canRead()) {
            throw f_98227263.createWithContext(stringReader);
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
                throw f_98227263.createWithContext(stringReader);
            }
        } else {
            if (!bl && stringReader.canRead() && stringReader.peek() == '.') {
                stringReader.setCursor(i);
                throw f_41532075.createWithContext(stringReader);
            }

            float_2 = float_;
        }

        if (float_ == null && float_2 == null) {
            stringReader.setCursor(i);
            throw f_98227263.createWithContext(stringReader);
        } else {
            return new WrappedNumberPredicate(float_, float_2);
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
                throw StringReader.ERROR_INVALID_DOUBLE.createWithContext(stringReader, string);
            } else {
                throw StringReader.ERROR_INVALID_INT.createWithContext(stringReader, string);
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

