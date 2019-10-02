package net.minecraft.util.math;

import com.mojang.datafixers.util.Pair;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.math.Matrix4f;
import net.minecraft.client.util.math.Vector3f;
import org.apache.commons.lang3.tuple.Triple;

@Environment(EnvType.CLIENT)
public final class Matrix3f {
    private static final float field_20860 = 3.0F + 2.0F * (float)Math.sqrt(2.0);
    private static final float field_20861 = (float)Math.cos(Math.PI / 8);
    private static final float field_20862 = (float)Math.sin(Math.PI / 8);
    private static final float field_20863 = 1.0F / (float)Math.sqrt(2.0);
    private final float[] components;

    public Matrix3f() {
        this.components = new float[9];
    }

    public Matrix3f(Quaternion quaternion) {
        this();
        float f = quaternion.getX();
        float g = quaternion.getY();
        float h = quaternion.getZ();
        float i = quaternion.getW();
        float j = 2.0F * f * f;
        float k = 2.0F * g * g;
        float l = 2.0F * h * h;
        this.components[0] = 1.0F - k - l;
        this.components[4] = 1.0F - l - j;
        this.components[8] = 1.0F - j - k;
        float m = f * g;
        float n = g * h;
        float o = h * f;
        float p = f * i;
        float q = g * i;
        float r = h * i;
        this.components[1] = 2.0F * (m + r);
        this.components[3] = 2.0F * (m - r);
        this.components[2] = 2.0F * (o - q);
        this.components[6] = 2.0F * (o + q);
        this.components[5] = 2.0F * (n + p);
        this.components[7] = 2.0F * (n - p);
    }

    public Matrix3f(Matrix3f matrix3f, boolean bl) {
        this(matrix3f.components, true);
    }

