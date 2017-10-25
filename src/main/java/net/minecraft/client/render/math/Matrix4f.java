package net.minecraft.client.render.math;

import java.nio.FloatBuffer;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Matrix4f {
    private final float[] value;

    public Matrix4f() {
        this.value = new float[16];
    }

    public Matrix4f(Quaternion quaternion) {
        this();
        float f = quaternion.i();
        float g = quaternion.j();
        float h = quaternion.k();
        float i = quaternion.r();
        float j = 2.0F * f * f;
        float k = 2.0F * g * g;
        float l = 2.0F * h * h;
        this.value[0] = 1.0F - k - l;
        this.value[5] = 1.0F - l - j;
        this.value[10] = 1.0F - j - k;
        this.value[15] = 1.0F;
        float m = f * g;
        float n = g * h;
        float o = h * f;
        float p = f * i;
        float q = g * i;
        float r = h * i;
        this.value[1] = 2.0F * (m + r);
        this.value[4] = 2.0F * (m - r);
        this.value[2] = 2.0F * (o - q);
        this.value[8] = 2.0F * (o + q);
        this.value[6] = 2.0F * (n + p);
        this.value[9] = 2.0F * (n - p);
    }

    public Matrix4f(Matrix4f matrix4f) {
        this.value = Arrays.copyOf(matrix4f.value, 16);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            Matrix4f matrix4f = (Matrix4f)object;
            return Arrays.equals(this.value, matrix4f.value);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(this.value);
    }

    public void load(FloatBuffer floatBuffer) {
        this.load(floatBuffer, false);
    }

    public void load(FloatBuffer floatBuffer, boolean bl) {
        if (bl) {
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 4; j++) {
                    this.value[i * 4 + j] = floatBuffer.get(j * 4 + i);
                }
            }
        } else {
            floatBuffer.get(this.value);
        }
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("Matrix4f:\n");

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                stringBuilder.append(this.value[i + j * 4]);
                if (j != 3) {
                    stringBuilder.append(" ");
                }
            }

            stringBuilder.append("\n");
        }

        return stringBuilder.toString();
    }

    public void store(FloatBuffer floatBuffer) {
        this.store(floatBuffer, false);
    }

    public void store(FloatBuffer floatBuffer, boolean bl) {
        if (bl) {
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 4; j++) {
                    floatBuffer.put(j * 4 + i, this.value[i * 4 + j]);
                }
            }
        } else {
            floatBuffer.put(this.value);
        }
    }

    public float get(int i, int j) {
        return this.value[i + 4 * j];
    }

    public void set(int i, int j, float f) {
        this.value[i + 4 * j] = f;
    }

    public void m_69115694(Matrix4f matrix4f) {
        float[] fs = Arrays.copyOf(this.value, 16);

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                this.value[i + j * 4] = 0.0F;

                for (int k = 0; k < 4; k++) {
                    this.value[i + j * 4] = this.value[i + j * 4] + fs[i + k * 4] * matrix4f.value[k + j * 4];
                }
            }
        }
    }

    public void m_13666136() {
    }

    public static Matrix4f m_73986996(double d, float f, float g, float h) {
        float i = (float)(1.0 / Math.tan(d * (float) (Math.PI / 180.0) / 2.0));
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.set(0, 0, i / f);
        matrix4f.set(1, 1, i);
        matrix4f.set(2, 2, (h + g) / (g - h));
        matrix4f.set(3, 2, -1.0F);
        matrix4f.set(2, 3, 2.0F * h * g / (g - h));
        return matrix4f;
    }

    public static Matrix4f m_57287051(float f, float g, float h, float i) {
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.set(0, 0, 2.0F / f);
        matrix4f.set(1, 1, 2.0F / g);
        float j = i - h;
        matrix4f.set(2, 2, -2.0F / j);
        matrix4f.set(3, 3, 1.0F);
        matrix4f.set(0, 3, -1.0F);
        matrix4f.set(1, 3, -1.0F);
        matrix4f.set(2, 3, -(i + h) / j);
        return matrix4f;
    }
}

