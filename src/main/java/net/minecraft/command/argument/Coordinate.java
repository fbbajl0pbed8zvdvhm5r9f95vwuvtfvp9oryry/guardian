package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.text.TranslatableText;

public class Coordinate {
    public static final SimpleCommandExceptionType NOT_DOUBLE_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.pos.missing.double"));
    public static final SimpleCommandExceptionType NOT_INT_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.pos.missing.int"));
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
        if (stringReader.canRead() && stringReader.peek() == '^') {
            throw Vec3dArgument.MIXED_TYPE_EXCEPTION.createWithContext(stringReader);
        }

        if (!stringReader.canRead()) {
            throw NOT_DOUBLE_EXCEPTION.createWithContext(stringReader);
        }

        boolean bl2 = parseRelative(stringReader);
        int i = stringReader.getCursor();
        double d = stringReader.canRead() && stringReader.peek() != ' ' ? stringReader.readDouble() : 0.0;
        String string = stringReader.getString().substring(i, stringReader.getCursor());
        if (bl2 && string.isEmpty()) {
            return new Coordinate(true, 0.0);
        }

        if (!string.contains(".") && !bl2 && bl) {
            d += 0.5;
        }

        return new Coordinate(bl2, d);
    }

    public static Coordinate parseInt(StringReader stringReader) throws CommandSyntaxException {
        if (stringReader.canRead() && stringReader.peek() == '^') {
            throw Vec3dArgument.MIXED_TYPE_EXCEPTION.createWithContext(stringReader);
        }

        if (!stringReader.canRead()) {
            throw NOT_INT_EXCEPTION.createWithContext(stringReader);
        }

        boolean bl = parseRelative(stringReader);
        double d;
        if (stringReader.canRead() && stringReader.peek() != ' ') {
            d = bl ? stringReader.readDouble() : stringReader.readInt();
        } else {
            d = 0.0;
        }

        return new Coordinate(bl, d);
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

    public boolean isRelative() {
        return this.relative;
    }
}

