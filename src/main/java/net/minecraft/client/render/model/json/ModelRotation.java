package net.minecraft.client.render.model.json;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

@Environment(EnvType.CLIENT)
public record ModelRotation(Vector3fc origin, Direction.Axis axis, float angle, boolean rescale, Matrix4fc transform) {
    private static final Vector3fc field_63582 = new Vector3f(1.0F, 1.0F, 1.0F);

    public ModelRotation(Vector3fc vector3fc, Direction.Axis axis, float angle, boolean rescale) {
        this(vector3fc, axis, angle, rescale, method_75421(axis, angle, rescale));
    }

    private static Matrix4f method_75421(Direction.Axis axis, float f, boolean bl) {
        Vector3fc vector3fc = axis.getPositiveDirection().getFloatVector();
        return new Matrix4f().rotation(f * (float) (Math.PI / 180.0), vector3fc).scale(method_75422(bl, f, axis));
    }

    private static Vector3fc method_75422(boolean bl, float f, Direction.Axis axis) {
        if (bl && f != 0.0F) {
            float g = Math.abs(f);
            float h = 1.0F / MathHelper.cos(g * (float) (Math.PI / 180.0));

            return switch (axis) {
                case X -> new Vector3f(1.0F, h, h);
                case Y -> new Vector3f(h, 1.0F, h);
                case Z -> new Vector3f(h, h, 1.0F);
            };
        } else {
            return field_63582;
        }
    }
}

