package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class Coordinate {
    public static Coordinate f_46086416 = new Coordinate(true, 0.0);
    public static final SimpleCommandExceptionType NOT_DOUBLE_EXCEPTION = new SimpleCommandExceptionType("argument.pos.missing.double", "Expected a coordinate");
    public static final ParameterizedCommandExceptionType f_63106281 = new ParameterizedCommandExceptionType(
        "argument.pos.invalid.double", "'${value}' is not a valid coordinate", "value"
    );
    public static final SimpleCommandExceptionType NOT_INT_EXCEPTION = new SimpleCommandExceptionType("argument.pos.missing.int", "Expected a block position");
    public static final ParameterizedCommandExceptionType f_61452890 = new ParameterizedCommandExceptionType(
        "argument.pos.invalid.int", "'${value}' is not a valid block position", "value"
    );
    private final boolean relative;
    private final double coordinate;

    public Coordinate(boolean bl, double d) {
        this.relative = bl;
        this.coordinate = d;
    }

    public double get(double d) {
        return this.relative ? this.coordinate + d : this.coordinate;
    }

    public static Coordinate parseDouble(StringReader stringReader, boolean bl) throws CommandSyntaxException {
        if (!stringReader.canRead()) {
            throw NOT_DOUBLE_EXCEPTION.createWithContext(stringReader);
        }

        int i = stringReader.getCursor();
        boolean bl2 = parseRelative(stringReader);
        String string = m_00824229(stringReader);
        if (bl2 && string.isEmpty()) {
            return new Coordinate(true, 0.0);
        }

        boolean bl3 = string.contains(".");

        double d;
        try {
            d = Double.parseDouble(string);
        } catch (NumberFormatException numberFormatException) {
            stringReader.setCursor(i);
            throw f_63106281.createWithContext(stringReader, string);
        }

        if (!bl3 && !bl2 && bl) {
            d += 0.5;
        }

        return new Coordinate(bl2, d);
    }

    public static Coordinate parseInt(StringReader stringReader) throws CommandSyntaxException {
        if (!stringReader.canRead()) {
            throw NOT_INT_EXCEPTION.createWithContext(stringReader);
        }

        int i = stringReader.getCursor();
        boolean bl = parseRelative(stringReader);
        String string = m_00824229(stringReader);
        if (bl && string.isEmpty()) {
            return new Coordinate(true, 0.0);
        }

        int j;
        try {
            j = Integer.parseInt(string);
        } catch (NumberFormatException numberFormatException) {
            stringReader.setCursor(i);
            throw f_61452890.createWithContext(stringReader, string);
        }

        return new Coordinate(bl, j);
    }

    private static boolean parseRelative(StringReader stringReader) {
        boolean bl;
        if (stringReader.peek() == '~') {
            bl = true;
            stringReader.skip();
        } else {
            bl = false;
        }

        return bl;
    }

    private static String m_00824229(StringReader stringReader) {
        int i = stringReader.getCursor();

        while (stringReader.canRead() && stringReader.peek() != ' ') {
            stringReader.skip();
        }

        return stringReader.getString().substring(i, stringReader.getCursor());
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Coordinate)) {
            return false;
        }

        Coordinate coordinate = (Coordinate)object;
        return this.relative != coordinate.relative ? false : Double.compare(coordinate.coordinate, this.coordinate) == 0;
    }

    @Override
    public int hashCode() {
        int i = this.relative ? 1 : 0;
        long l = Double.doubleToLongBits(this.coordinate);
        return 31 * i + (int)(l ^ l >>> 32);
    }
}

