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

    public BlockElementRotation(Vector3fc vector3fc, Direction.Axis axis, float f, boolean bl) {
        this(vector3fc, axis, f, bl, computeTransform(axis, f, bl));
    }

    private static Matrix4f computeTransform(Direction.Axis axis, float f, boolean bl) {
        Vector3fc vector3fc = axis.getPositive().getUnitVec3f();
        return new Matrix4f().rotation(f * (float) (Math.PI / 180.0), vector3fc).scale(computeRescale(bl, f, axis));
    }

    private static Vector3fc computeRescale(boolean bl, float f, Direction.Axis axis) {
        if (bl && f != 0.0F) {
            float g = Math.abs(f);
            float h = 1.0F / Mth.cos(g * (float) (Math.PI / 180.0));

            return switch (axis) {
                case X -> new Vector3f(1.0F, h, h);
                case Y -> new Vector3f(h, 1.0F, h);
                case Z -> new Vector3f(h, h, 1.0F);
            };
        } else {
            return NO_RESCALE;
        }
    }
}

