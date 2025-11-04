package net.minecraft.client.renderer.block.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

@Environment(EnvType.CLIENT)
public record BlockElementRotation(Vector3fc origin, Direction.Axis axis, float angle, boolean rescale, Matrix4fc transform) {
    private static final Vector3fc NO_RESCALE = new Vector3f(1.0F, 1.0F, 1.0F);

    public BlockElementRotation(final Vector3fc origin, final Direction.Axis axis, final float angle, final boolean rescale) {
        this(origin, axis, angle, rescale, computeTransform(axis, angle, rescale));
    }

    private static Matrix4f computeTransform(final Direction.Axis axis, final float angle, final boolean rescale) {
        Vector3fc rotateAround = axis.getPositive().getUnitVec3f();
        return new Matrix4f().rotation(angle * (float) (Math.PI / 180.0), rotateAround).scale(computeRescale(rescale, angle, axis));
    }

    private static Vector3fc computeRescale(final boolean rescale, final float angle, final Direction.Axis axis) {
        if (rescale && angle != 0.0F) {
            float absAngle = Math.abs(angle);
            float scale = 1.0F / Mth.cos(absAngle * (float) (Math.PI / 180.0));

            return switch (axis) {
                case X -> new Vector3f(1.0F, scale, scale);
                case Y -> new Vector3f(scale, 1.0F, scale);
                case Z -> new Vector3f(scale, scale, 1.0F);
            };
        } else {
            return NO_RESCALE;
        }
    }
}

