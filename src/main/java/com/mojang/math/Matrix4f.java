package com.mojang.math;

import java.nio.FloatBuffer;

public final class Matrix4f {
    private static final int ORDER = 4;
    protected float m00;
    protected float m01;
    protected float m02;
    protected float m03;
    protected float m10;
    protected float m11;
    protected float m12;
    protected float m13;
    protected float m20;
    protected float m21;
    protected float m22;
    protected float m23;
    protected float m30;
    protected float m31;
    protected float m32;
    protected float m33;

    public Matrix4f() {
    }

    public Matrix4f(Matrix4f other) {
        this.m00 = other.m00;
        this.m01 = other.m01;
        this.m02 = other.m02;
        this.m03 = other.m03;
        this.m10 = other.m10;
        this.m11 = other.m11;
        this.m12 = other.m12;
        this.m13 = other.m13;
        this.m20 = other.m20;
        this.m21 = other.m21;
        this.m22 = other.m22;
        this.m23 = other.m23;
        this.m30 = other.m30;
        this.m31 = other.m31;
        this.m32 = other.m32;
        this.m33 = other.m33;
    }

    public Matrix4f(Quaternion quaternion) {
        float f = quaternion.i();
        float g = quaternion.j();
        float h = quaternion.k();
        float i = quaternion.r();
        float j = 2.0F * f * f;
        float k = 2.0F * g * g;
        float l = 2.0F * h * h;
        this.m00 = 1.0F - k - l;
        this.m11 = 1.0F - l - j;
        this.m22 = 1.0F - j - k;
        this.m33 = 1.0F;
        float m = f * g;
        float n = g * h;
        float o = h * f;
        float p = f * i;
        float q = g * i;
        float r = h * i;
        this.m10 = 2.0F * (m + r);
        this.m01 = 2.0F * (m - r);
        this.m20 = 2.0F * (o - q);
        this.m02 = 2.0F * (o + q);
        this.m21 = 2.0F * (n + p);
        this.m12 = 2.0F * (n - p);
    }

    public boolean isInteger() {
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.m30 = 1.0F;
        matrix4f.m31 = 1.0F;
        matrix4f.m32 = 1.0F;
        matrix4f.m33 = 0.0F;
        Matrix4f matrix4f2 = this.copy();
        matrix4f2.multiply(matrix4f);
        return isInteger(matrix4f2.m00 / matrix4f2.m03)
            && isInteger(matrix4f2.m10 / matrix4f2.m13)
            && isInteger(matrix4f2.m20 / matrix4f2.m23)
            && isInteger(matrix4f2.m01 / matrix4f2.m03)
            && isInteger(matrix4f2.m11 / matrix4f2.m13)
            && isInteger(matrix4f2.m21 / matrix4f2.m23)
            && isInteger(matrix4f2.m02 / matrix4f2.m03)
            && isInteger(matrix4f2.m12 / matrix4f2.m13)
            && isInteger(matrix4f2.m22 / matrix4f2.m23);
    }

