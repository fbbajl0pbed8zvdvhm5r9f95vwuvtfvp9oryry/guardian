package com.mojang.math;

import net.minecraft.util.Mth;

public final class Quaternion {
    public static final Quaternion ONE = new Quaternion(0.0F, 0.0F, 0.0F, 1.0F);
    private float i;
    private float j;
    private float k;
    private float r;

    public Quaternion(float i, float j, float k, float r) {
        this.i = i;
        this.j = j;
        this.k = k;
        this.r = r;
    }

    public Quaternion(Vector3f rotationAxis, float rotationAngle, boolean degrees) {
        if (degrees) {
            rotationAngle *= (float) (Math.PI / 180.0);
        }

        float f = sin(rotationAngle / 2.0F);
        this.i = rotationAxis.x() * f;
        this.j = rotationAxis.y() * f;
        this.k = rotationAxis.z() * f;
        this.r = cos(rotationAngle / 2.0F);
    }

    public Quaternion(float x, float y, float z, boolean degrees) {
        if (degrees) {
            x *= (float) (Math.PI / 180.0);
            y *= (float) (Math.PI / 180.0);
            z *= (float) (Math.PI / 180.0);
        }

        float f = sin(0.5F * x);
        float g = cos(0.5F * x);
        float h = sin(0.5F * y);
        float i = cos(0.5F * y);
        float j = sin(0.5F * z);
        float k = cos(0.5F * z);
        this.i = f * i * k + g * h * j;
        this.j = g * h * k - f * i * j;
        this.k = f * h * k + g * i * j;
        this.r = g * i * k - f * h * j;
    }

    public Quaternion(Quaternion other) {
        this.i = other.i;
        this.j = other.j;
        this.k = other.k;
        this.r = other.r;
    }

    public static Quaternion fromYXZ(float y, float x, float z) {
        Quaternion quaternion = ONE.copy();
        quaternion.mul(new Quaternion(0.0F, (float)Math.sin(y / 2.0F), 0.0F, (float)Math.cos(y / 2.0F)));
        quaternion.mul(new Quaternion((float)Math.sin(x / 2.0F), 0.0F, 0.0F, (float)Math.cos(x / 2.0F)));
        quaternion.mul(new Quaternion(0.0F, 0.0F, (float)Math.sin(z / 2.0F), (float)Math.cos(z / 2.0F)));
        return quaternion;
    }

    public static Quaternion fromXYZDegrees(Vector3f degreesVector) {
        return fromXYZ((float)Math.toRadians(degreesVector.x()), (float)Math.toRadians(degreesVector.y()), (float)Math.toRadians(degreesVector.z()));
    }

    public static Quaternion fromXYZ(Vector3f radiansVector) {
        return fromXYZ(radiansVector.x(), radiansVector.y(), radiansVector.z());
    }

    public static Quaternion fromXYZ(float x, float y, float z) {
        Quaternion quaternion = ONE.copy();
        quaternion.mul(new Quaternion((float)Math.sin(x / 2.0F), 0.0F, 0.0F, (float)Math.cos(x / 2.0F)));
        quaternion.mul(new Quaternion(0.0F, (float)Math.sin(y / 2.0F), 0.0F, (float)Math.cos(y / 2.0F)));
        quaternion.mul(new Quaternion(0.0F, 0.0F, (float)Math.sin(z / 2.0F), (float)Math.cos(z / 2.0F)));
        return quaternion;
    }

    public Vector3f toXYZ() {
        float f = this.r() * this.r();
        float g = this.i() * this.i();
        float h = this.j() * this.j();
        float i = this.k() * this.k();
        float j = f + g + h + i;
        float k = 2.0F * this.r() * this.i() - 2.0F * this.j() * this.k();
        float l = (float)Math.asin(k / j);
        return Math.abs(k) > 0.999F * j
            ? new Vector3f(2.0F * (float)Math.atan2(this.i(), this.r()), l, 0.0F)
            : new Vector3f(
                (float)Math.atan2(2.0F * this.j() * this.k() + 2.0F * this.i() * this.r(), f - g - h + i),
                l,
                (float)Math.atan2(2.0F * this.i() * this.j() + 2.0F * this.r() * this.k(), f + g - h - i)
            );
    }

