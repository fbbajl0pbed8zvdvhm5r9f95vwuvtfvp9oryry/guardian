package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class GlobalCoordinates implements Coordinates {
    private final Coordinate x;
    private final Coordinate y;
    private final Coordinate z;

    public GlobalCoordinates(Coordinate coordinate, Coordinate coordinate2, Coordinate coordinate3) {
        this.x = coordinate;
        this.y = coordinate2;
        this.z = coordinate3;
    }

    @Override
    public Vec3d getPosition(CommandSourceStack commandSourceStack) {
        Vec3d vec3d = commandSourceStack.getPos();
        return new Vec3d(this.x.get(vec3d.x), this.y.get(vec3d.y), this.z.get(vec3d.z));
    }

    @Override
    public Vec2f getRotation(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        Entity entity = commandSourceStack.getEntity();
        Vec2f vec2f = entity == null ? Vec2f.ZERO : entity.getRotation();
        return new Vec2f((float)this.x.get(vec2f.x), (float)this.y.get(vec2f.y));
    }

    @Override
    public boolean isXRelative() {
        return this.x.isRelative();
    }

    @Override
    public boolean isYRelative() {
        return this.y.isRelative();
    }

    @Override
    public boolean isZRelative() {
        return this.z.isRelative();
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (!(object instanceof GlobalCoordinates)) {
            return false;
        } else {
            GlobalCoordinates globalCoordinates = (GlobalCoordinates)object;
            if (!this.x.equals(globalCoordinates.x)) {
                return false;
            } else {
                return !this.y.equals(globalCoordinates.y) ? false : this.z.equals(globalCoordinates.z);
            }
        }
    }

    public static GlobalCoordinates parseInt(StringReader stringReader) throws CommandSyntaxException {
        int i = stringReader.getCursor();
        Coordinate coordinate = Coordinate.parseInt(stringReader);
        if (stringReader.canRead() && stringReader.peek() == ' ') {
            stringReader.skip();
            Coordinate coordinate2 = Coordinate.parseInt(stringReader);
            if (stringReader.canRead() && stringReader.peek() == ' ') {
                stringReader.skip();
                Coordinate coordinate3 = Coordinate.parseInt(stringReader);
                return new GlobalCoordinates(coordinate, coordinate2, coordinate3);
            } else {
                stringReader.setCursor(i);
                throw Vec3dArgument.INCOMPLETE_EXCEPTION.createWithContext(stringReader);
            }
        } else {
            stringReader.setCursor(i);
            throw Vec3dArgument.INCOMPLETE_EXCEPTION.createWithContext(stringReader);
        }
    }

    public static GlobalCoordinates parseDouble(StringReader stringReader, boolean bl) throws CommandSyntaxException {
        int i = stringReader.getCursor();
        Coordinate coordinate = Coordinate.parseDouble(stringReader, bl);
        if (stringReader.canRead() && stringReader.peek() == ' ') {
            stringReader.skip();
            Coordinate coordinate2 = Coordinate.parseDouble(stringReader, false);
            if (stringReader.canRead() && stringReader.peek() == ' ') {
                stringReader.skip();
                Coordinate coordinate3 = Coordinate.parseDouble(stringReader, bl);
                return new GlobalCoordinates(coordinate, coordinate2, coordinate3);
            } else {
                stringReader.setCursor(i);
                throw Vec3dArgument.INCOMPLETE_EXCEPTION.createWithContext(stringReader);
            }
        } else {
            stringReader.setCursor(i);
            throw Vec3dArgument.INCOMPLETE_EXCEPTION.createWithContext(stringReader);
        }
    }

    public static GlobalCoordinates self() {
        return new GlobalCoordinates(new Coordinate(true, 0.0), new Coordinate(true, 0.0), new Coordinate(true, 0.0));
    }

    @Override
    public int hashCode() {
        int i = this.x.hashCode();
        i = 31 * i + this.y.hashCode();
        return 31 * i + this.z.hashCode();
    }
}

