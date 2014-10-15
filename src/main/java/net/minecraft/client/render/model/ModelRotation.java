package net.minecraft.client.render.model;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2558;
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

    private static final Map ROTATIONS = Maps.newHashMap();
    private final int index;
    private final Matrix4f matrix;
    private final int quarterX;
    private final int quarterY;

    private static int getIndex(int var0, int var1) {
        return var0 * 360 + var1;
    }

    ModelRotation(int var3, int var4) {
        this.index = getIndex(var3, var4);
        this.matrix = new Matrix4f();
        Matrix4f var5 = new Matrix4f();
        var5.setIdentity();
        Matrix4f.rotate(-var3 * (float) (Math.PI / 180.0), new Vector3f(1.0F, 0.0F, 0.0F), var5, var5);
        this.quarterX = MathHelper.abs(var3 / 90);
        Matrix4f var6 = new Matrix4f();
        var6.setIdentity();
        Matrix4f.rotate(-var4 * (float) (Math.PI / 180.0), new Vector3f(0.0F, 1.0F, 0.0F), var6, var6);
        this.quarterY = MathHelper.abs(var4 / 90);
        Matrix4f.mul(var6, var5, this.matrix);
    }

    public Matrix4f getMatrix() {
        return this.matrix;
    }

    public Direction rotate(Direction var1) {
        Direction var2 = var1;

        for (int var3 = 0; var3 < this.quarterX; var3++) {
            var2 = var2.method_10527(class_2558.X);
        }

        if (var2.method_10538() != class_2558.Y) {
            for (int var4 = 0; var4 < this.quarterY; var4++) {
                var2 = var2.method_10527(class_2558.Y);
            }
        }

        return var2;
    }

    public int rotate(Direction var1, int var2) {
        int var3 = var2;
        if (var1.method_10538() == class_2558.X) {
            var3 = (var3 + this.quarterX) % 4;
        }

        Direction var4 = var1;

        for (int var5 = 0; var5 < this.quarterX; var5++) {
            var4 = var4.method_10527(class_2558.X);
        }

        if (var4.method_10538() == class_2558.Y) {
            var3 = (var3 + this.quarterY) % 4;
        }

        return var3;
    }

    public static ModelRotation get(int var0, int var1) {
        return (ModelRotation)ROTATIONS.get(getIndex(MathHelper.floorMod(var0, 360), MathHelper.floorMod(var1, 360)));
    }

    static {
        for (ModelRotation var3 : values()) {
            ROTATIONS.put(var3.index, var3);
        }
    }
}