    private static boolean isInteger(float value) {
        return Math.abs(value - Math.round(value)) <= 1.0E-5;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        } else if (other != null && this.getClass() == other.getClass()) {
            Matrix4f matrix4f = (Matrix4f)other;
            return Float.compare(matrix4f.m00, this.m00) == 0
                && Float.compare(matrix4f.m01, this.m01) == 0
                && Float.compare(matrix4f.m02, this.m02) == 0
                && Float.compare(matrix4f.m03, this.m03) == 0
                && Float.compare(matrix4f.m10, this.m10) == 0
                && Float.compare(matrix4f.m11, this.m11) == 0
                && Float.compare(matrix4f.m12, this.m12) == 0
                && Float.compare(matrix4f.m13, this.m13) == 0
                && Float.compare(matrix4f.m20, this.m20) == 0
                && Float.compare(matrix4f.m21, this.m21) == 0
                && Float.compare(matrix4f.m22, this.m22) == 0
                && Float.compare(matrix4f.m23, this.m23) == 0
                && Float.compare(matrix4f.m30, this.m30) == 0
                && Float.compare(matrix4f.m31, this.m31) == 0
                && Float.compare(matrix4f.m32, this.m32) == 0
                && Float.compare(matrix4f.m33, this.m33) == 0;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int i = this.m00 != 0.0F ? Float.floatToIntBits(this.m00) : 0;
        i = 31 * i + (this.m01 != 0.0F ? Float.floatToIntBits(this.m01) : 0);
        i = 31 * i + (this.m02 != 0.0F ? Float.floatToIntBits(this.m02) : 0);
        i = 31 * i + (this.m03 != 0.0F ? Float.floatToIntBits(this.m03) : 0);
        i = 31 * i + (this.m10 != 0.0F ? Float.floatToIntBits(this.m10) : 0);
        i = 31 * i + (this.m11 != 0.0F ? Float.floatToIntBits(this.m11) : 0);
        i = 31 * i + (this.m12 != 0.0F ? Float.floatToIntBits(this.m12) : 0);
        i = 31 * i + (this.m13 != 0.0F ? Float.floatToIntBits(this.m13) : 0);
        i = 31 * i + (this.m20 != 0.0F ? Float.floatToIntBits(this.m20) : 0);
        i = 31 * i + (this.m21 != 0.0F ? Float.floatToIntBits(this.m21) : 0);
        i = 31 * i + (this.m22 != 0.0F ? Float.floatToIntBits(this.m22) : 0);
        i = 31 * i + (this.m23 != 0.0F ? Float.floatToIntBits(this.m23) : 0);
        i = 31 * i + (this.m30 != 0.0F ? Float.floatToIntBits(this.m30) : 0);
        i = 31 * i + (this.m31 != 0.0F ? Float.floatToIntBits(this.m31) : 0);
        i = 31 * i + (this.m32 != 0.0F ? Float.floatToIntBits(this.m32) : 0);
        return 31 * i + (this.m33 != 0.0F ? Float.floatToIntBits(this.m33) : 0);
    }

    private static int bufferIndex(int x, int y) {
        return y * 4 + x;
    }

    public void load(FloatBuffer buffer) {
        this.m00 = buffer.get(bufferIndex(0, 0));
        this.m01 = buffer.get(bufferIndex(0, 1));
        this.m02 = buffer.get(bufferIndex(0, 2));
        this.m03 = buffer.get(bufferIndex(0, 3));
        this.m10 = buffer.get(bufferIndex(1, 0));
        this.m11 = buffer.get(bufferIndex(1, 1));
        this.m12 = buffer.get(bufferIndex(1, 2));
        this.m13 = buffer.get(bufferIndex(1, 3));
        this.m20 = buffer.get(bufferIndex(2, 0));
        this.m21 = buffer.get(bufferIndex(2, 1));
        this.m22 = buffer.get(bufferIndex(2, 2));
        this.m23 = buffer.get(bufferIndex(2, 3));
        this.m30 = buffer.get(bufferIndex(3, 0));
        this.m31 = buffer.get(bufferIndex(3, 1));
        this.m32 = buffer.get(bufferIndex(3, 2));
        this.m33 = buffer.get(bufferIndex(3, 3));
    }

    public void loadTransposed(FloatBuffer buffer) {
        this.m00 = buffer.get(bufferIndex(0, 0));
        this.m01 = buffer.get(bufferIndex(1, 0));
        this.m02 = buffer.get(bufferIndex(2, 0));
        this.m03 = buffer.get(bufferIndex(3, 0));
        this.m10 = buffer.get(bufferIndex(0, 1));
        this.m11 = buffer.get(bufferIndex(1, 1));
        this.m12 = buffer.get(bufferIndex(2, 1));
        this.m13 = buffer.get(bufferIndex(3, 1));
        this.m20 = buffer.get(bufferIndex(0, 2));
        this.m21 = buffer.get(bufferIndex(1, 2));
        this.m22 = buffer.get(bufferIndex(2, 2));
        this.m23 = buffer.get(bufferIndex(3, 2));
        this.m30 = buffer.get(bufferIndex(0, 3));
        this.m31 = buffer.get(bufferIndex(1, 3));
        this.m32 = buffer.get(bufferIndex(2, 3));
        this.m33 = buffer.get(bufferIndex(3, 3));
    }

    public void load(FloatBuffer buffer, boolean transpose) {
        if (transpose) {
            this.loadTransposed(buffer);
        } else {
            this.load(buffer);
        }
    }

