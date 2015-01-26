package net.minecraft.client.resource.model;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;

@Environment(EnvType.CLIENT)
public enum ModelRotation {
    X0_Y0(0, 0),
    X0_Y90(0, 90),
    X0_Y180(0, 180),
    X0_Y270(0, 270),
    X90_Y0(90, 0),
    X90_Y90(90, 90),
    X90_Y180(90, 180),
    X90_Y270(90, 270),
    X180_Y0(180, 0),
    X180_Y90(180, 90),
    X180_Y180(180, 180),
    X180_Y270(180, 270),
    X270_Y0(270, 0),
    X270_Y90(270, 90),
    X270_Y180(270, 180),
    X270_Y270(270, 270);

    private static final Map<Integer, ModelRotation> BY_INDEX = Maps.newHashMap();
    private final int index;
    private final Matrix4f rotation;
    private final int stepsX;
    private final int stepsY;

    private static int getIndex(int i, int j) {
        return i * 360 + j;
    }

    ModelRotation(int i, int j) {
        this.index = getIndex(i, j);
        this.rotation = new Matrix4f();
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.setIdentity();
        Matrix4f.rotate(-i * (float) (Math.PI / 180.0), new Vector3f(1.0F, 0.0F, 0.0F), matrix4f, matrix4f);
        this.stepsX = MathHelper.abs(i / 90);
        Matrix4f matrix4f2 = new Matrix4f();
        matrix4f2.setIdentity();
        Matrix4f.rotate(-j * (float) (Math.PI / 180.0), new Vector3f(0.0F, 1.0F, 0.0F), matrix4f2, matrix4f2);
        this.stepsY = MathHelper.abs(j / 90);
        Matrix4f.mul(matrix4f2, matrix4f, this.rotation);
    }

    public Matrix4f getRotationVector() {
        return this.rotation;
    }

    public Direction clockwise(Direction direction) {
        Direction direction2 = direction;

        for (int i = 0; i < this.stepsX; i++) {
            direction2 = direction2.clockwise(Direction.Axis.X);
        }

        if (direction2.getAxis() != Direction.Axis.Y) {
            for (int j = 0; j < this.stepsY; j++) {
                direction2 = direction2.clockwise(Direction.Axis.Y);
            }
        }

        return direction2;
    }

    public int apply(Direction direction, int i) {
        int j = i;
        if (direction.getAxis() == Direction.Axis.X) {
            j = (j + this.stepsX) % 4;
        }

        Direction direction2 = direction;

        for (int k = 0; k < this.stepsX; k++) {
            direction2 = direction2.clockwise(Direction.Axis.X);
        }

        if (direction2.getAxis() == Direction.Axis.Y) {
            j = (j + this.stepsY) % 4;
        }

        return j;
    }

    public static ModelRotation by(int i, int j) {
        return BY_INDEX.get(getIndex(MathHelper.floorMod(i, 360), MathHelper.floorMod(j, 360)));
    }

    static {
        for (ModelRotation modelRotation : values()) {
            BY_INDEX.put(modelRotation.index, modelRotation);
        }
    }
}