    public Matrix3f(Matrix4f matrix4f) {
        this();

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                this.components[j + i * 3] = matrix4f.get(j, i);
            }
        }
    }

    public Matrix3f(float[] fs, boolean bl) {
        if (bl) {
            this.components = new float[9];

            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    this.components[j + i * 3] = fs[i + j * 3];
                }
            }
        } else {
            this.components = Arrays.copyOf(fs, fs.length);
        }
    }

    public Matrix3f(Matrix3f matrix3f) {
        this.components = Arrays.copyOf(matrix3f.components, 9);
    }

    private static Pair<Float, Float> method_22849(float f, float g, float h) {
        float i = 2.0F * (f - h);
        float j = g;
        if (field_20860 * j * j < i * i) {
            float k = MathHelper.fastInverseSqrt(j * j + i * i);
            return Pair.of(k * j, k * i);
        } else {
            return Pair.of(field_20862, field_20861);
        }
    }

    private static Pair<Float, Float> method_22848(float f, float g) {
        float h = (float)Math.hypot(f, g);
        float i = h > 1.0E-6F ? g : 0.0F;
        float j = Math.abs(f) + Math.max(h, 1.0E-6F);
        if (f < 0.0F) {
            float k = i;
            i = j;
            j = k;
        }

        float l = MathHelper.fastInverseSqrt(j * j + i * i);
        j *= l;
        i *= l;
        return Pair.of(i, j);
    }

    private static Quaternion method_22857(Matrix3f matrix3f) {
        Matrix3f matrix3f2 = new Matrix3f();
        Quaternion quaternion = new Quaternion(0.0F, 0.0F, 0.0F, 1.0F);
        if (matrix3f.get(0, 1) * matrix3f.get(0, 1) + matrix3f.get(1, 0) * matrix3f.get(1, 0) > 1.0E-6F) {
            Pair<Float, Float> pair = method_22849(matrix3f.get(0, 0), 0.5F * (matrix3f.get(0, 1) + matrix3f.get(1, 0)), matrix3f.get(1, 1));
            Float float_ = pair.getFirst();
            Float float_2 = pair.getSecond();
            Quaternion quaternion2 = new Quaternion(0.0F, 0.0F, float_, float_2);
            float f = float_2 * float_2 - float_ * float_;
            float g = -2.0F * float_ * float_2;
            float h = float_2 * float_2 + float_ * float_;
            quaternion.copyFrom(quaternion2);
            matrix3f2.loadIdentity();
            matrix3f2.set(0, 0, f);
            matrix3f2.set(1, 1, f);
            matrix3f2.set(1, 0, -g);
            matrix3f2.set(0, 1, g);
            matrix3f2.set(2, 2, h);
            matrix3f.multiply(matrix3f2);
            matrix3f2.transpose();
            matrix3f2.multiply(matrix3f);
            matrix3f.load(matrix3f2);
        }

        if (matrix3f.get(0, 2) * matrix3f.get(0, 2) + matrix3f.get(2, 0) * matrix3f.get(2, 0) > 1.0E-6F) {
            Pair<Float, Float> pair2 = method_22849(matrix3f.get(0, 0), 0.5F * (matrix3f.get(0, 2) + matrix3f.get(2, 0)), matrix3f.get(2, 2));
            float i = -pair2.getFirst();
            Float float_3 = pair2.getSecond();
            Quaternion quaternion3 = new Quaternion(0.0F, i, 0.0F, float_3);
            float j = float_3 * float_3 - i * i;
            float k = -2.0F * i * float_3;
            float l = float_3 * float_3 + i * i;
            quaternion.copyFrom(quaternion3);
            matrix3f2.loadIdentity();
            matrix3f2.set(0, 0, j);
            matrix3f2.set(2, 2, j);
            matrix3f2.set(2, 0, k);
            matrix3f2.set(0, 2, -k);
            matrix3f2.set(1, 1, l);
            matrix3f.multiply(matrix3f2);
            matrix3f2.transpose();
            matrix3f2.multiply(matrix3f);
            matrix3f.load(matrix3f2);
        }

        if (matrix3f.get(1, 2) * matrix3f.get(1, 2) + matrix3f.get(2, 1) * matrix3f.get(2, 1) > 1.0E-6F) {
            Pair<Float, Float> pair3 = method_22849(matrix3f.get(1, 1), 0.5F * (matrix3f.get(1, 2) + matrix3f.get(2, 1)), matrix3f.get(2, 2));
            Float float_4 = pair3.getFirst();
            Float float_5 = pair3.getSecond();
            Quaternion quaternion4 = new Quaternion(float_4, 0.0F, 0.0F, float_5);
            float m = float_5 * float_5 - float_4 * float_4;
            float n = -2.0F * float_4 * float_5;
            float o = float_5 * float_5 + float_4 * float_4;
            quaternion.copyFrom(quaternion4);
            matrix3f2.loadIdentity();
            matrix3f2.set(1, 1, m);
            matrix3f2.set(2, 2, m);
            matrix3f2.set(2, 1, -n);
            matrix3f2.set(1, 2, n);
            matrix3f2.set(0, 0, o);
            matrix3f.multiply(matrix3f2);
            matrix3f2.transpose();
            matrix3f2.multiply(matrix3f);
            matrix3f.load(matrix3f2);
        }

        return quaternion;
    }

    public void transpose() {
        this.transpose(0, 1);
        this.transpose(0, 2);
        this.transpose(1, 2);
    }

    private void transpose(int i, int j) {
        float f = this.components[i + 3 * j];
        this.components[i + 3 * j] = this.components[j + 3 * i];
        this.components[j + 3 * i] = f;
    }

    public Triple<Quaternion, Vector3f, Quaternion> method_22853() {
        Quaternion quaternion = new Quaternion(0.0F, 0.0F, 0.0F, 1.0F);
        Quaternion quaternion2 = new Quaternion(0.0F, 0.0F, 0.0F, 1.0F);
        Matrix3f matrix3f = new Matrix3f(this, true);
        matrix3f.multiply(this);

        for (int i = 0; i < 5; i++) {
            quaternion2.copyFrom(method_22857(matrix3f));
        }

        quaternion2.method_22873();
        Matrix3f matrix3f2 = new Matrix3f(this);
        matrix3f2.multiply(new Matrix3f(quaternion2));
        float f = 1.0F;
        Pair<Float, Float> pair = method_22848(matrix3f2.get(0, 0), matrix3f2.get(1, 0));
        Float float_ = pair.getFirst();
        Float float_2 = pair.getSecond();
        float g = float_2 * float_2 - float_ * float_;
        float h = -2.0F * float_ * float_2;
        float j = float_2 * float_2 + float_ * float_;
        Quaternion quaternion3 = new Quaternion(0.0F, 0.0F, float_, float_2);
        quaternion.copyFrom(quaternion3);
        Matrix3f matrix3f3 = new Matrix3f();
        matrix3f3.loadIdentity();
        matrix3f3.set(0, 0, g);
        matrix3f3.set(1, 1, g);
        matrix3f3.set(1, 0, h);
        matrix3f3.set(0, 1, -h);
        matrix3f3.set(2, 2, j);
        f *= j;
        matrix3f3.multiply(matrix3f2);
        pair = method_22848(matrix3f3.get(0, 0), matrix3f3.get(2, 0));
        float k = -pair.getFirst();
        Float float_3 = pair.getSecond();
        float l = float_3 * float_3 - k * k;
        float m = -2.0F * k * float_3;
        float n = float_3 * float_3 + k * k;
        Quaternion quaternion4 = new Quaternion(0.0F, k, 0.0F, float_3);
        quaternion.copyFrom(quaternion4);
        Matrix3f matrix3f4 = new Matrix3f();
        matrix3f4.loadIdentity();
        matrix3f4.set(0, 0, l);
        matrix3f4.set(2, 2, l);
        matrix3f4.set(2, 0, -m);
        matrix3f4.set(0, 2, m);
        matrix3f4.set(1, 1, n);
        f *= n;
        matrix3f4.multiply(matrix3f3);
        pair = method_22848(matrix3f4.get(1, 1), matrix3f4.get(2, 1));
        Float float_4 = pair.getFirst();
        Float float_5 = pair.getSecond();
        float o = float_5 * float_5 - float_4 * float_4;
        float p = -2.0F * float_4 * float_5;
        float q = float_5 * float_5 + float_4 * float_4;
        Quaternion quaternion5 = new Quaternion(float_4, 0.0F, 0.0F, float_5);
        quaternion.copyFrom(quaternion5);
        Matrix3f matrix3f5 = new Matrix3f();
        matrix3f5.loadIdentity();
        matrix3f5.set(1, 1, o);
        matrix3f5.set(2, 2, o);
        matrix3f5.set(2, 1, p);
        matrix3f5.set(1, 2, -p);
        matrix3f5.set(0, 0, q);
        f *= q;
        matrix3f5.multiply(matrix3f4);
        f = 1.0F / f;
        quaternion.method_22872((float)Math.sqrt(f));
        Vector3f vector3f = new Vector3f(matrix3f5.get(0, 0) * f, matrix3f5.get(1, 1) * f, matrix3f5.get(2, 2) * f);
        return Triple.of(quaternion, vector3f, quaternion2);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            Matrix3f matrix3f = (Matrix3f)object;
            return Arrays.equals(this.components, matrix3f.components);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(this.components);
    }

    public void load(Matrix3f matrix3f) {
        System.arraycopy(matrix3f.components, 0, this.components, 0, 9);
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("Matrix3f:\n");

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                stringBuilder.append(this.components[i + j * 3]);
                if (j != 2) {
                    stringBuilder.append(" ");
                }
            }

            stringBuilder.append("\n");
        }

        return stringBuilder.toString();
    }

    public void loadIdentity() {
        this.components[0] = 1.0F;
        this.components[1] = 0.0F;
        this.components[2] = 0.0F;
        this.components[3] = 0.0F;
        this.components[4] = 1.0F;
        this.components[5] = 0.0F;
        this.components[6] = 0.0F;
        this.components[7] = 0.0F;
        this.components[8] = 1.0F;
    }

    public float determinantAndAdjugate() {
        float f = this.minor(1, 2, 1, 2);
        float g = -this.minor(1, 2, 0, 2);
        float h = this.minor(1, 2, 0, 1);
        float i = -this.minor(0, 2, 1, 2);
        float j = this.minor(0, 2, 0, 2);
        float k = -this.minor(0, 2, 0, 1);
        float l = this.minor(0, 1, 1, 2);
        float m = -this.minor(0, 1, 0, 2);
        float n = this.minor(0, 1, 0, 1);
        float o = this.get(0, 0) * f + this.get(0, 1) * g + this.get(0, 2) * h;
        this.set(0, 0, f);
        this.set(1, 0, g);
        this.set(2, 0, h);
        this.set(0, 1, i);
        this.set(1, 1, j);
        this.set(2, 1, k);
        this.set(0, 2, l);
        this.set(1, 2, m);
        this.set(2, 2, n);
        return o;
    }

    public float determinant() {
        float f = this.minor(1, 2, 1, 2);
        float g = -this.minor(1, 2, 0, 2);
        float h = this.minor(1, 2, 0, 1);
        return this.get(0, 0) * f + this.get(0, 1) * g + this.get(0, 2) * h;
    }

    private float minor(int i, int j, int k, int l) {
        return this.get(i, k) * this.get(j, l) - this.get(i, l) * this.get(j, k);
    }

    public float get(int i, int j) {
        return this.components[3 * j + i];
    }

    public void set(int i, int j, float f) {
        this.components[3 * j + i] = f;
    }

    public void multiply(Matrix3f matrix3f) {
        float[] fs = Arrays.copyOf(this.components, 9);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                this.components[i + j * 3] = 0.0F;

                for (int k = 0; k < 3; k++) {
                    this.components[i + j * 3] = this.components[i + j * 3] + fs[i + k * 3] * matrix3f.components[k + j * 3];
                }
            }
        }
    }

    public void multiply(float f) {
        for (int i = 0; i < 9; i++) {
            this.components[i] = this.components[i] * f;
        }
    }
}