    public void load(Matrix4f other) {
        this.m00 = other.m00;
        this.m01 = other.m01;
        this.m02 = other.m02;
        this.m03 = other.m03;
        this.m10 = other.m10;
        this.m11 = other.m11;
        this.m12 = other.m12;
        this.m13 = other.m13;
        this.m20 = other.m20;
        this.m21 = other.m21;
        this.m22 = other.m22;
        this.m23 = other.m23;
        this.m30 = other.m30;
        this.m31 = other.m31;
        this.m32 = other.m32;
        this.m33 = other.m33;
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("Matrix4f:\n");
        stringBuilder.append(this.m00);
        stringBuilder.append(" ");
        stringBuilder.append(this.m01);
        stringBuilder.append(" ");
        stringBuilder.append(this.m02);
        stringBuilder.append(" ");
        stringBuilder.append(this.m03);
        stringBuilder.append("\n");
        stringBuilder.append(this.m10);
        stringBuilder.append(" ");
        stringBuilder.append(this.m11);
        stringBuilder.append(" ");
        stringBuilder.append(this.m12);
        stringBuilder.append(" ");
        stringBuilder.append(this.m13);
        stringBuilder.append("\n");
        stringBuilder.append(this.m20);
        stringBuilder.append(" ");
        stringBuilder.append(this.m21);
        stringBuilder.append(" ");
        stringBuilder.append(this.m22);
        stringBuilder.append(" ");
        stringBuilder.append(this.m23);
        stringBuilder.append("\n");
        stringBuilder.append(this.m30);
        stringBuilder.append(" ");
        stringBuilder.append(this.m31);
        stringBuilder.append(" ");
        stringBuilder.append(this.m32);
        stringBuilder.append(" ");
        stringBuilder.append(this.m33);
        stringBuilder.append("\n");
        return stringBuilder.toString();
    }

    public void store(FloatBuffer buffer) {
        buffer.put(bufferIndex(0, 0), this.m00);
        buffer.put(bufferIndex(0, 1), this.m01);
        buffer.put(bufferIndex(0, 2), this.m02);
        buffer.put(bufferIndex(0, 3), this.m03);
        buffer.put(bufferIndex(1, 0), this.m10);
        buffer.put(bufferIndex(1, 1), this.m11);
        buffer.put(bufferIndex(1, 2), this.m12);
        buffer.put(bufferIndex(1, 3), this.m13);
        buffer.put(bufferIndex(2, 0), this.m20);
        buffer.put(bufferIndex(2, 1), this.m21);
        buffer.put(bufferIndex(2, 2), this.m22);
        buffer.put(bufferIndex(2, 3), this.m23);
        buffer.put(bufferIndex(3, 0), this.m30);
        buffer.put(bufferIndex(3, 1), this.m31);
        buffer.put(bufferIndex(3, 2), this.m32);
        buffer.put(bufferIndex(3, 3), this.m33);
    }

    public void storeTransposed(FloatBuffer buffer) {
        buffer.put(bufferIndex(0, 0), this.m00);
        buffer.put(bufferIndex(1, 0), this.m01);
        buffer.put(bufferIndex(2, 0), this.m02);
        buffer.put(bufferIndex(3, 0), this.m03);
        buffer.put(bufferIndex(0, 1), this.m10);
        buffer.put(bufferIndex(1, 1), this.m11);
        buffer.put(bufferIndex(2, 1), this.m12);
        buffer.put(bufferIndex(3, 1), this.m13);
        buffer.put(bufferIndex(0, 2), this.m20);
        buffer.put(bufferIndex(1, 2), this.m21);
        buffer.put(bufferIndex(2, 2), this.m22);
        buffer.put(bufferIndex(3, 2), this.m23);
        buffer.put(bufferIndex(0, 3), this.m30);
        buffer.put(bufferIndex(1, 3), this.m31);
        buffer.put(bufferIndex(2, 3), this.m32);
        buffer.put(bufferIndex(3, 3), this.m33);
    }

    public void store(FloatBuffer buffer, boolean transpose) {
        if (transpose) {
            this.storeTransposed(buffer);
        } else {
            this.store(buffer);
        }
    }

