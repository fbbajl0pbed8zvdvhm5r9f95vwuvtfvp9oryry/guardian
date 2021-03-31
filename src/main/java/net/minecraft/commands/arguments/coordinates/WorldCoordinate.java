package net.minecraft.commands.arguments.coordinates;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.network.chat.TranslatableComponent;

public class WorldCoordinate {
    private static final char PREFIX_RELATIVE = '~';
    public static final SimpleCommandExceptionType ERROR_EXPECTED_DOUBLE = new SimpleCommandExceptionType(new TranslatableComponent("argument.pos.missing.double"));
    public static final SimpleCommandExceptionType ERROR_EXPECTED_INT = new SimpleCommandExceptionType(new TranslatableComponent("argument.pos.missing.int"));
    private final boolean relative;
    private final double value;

    public WorldCoordinate(boolean bl, double d) {
        this.relative = bl;
        this.value = d;
    }

    public double get(double d) {
        return this.relative ? this.value + d : this.value;
    }

    public static WorldCoordinate parseDouble(StringReader stringReader, boolean bl) throws CommandSyntaxException {
        if (stringReader.canRead() && stringReader.peek() == '^') {
            throw Vec3Argument.ERROR_MIXED_TYPE.createWithContext(stringReader);
        } else if (!stringReader.canRead()) {
            throw ERROR_EXPECTED_DOUBLE.createWithContext(stringReader);
        } else {
            boolean bl2 = isRelative(stringReader);
            int i = stringReader.getCursor();
            double d = stringReader.canRead() && stringReader.peek() != ' ' ? stringReader.readDouble() : 0.0;
            String string = stringReader.getString().substring(i, stringReader.getCursor());
            if (bl2 && string.isEmpty()) {
                return new WorldCoordinate(true, 0.0);
            } else {
                if (!string.contains(".") && !bl2 && bl) {
                    d += 0.5;
                }

                return new WorldCoordinate(bl2, d);
            }
        }
    }

    public static WorldCoordinate parseInt(StringReader stringReader) throws CommandSyntaxException {
        if (stringReader.canRead() && stringReader.peek() == '^') {
            throw Vec3Argument.ERROR_MIXED_TYPE.createWithContext(stringReader);
        } else if (!stringReader.canRead()) {
            throw ERROR_EXPECTED_INT.createWithContext(stringReader);
        } else {
            boolean bl = isRelative(stringReader);
            double e;
            if (stringReader.canRead() && stringReader.peek() != ' ') {
                e = bl ? stringReader.readDouble() : (double)stringReader.readInt();
            } else {
                e = 0.0;
            }

            return new WorldCoordinate(bl, e);
        }
    }

    public static boolean isRelative(StringReader stringReader) {
        boolean bl2;
        if (stringReader.peek() == '~') {
            bl2 = true;
            stringReader.skip();
        } else {
            bl2 = false;
        }

        return bl2;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (!(object instanceof WorldCoordinate)) {
            return false;
        } else {
            WorldCoordinate worldCoordinate = (WorldCoordinate)object;
            if (this.relative != worldCoordinate.relative) {
                return false;
            } else {
                return Double.compare(worldCoordinate.value, this.value) == 0;
            }
        }
    }

    public int hashCode() {
        int i = this.relative ? 1 : 0;
        long l = Double.doubleToLongBits(this.value);
        i = 31 * i + (int)(l ^ l >>> 32);
        return i;
    }

    public boolean isRelative() {
        return this.relative;
    }
}

