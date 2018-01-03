package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Objects;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class LocalCoordinates implements Coordinates {
    private final double left;
    private final double upwards;
    private final double forwards;

    public LocalCoordinates(double d, double e, double f) {
        this.left = d;
        this.upwards = e;
        this.forwards = f;
    }

    @Override
    public Vec3d getPosition(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        Entity entity = commandSourceStack.getEntityOrThrow();
        Vec3d vec3d = commandSourceStack.getPos();
        float f = MathHelper.cos((entity.yaw + 90.0F) * (float) (Math.PI / 180.0));
        float g = MathHelper.sin((entity.yaw + 90.0F) * (float) (Math.PI / 180.0));
        float h = MathHelper.cos(-entity.pitch * (float) (Math.PI / 180.0));
        float i = MathHelper.sin(-entity.pitch * (float) (Math.PI / 180.0));
        float j = MathHelper.cos((-entity.pitch + 90.0F) * (float) (Math.PI / 180.0));
        float k = MathHelper.sin((-entity.pitch + 90.0F) * (float) (Math.PI / 180.0));
        Vec3d vec3d2 = new Vec3d(f * h, i, g * h);
        Vec3d vec3d3 = new Vec3d(f * j, k, g * j);
        Vec3d vec3d4 = vec3d2.cross(vec3d3).scale(-1.0);
        double d = vec3d2.x * this.forwards + vec3d3.x * this.upwards + vec3d4.x * this.left;
        double e = vec3d2.y * this.forwards + vec3d3.y * this.upwards + vec3d4.y * this.left;
        double l = vec3d2.z * this.forwards + vec3d3.z * this.upwards + vec3d4.z * this.left;
        return new Vec3d(vec3d.x + d, vec3d.y + e, vec3d.z + l);
    }

    @Override
    public Vec2f getRotation(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        return Vec2f.ZERO;
    }

    @Override
    public boolean isXRelative() {
        return true;
    }

    @Override
    public boolean isYRelative() {
        return true;
    }

    @Override
    public boolean isZRelative() {
        return true;
    }

    public static LocalCoordinates parse(StringReader stringReader) throws CommandSyntaxException {
        int i = stringReader.getCursor();
        double d = parseDouble(stringReader, i);
        if (stringReader.canRead() && stringReader.peek() == ' ') {
            stringReader.skip();
            double e = parseDouble(stringReader, i);
            if (stringReader.canRead() && stringReader.peek() == ' ') {
                stringReader.skip();
                double f = parseDouble(stringReader, i);
                return new LocalCoordinates(d, e, f);
            } else {
                stringReader.setCursor(i);
                throw Vec3dArgument.INCOMPLETE_EXCEPTION.createWithContext(stringReader);
            }
        } else {
            stringReader.setCursor(i);
            throw Vec3dArgument.INCOMPLETE_EXCEPTION.createWithContext(stringReader);
        }
    }

    private static double parseDouble(StringReader stringReader, int i) throws CommandSyntaxException {
        if (!stringReader.canRead()) {
            throw Coordinate.NOT_DOUBLE_EXCEPTION.createWithContext(stringReader);
        } else if (stringReader.peek() != '^') {
            stringReader.setCursor(i);
            throw Vec3dArgument.MIXED_TYPE_EXCEPTION.createWithContext(stringReader);
        } else {
            stringReader.skip();
            return stringReader.canRead() && stringReader.peek() != ' ' ? stringReader.readDouble() : 0.0;
        }
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof LocalCoordinates)) {
            return false;
        }

        LocalCoordinates localCoordinates = (LocalCoordinates)object;
        return this.left == localCoordinates.left && this.upwards == localCoordinates.upwards && this.forwards == localCoordinates.forwards;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.left, this.upwards, this.forwards);
    }
}