    public void setIdentity() {
        this.m00 = 1.0F;
        this.m01 = 0.0F;
        this.m02 = 0.0F;
        this.m03 = 0.0F;
        this.m10 = 0.0F;
        this.m11 = 1.0F;
        this.m12 = 0.0F;
        this.m13 = 0.0F;
        this.m20 = 0.0F;
        this.m21 = 0.0F;
        this.m22 = 1.0F;
        this.m23 = 0.0F;
        this.m30 = 0.0F;
        this.m31 = 0.0F;
        this.m32 = 0.0F;
        this.m33 = 1.0F;
    }

    public float adjugateAndDet() {
        float f = this.m00 * this.m11 - this.m01 * this.m10;
        float g = this.m00 * this.m12 - this.m02 * this.m10;
        float h = this.m00 * this.m13 - this.m03 * this.m10;
        float i = this.m01 * this.m12 - this.m02 * this.m11;
        float j = this.m01 * this.m13 - this.m03 * this.m11;
        float k = this.m02 * this.m13 - this.m03 * this.m12;
        float l = this.m20 * this.m31 - this.m21 * this.m30;
        float m = this.m20 * this.m32 - this.m22 * this.m30;
        float n = this.m20 * this.m33 - this.m23 * this.m30;
        float o = this.m21 * this.m32 - this.m22 * this.m31;
        float p = this.m21 * this.m33 - this.m23 * this.m31;
        float q = this.m22 * this.m33 - this.m23 * this.m32;
        float r = this.m11 * q - this.m12 * p + this.m13 * o;
        float s = -this.m10 * q + this.m12 * n - this.m13 * m;
        float t = this.m10 * p - this.m11 * n + this.m13 * l;
        float u = -this.m10 * o + this.m11 * m - this.m12 * l;
        float v = -this.m01 * q + this.m02 * p - this.m03 * o;
        float w = this.m00 * q - this.m02 * n + this.m03 * m;
        float x = -this.m00 * p + this.m01 * n - this.m03 * l;
        float y = this.m00 * o - this.m01 * m + this.m02 * l;
        float z = this.m31 * k - this.m32 * j + this.m33 * i;
        float ab = -this.m30 * k + this.m32 * h - this.m33 * g;
        float bb = this.m30 * j - this.m31 * h + this.m33 * f;
        float cb = -this.m30 * i + this.m31 * g - this.m32 * f;
        float db = -this.m21 * k + this.m22 * j - this.m23 * i;
        float eb = this.m20 * k - this.m22 * h + this.m23 * g;
        float fb = -this.m20 * j + this.m21 * h - this.m23 * f;
        float gb = this.m20 * i - this.m21 * g + this.m22 * f;
        this.m00 = r;
        this.m10 = s;
        this.m20 = t;
        this.m30 = u;
        this.m01 = v;
        this.m11 = w;
        this.m21 = x;
        this.m31 = y;
        this.m02 = z;
        this.m12 = ab;
        this.m22 = bb;
        this.m32 = cb;
        this.m03 = db;
        this.m13 = eb;
        this.m23 = fb;
        this.m33 = gb;
        return f * q - g * p + h * o + i * n - j * m + k * l;
    }

    public float determinant() {
        float f = this.m00 * this.m11 - this.m01 * this.m10;
        float g = this.m00 * this.m12 - this.m02 * this.m10;
        float h = this.m00 * this.m13 - this.m03 * this.m10;
        float i = this.m01 * this.m12 - this.m02 * this.m11;
        float j = this.m01 * this.m13 - this.m03 * this.m11;
        float k = this.m02 * this.m13 - this.m03 * this.m12;
        float l = this.m20 * this.m31 - this.m21 * this.m30;
        float m = this.m20 * this.m32 - this.m22 * this.m30;
        float n = this.m20 * this.m33 - this.m23 * this.m30;
        float o = this.m21 * this.m32 - this.m22 * this.m31;
        float p = this.m21 * this.m33 - this.m23 * this.m31;
        float q = this.m22 * this.m33 - this.m23 * this.m32;
        return f * q - g * p + h * o + i * n - j * m + k * l;
    }

    public void transpose() {
        float f = this.m10;
        this.m10 = this.m01;
        this.m01 = f;
        f = this.m20;
        this.m20 = this.m02;
        this.m02 = f;
        f = this.m21;
        this.m21 = this.m12;
        this.m12 = f;
        f = this.m30;
        this.m30 = this.m03;
        this.m03 = f;
        f = this.m31;
        this.m31 = this.m13;
        this.m13 = f;
        f = this.m32;
        this.m32 = this.m23;
        this.m23 = f;
    }

