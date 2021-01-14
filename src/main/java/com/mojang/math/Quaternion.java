package com.mojang.math;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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

    public Quaternion(Vector3f vector, float angle, boolean degrees) {
        if (degrees) {
            angle *= (float) (Math.PI / 180.0);
        }

        float f = sin(angle / 2.0F);
        this.i = vector.x() * f;
        this.j = vector.y() * f;
        this.k = vector.z() * f;
        this.r = cos(angle / 2.0F);
    }

    @Environment(EnvType.CLIENT)
    public Quaternion(float f, float g, float h, boolean bl) {
        if (bl) {
            f *= (float) (Math.PI / 180.0);
            g *= (float) (Math.PI / 180.0);
            h *= (float) (Math.PI / 180.0);
        }

        float i = sin(0.5F * f);
        float j = cos(0.5F * f);
        float k = sin(0.5F * g);
        float l = cos(0.5F * g);
        float m = sin(0.5F * h);
        float n = cos(0.5F * h);
        this.i = i * l * n + j * k * m;
        this.j = j * k * n - i * l * m;
        this.k = i * k * n + j * l * m;
        this.r = j * l * n - i * k * m;
    }

    public Quaternion(Quaternion other) {
        this.i = other.i;
        this.j = other.j;
        this.k = other.k;
        this.r = other.r;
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

    public void conj() {
        this.i = -this.i;
        this.j = -this.j;
        this.k = -this.k;
    }

    @Environment(EnvType.CLIENT)
    public void mul(float multiplier) {
        this.i *= multiplier;
        this.j *= multiplier;
        this.k *= multiplier;
        this.r *= multiplier;
    }

    @Environment(EnvType.CLIENT)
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

    @Environment(EnvType.CLIENT)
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

    @Environment(EnvType.CLIENT)
    public Quaternion copy() {
        return new Quaternion(this);
    }
}

