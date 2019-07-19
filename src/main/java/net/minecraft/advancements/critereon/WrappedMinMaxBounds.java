package net.minecraft.advancements.critereon;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.network.chat.TranslatableComponent;

public class WrappedMinMaxBounds {
    public static final WrappedMinMaxBounds ANY = new WrappedMinMaxBounds((Float)null, (Float)null);
    public static final SimpleCommandExceptionType ERROR_INTS_ONLY = new SimpleCommandExceptionType(new TranslatableComponent("argument.range.ints", new Object[0]));
    private final Float min;
    private final Float max;

    public WrappedMinMaxBounds(@Nullable Float float_, @Nullable Float float_2) {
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

    public static WrappedMinMaxBounds fromReader(StringReader stringReader, boolean bl, Function<Float, Float> function) throws CommandSyntaxException {
        if (!stringReader.canRead()) {
            throw MinMaxBounds.ERROR_EMPTY.createWithContext(stringReader);
        } else {
            int i = stringReader.getCursor();
            Float float_ = optionallyFormat(readNumber(stringReader, bl), function);
            Float float_3;
            if (stringReader.canRead(2) && stringReader.peek() == '.' && stringReader.peek(1) == '.') {
                stringReader.skip();
                stringReader.skip();
                float_3 = optionallyFormat(readNumber(stringReader, bl), function);
                if (float_ == null && float_3 == null) {
                    stringReader.setCursor(i);
                    throw MinMaxBounds.ERROR_EMPTY.createWithContext(stringReader);
                }
            } else {
                if (!bl && stringReader.canRead() && stringReader.peek() == '.') {
                    stringReader.setCursor(i);
                    throw ERROR_INTS_ONLY.createWithContext(stringReader);
                }

                float_3 = float_;
            }

            if (float_ == null && float_3 == null) {
                stringReader.setCursor(i);
                throw MinMaxBounds.ERROR_EMPTY.createWithContext(stringReader);
            } else {
                return new WrappedMinMaxBounds(float_, float_3);
            }
        }
    }

    @Nullable
    private static Float readNumber(StringReader stringReader, boolean bl) throws CommandSyntaxException {
        int i = stringReader.getCursor();

        while(stringReader.canRead() && isAllowedNumber(stringReader, bl)) {
            stringReader.skip();
        }

        String string = stringReader.getString().substring(i, stringReader.getCursor());
        if (string.isEmpty()) {
            return null;
        } else {
            try {
                return Float.parseFloat(string);
            } catch (NumberFormatException var5) {
                if (bl) {
                    throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerInvalidDouble().createWithContext(stringReader, string);
                } else {
                    throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerInvalidInt().createWithContext(stringReader, string);
                }
            }
        }
    }

    private static boolean isAllowedNumber(StringReader stringReader, boolean bl) {
        char c = stringReader.peek();
        if ((c < '0' || c > '9') && c != '-') {
            if (bl && c == '.') {
                return !stringReader.canRead(2) || stringReader.peek(1) != '.';
            } else {
                return false;
            }
        } else {
            return true;
        }
    }

    @Nullable
    private static Float optionallyFormat(@Nullable Float float_, Function<Float, Float> function) {
        return float_ == null ? null : (Float)function.apply(float_);
    }
}