    public boolean invert() {
        float f = this.adjugateAndDet();
        if (Math.abs(f) > 1.0E-6F) {
            this.multiply(f);
            return true;
        } else {
            return false;
        }
    }

    public void multiply(Matrix4f other) {
        float f = this.m00 * other.m00 + this.m01 * other.m10 + this.m02 * other.m20 + this.m03 * other.m30;
        float g = this.m00 * other.m01 + this.m01 * other.m11 + this.m02 * other.m21 + this.m03 * other.m31;
        float h = this.m00 * other.m02 + this.m01 * other.m12 + this.m02 * other.m22 + this.m03 * other.m32;
        float i = this.m00 * other.m03 + this.m01 * other.m13 + this.m02 * other.m23 + this.m03 * other.m33;
        float j = this.m10 * other.m00 + this.m11 * other.m10 + this.m12 * other.m20 + this.m13 * other.m30;
        float k = this.m10 * other.m01 + this.m11 * other.m11 + this.m12 * other.m21 + this.m13 * other.m31;
        float l = this.m10 * other.m02 + this.m11 * other.m12 + this.m12 * other.m22 + this.m13 * other.m32;
        float m = this.m10 * other.m03 + this.m11 * other.m13 + this.m12 * other.m23 + this.m13 * other.m33;
        float n = this.m20 * other.m00 + this.m21 * other.m10 + this.m22 * other.m20 + this.m23 * other.m30;
        float o = this.m20 * other.m01 + this.m21 * other.m11 + this.m22 * other.m21 + this.m23 * other.m31;
        float p = this.m20 * other.m02 + this.m21 * other.m12 + this.m22 * other.m22 + this.m23 * other.m32;
        float q = this.m20 * other.m03 + this.m21 * other.m13 + this.m22 * other.m23 + this.m23 * other.m33;
        float r = this.m30 * other.m00 + this.m31 * other.m10 + this.m32 * other.m20 + this.m33 * other.m30;
        float s = this.m30 * other.m01 + this.m31 * other.m11 + this.m32 * other.m21 + this.m33 * other.m31;
        float t = this.m30 * other.m02 + this.m31 * other.m12 + this.m32 * other.m22 + this.m33 * other.m32;
        float u = this.m30 * other.m03 + this.m31 * other.m13 + this.m32 * other.m23 + this.m33 * other.m33;
        this.m00 = f;
        this.m01 = g;
        this.m02 = h;
        this.m03 = i;
        this.m10 = j;
        this.m11 = k;
        this.m12 = l;
        this.m13 = m;
        this.m20 = n;
        this.m21 = o;
        this.m22 = p;
        this.m23 = q;
        this.m30 = r;
        this.m31 = s;
        this.m32 = t;
        this.m33 = u;
    }

    public void multiply(Quaternion quaternion) {
        this.multiply(new Matrix4f(quaternion));
    }

    public void multiply(float multiplier) {
        this.m00 *= multiplier;
        this.m01 *= multiplier;
        this.m02 *= multiplier;
        this.m03 *= multiplier;
        this.m10 *= multiplier;
        this.m11 *= multiplier;
        this.m12 *= multiplier;
        this.m13 *= multiplier;
        this.m20 *= multiplier;
        this.m21 *= multiplier;
        this.m22 *= multiplier;
        this.m23 *= multiplier;
        this.m30 *= multiplier;
        this.m31 *= multiplier;
        this.m32 *= multiplier;
        this.m33 *= multiplier;
    }

    public void add(Matrix4f other) {
        this.m00 = this.m00 + other.m00;
        this.m01 = this.m01 + other.m01;
        this.m02 = this.m02 + other.m02;
        this.m03 = this.m03 + other.m03;
        this.m10 = this.m10 + other.m10;
        this.m11 = this.m11 + other.m11;
        this.m12 = this.m12 + other.m12;
        this.m13 = this.m13 + other.m13;
        this.m20 = this.m20 + other.m20;
        this.m21 = this.m21 + other.m21;
        this.m22 = this.m22 + other.m22;
        this.m23 = this.m23 + other.m23;
        this.m30 = this.m30 + other.m30;
        this.m31 = this.m31 + other.m31;
        this.m32 = this.m32 + other.m32;
        this.m33 = this.m33 + other.m33;
    }