    public Vector3f toXYZDegrees() {
        Vector3f vector3f = this.toXYZ();
        return new Vector3f((float)Math.toDegrees(vector3f.x()), (float)Math.toDegrees(vector3f.y()), (float)Math.toDegrees(vector3f.z()));
    }

    public Vector3f toYXZ() {
        float f = this.r() * this.r();
        float g = this.i() * this.i();
        float h = this.j() * this.j();
        float i = this.k() * this.k();
        float j = f + g + h + i;
        float k = 2.0F * this.r() * this.i() - 2.0F * this.j() * this.k();
        float l = (float)Math.asin(k / j);
        return Math.abs(k) > 0.999F * j
            ? new Vector3f(l, 2.0F * (float)Math.atan2(this.j(), this.r()), 0.0F)
            : new Vector3f(
                l,
                (float)Math.atan2(2.0F * this.i() * this.k() + 2.0F * this.j() * this.r(), f - g - h + i),
                (float)Math.atan2(2.0F * this.i() * this.j() + 2.0F * this.r() * this.k(), f - g + h - i)
            );
    }

    public Vector3f toYXZDegrees() {
        Vector3f vector3f = this.toYXZ();
        return new Vector3f((float)Math.toDegrees(vector3f.x()), (float)Math.toDegrees(vector3f.y()), (float)Math.toDegrees(vector3f.z()));
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (other != null && this.getClass() == other.getClass()) {
            Quaternion quaternion = (Quaternion)other;
            if (Float.compare(quaternion.i, this.i) != 0) {
                return false;
            } else if (Float.compare(quaternion.j, this.j) != 0) {
                return false;
            } else {
                return Float.compare(quaternion.k, this.k) != 0 ? false : Float.compare(quaternion.r, this.r) == 0;
            }
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int i = Float.floatToIntBits(this.i);
        i = 31 * i + Float.floatToIntBits(this.j);
        i = 31 * i + Float.floatToIntBits(this.k);
        return 31 * i + Float.floatToIntBits(this.r);
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("Quaternion[").append(this.r()).append(" + ");
        stringBuilder.append(this.i()).append("i + ");
        stringBuilder.append(this.j()).append("j + ");
        stringBuilder.append(this.k()).append("k]");
        return stringBuilder.toString();
    }

    public float i() {
        return this.i;
    }

    public float j() {
        return this.j;
    }

    public float k() {
        return this.k;
    }

    public float r() {
        return this.r;
    }

    public void mul(Quaternion other) {
        float f = this.i();
        float g = this.j();
        float h = this.k();
        float i = this.r();
        float j = other.i();
        float k = other.j();
        float l = other.k();
        float m = other.r();
        this.i = i * j + f * m + g * l - h * k;
        this.j = i * k - f * l + g * m + h * j;
        this.k = i * l + f * k - g * j + h * m;
        this.r = i * m - f * j - g * k - h * l;
    }

    public void mul(float multiplier) {
        this.i *= multiplier;
        this.j *= multiplier;
        this.k *= multiplier;
        this.r *= multiplier;
    }

    public void conj() {
        this.i = -this.i;
        this.j = -this.j;
        this.k = -this.k;
    }

    public void set(float i, float j, float k, float r) {
        this.i = i;
        this.j = j;
        this.k = k;
        this.r = r;
    }

    private static float cos(float angle) {
        return (float)Math.cos(angle);
    }

    private static float sin(float angle) {
        return (float)Math.sin(angle);
    }

    public void normalize() {
        float f = this.i() * this.i() + this.j() * this.j() + this.k() * this.k() + this.r() * this.r();
        if (f > 1.0E-6F) {
            float g = Mth.fastInvSqrt(f);
            this.i *= g;
            this.j *= g;
            this.k *= g;
            this.r *= g;
        } else {
            this.i = 0.0F;
            this.j = 0.0F;
            this.k = 0.0F;
            this.r = 0.0F;
        }
    }

    public void slerp(Quaternion other, float percentage) {
        throw new UnsupportedOperationException();
    }

    public Quaternion copy() {
        return new Quaternion(this);
    }
}

