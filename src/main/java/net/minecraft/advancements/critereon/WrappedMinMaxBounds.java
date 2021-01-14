package net.minecraft.advancements.critereon;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.network.chat.TranslatableComponent;

public class WrappedMinMaxBounds {
    public static final WrappedMinMaxBounds ANY = new WrappedMinMaxBounds(null, null);
    public static final SimpleCommandExceptionType ERROR_INTS_ONLY = new SimpleCommandExceptionType(new TranslatableComponent("argument.range.ints"));
    private final Float min;
    private final Float max;

    public WrappedMinMaxBounds(@Nullable Float min, @Nullable Float max) {
        this.min = min;
        this.max = max;
    }

    @Nullable
    public Float getMin() {
        return this.min;
    }

    @Nullable
    public Float getMax() {
        return this.max;
    }

    public static WrappedMinMaxBounds fromReader(StringReader reader, boolean isFloatingPoint, Function<Float, Float> valueFunction) throws CommandSyntaxException {
        if (!reader.canRead()) {
            throw MinMaxBounds.ERROR_EMPTY.createWithContext(reader);
        }

        int i = reader.getCursor();
        Float float_ = optionallyFormat(readNumber(reader, isFloatingPoint), valueFunction);
        Float float_2;
        if (reader.canRead(2) && reader.peek() == '.' && reader.peek(1) == '.') {
            reader.skip();
            reader.skip();
            float_2 = optionallyFormat(readNumber(reader, isFloatingPoint), valueFunction);
            if (float_ == null && float_2 == null) {
                reader.setCursor(i);
                throw MinMaxBounds.ERROR_EMPTY.createWithContext(reader);
            }
        } else {
            if (!isFloatingPoint && reader.canRead() && reader.peek() == '.') {
                reader.setCursor(i);
                throw ERROR_INTS_ONLY.createWithContext(reader);
            }

            float_2 = float_;
        }

        if (float_ == null && float_2 == null) {
            reader.setCursor(i);
            throw MinMaxBounds.ERROR_EMPTY.createWithContext(reader);
        } else {
            return new WrappedMinMaxBounds(float_, float_2);
        }
    }

    @Nullable
    private static Float readNumber(StringReader reader, boolean isFloatingPoint) throws CommandSyntaxException {
        int i = reader.getCursor();

        while (reader.canRead() && isAllowedNumber(reader, isFloatingPoint)) {
            reader.skip();
        }

        String string = reader.getString().substring(i, reader.getCursor());
        if (string.isEmpty()) {
            return null;
        }

        try {
            return Float.parseFloat(string);
        } catch (NumberFormatException numberFormatException) {
            if (isFloatingPoint) {
                throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerInvalidDouble().createWithContext(reader, string);
            } else {
                throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerInvalidInt().createWithContext(reader, string);
            }
        }
    }

    private static boolean isAllowedNumber(StringReader reader, boolean isFloatingPoint) {
        char c = reader.peek();
        if ((c < '0' || c > '9') && c != '-') {
            return isFloatingPoint && c == '.' ? !reader.canRead(2) || reader.peek(1) != '.' : false;
        } else {
            return true;
        }
    }

    @Nullable
    private static Float optionallyFormat(@Nullable Float value, Function<Float, Float> valueFunction) {
        return value == null ? null : valueFunction.apply(value);
    }
}