    public void subtract(Matrix4f other) {
        this.m00 = this.m00 - other.m00;
        this.m01 = this.m01 - other.m01;
        this.m02 = this.m02 - other.m02;
        this.m03 = this.m03 - other.m03;
        this.m10 = this.m10 - other.m10;
        this.m11 = this.m11 - other.m11;
        this.m12 = this.m12 - other.m12;
        this.m13 = this.m13 - other.m13;
        this.m20 = this.m20 - other.m20;
        this.m21 = this.m21 - other.m21;
        this.m22 = this.m22 - other.m22;
        this.m23 = this.m23 - other.m23;
        this.m30 = this.m30 - other.m30;
        this.m31 = this.m31 - other.m31;
        this.m32 = this.m32 - other.m32;
        this.m33 = this.m33 - other.m33;
    }

    public float trace() {
        return this.m00 + this.m11 + this.m22 + this.m33;
    }

    public static Matrix4f perspective(double fov, float aspectRatio, float nearPlane, float farPlane) {
        float f = (float)(1.0 / Math.tan(fov * (float) (Math.PI / 180.0) / 2.0));
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.m00 = f / aspectRatio;
        matrix4f.m11 = f;
        matrix4f.m22 = (farPlane + nearPlane) / (nearPlane - farPlane);
        matrix4f.m32 = -1.0F;
        matrix4f.m23 = 2.0F * farPlane * nearPlane / (nearPlane - farPlane);
        return matrix4f;
    }

    public static Matrix4f orthographic(float width, float height, float nearPlane, float farPlane) {
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.m00 = 2.0F / width;
        matrix4f.m11 = 2.0F / height;
        float f = farPlane - nearPlane;
        matrix4f.m22 = -2.0F / f;
        matrix4f.m33 = 1.0F;
        matrix4f.m03 = -1.0F;
        matrix4f.m13 = 1.0F;
        matrix4f.m23 = -(farPlane + nearPlane) / f;
        return matrix4f;
    }

    public static Matrix4f orthographic(float minX, float maxX, float minY, float maxY, float minZ, float maxZ) {
        Matrix4f matrix4f = new Matrix4f();
        float f = maxX - minX;
        float g = minY - maxY;
        float h = maxZ - minZ;
        matrix4f.m00 = 2.0F / f;
        matrix4f.m11 = 2.0F / g;
        matrix4f.m22 = -2.0F / h;
        matrix4f.m03 = -(maxX + minX) / f;
        matrix4f.m13 = -(minY + maxY) / g;
        matrix4f.m23 = -(maxZ + minZ) / h;
        matrix4f.m33 = 1.0F;
        return matrix4f;
    }

    public void translate(Vector3f vector) {
        this.m03 = this.m03 + vector.x();
        this.m13 = this.m13 + vector.y();
        this.m23 = this.m23 + vector.z();
    }

    public Matrix4f copy() {
        return new Matrix4f(this);
    }

    public void multiplyWithTranslation(float scalarX, float scalarY, float scalarZ) {
        this.m03 = this.m00 * scalarX + this.m01 * scalarY + this.m02 * scalarZ + this.m03;
        this.m13 = this.m10 * scalarX + this.m11 * scalarY + this.m12 * scalarZ + this.m13;
        this.m23 = this.m20 * scalarX + this.m21 * scalarY + this.m22 * scalarZ + this.m23;
        this.m33 = this.m30 * scalarX + this.m31 * scalarY + this.m32 * scalarZ + this.m33;
    }

    public static Matrix4f createScaleMatrix(float scalarX, float scalarY, float scalarZ) {
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.m00 = scalarX;
        matrix4f.m11 = scalarY;
        matrix4f.m22 = scalarZ;
        matrix4f.m33 = 1.0F;
        return matrix4f;
    }

    public static Matrix4f createTranslateMatrix(float x, float y, float z) {
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.m00 = 1.0F;
        matrix4f.m11 = 1.0F;
        matrix4f.m22 = 1.0F;
        matrix4f.m33 = 1.0F;
        matrix4f.m03 = x;
        matrix4f.m13 = y;
        matrix4f.m23 = z;
        return matrix4f;
    }
}

