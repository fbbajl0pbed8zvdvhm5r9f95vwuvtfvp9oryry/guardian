package com.mojang.math;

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

    public Matrix4f(float[] fs) {
        this(fs, false);
    }

    public Matrix4f(float[] fs, boolean bl) {
        if (bl) {
            this.value = new float[16];

            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 4; j++) {
                    this.value[i * 4 + j] = fs[j * 4 + i];
                }
            }
        } else {
            this.value = Arrays.copyOf(fs, fs.length);
        }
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

    public void reset() {
        this.value[0] = 1.0F;
        this.value[1] = 0.0F;
        this.value[2] = 0.0F;
        this.value[3] = 0.0F;
        this.value[4] = 0.0F;
        this.value[5] = 1.0F;
        this.value[6] = 0.0F;
        this.value[7] = 0.0F;
        this.value[8] = 0.0F;
        this.value[9] = 0.0F;
        this.value[10] = 1.0F;
        this.value[11] = 0.0F;
        this.value[12] = 0.0F;
        this.value[13] = 0.0F;
        this.value[14] = 0.0F;
        this.value[15] = 1.0F;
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

    public void m_76460600(float f) {
        for (int i = 0; i < 16; i++) {
            this.value[i] = this.value[i] * f;
        }
    }

    public void m_65009617(Matrix4f matrix4f) {
        for (int i = 0; i < 16; i++) {
            this.value[i] = this.value[i] + matrix4f.value[i];
        }
    }

    public void m_89852454(Matrix4f matrix4f) {
        for (int i = 0; i < 16; i++) {
            this.value[i] = this.value[i] - matrix4f.value[i];
        }
    }

    public float m_23542647() {
        float f = 0.0F;

        for (int i = 0; i < 4; i++) {
            f += this.value[i + 4 * i];
        }

        return f;
    }

    public void m_13666136() {
        Matrix4f matrix4f = new Matrix4f();
        Matrix4f matrix4f2 = new Matrix4f(this);
        Matrix4f matrix4f3 = new Matrix4f(this);
        matrix4f2.m_69115694(this);
        matrix4f3.m_69115694(matrix4f2);
        float f = this.m_23542647();
        float g = matrix4f2.m_23542647();
        float h = matrix4f3.m_23542647();
        this.m_76460600((g - f * f) / 2.0F);
        matrix4f.reset();
        matrix4f.m_76460600((f * f * f - 3.0F * f * g + 2.0F * h) / 6.0F);
        this.m_65009617(matrix4f);
        matrix4f2.m_76460600(f);
        this.m_65009617(matrix4f2);
        this.m_89852454(matrix4f3);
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

