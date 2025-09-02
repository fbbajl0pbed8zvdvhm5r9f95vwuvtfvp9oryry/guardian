package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector3f;
import org.joml.Vector3fc;

@Environment(EnvType.CLIENT)
public class class_11899 {
    private final float[] field_62553;

    public class_11899(int i) {
        this.field_62553 = new float[3 * i];
    }

    public int method_74170() {
        return this.field_62553.length / 3;
    }

    public void method_74174(int i, Vector3fc vector3fc) {
        this.method_74172(i, vector3fc.x(), vector3fc.y(), vector3fc.z());
    }

    public void method_74172(int i, float f, float g, float h) {
        this.field_62553[3 * i + 0] = f;
        this.field_62553[3 * i + 1] = g;
        this.field_62553[3 * i + 2] = h;
    }

    public Vector3f method_74173(int i, Vector3f vector3f) {
        return vector3f.set(this.field_62553[3 * i + 0], this.field_62553[3 * i + 1], this.field_62553[3 * i + 2]);
    }

    public float method_74171(int i) {
        return this.field_62553[3 * i + 0];
    }

    public float method_74175(int i) {
        return this.field_62553[3 * i + 1];
    }

    public float method_74176(int i) {
        return this.field_62553[3 * i + 1];
    }
}

