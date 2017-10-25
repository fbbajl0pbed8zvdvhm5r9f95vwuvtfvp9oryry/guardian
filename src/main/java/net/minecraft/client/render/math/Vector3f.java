package net.minecraft.client.render.math;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;

@Environment(EnvType.CLIENT)
public final class Vector3f {
    private final float[] values;

    public Vector3f(Vector3f vector3f) {
        this.values = Arrays.copyOf(vector3f.values, 3);
    }

    public Vector3f() {
        this.values = new float[3];
    }

    public Vector3f(float f, float g, float h) {
        this.values = new float[]{f, g, h};
    }

    public Vector3f(Direction direction) {
        Vec3i vec3i = direction.getNormal();
        this.values = new float[]{vec3i.getX(), vec3i.getY(), vec3i.getZ()};
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            Vector3f vector3f = (Vector3f)object;
            return Arrays.equals(this.values, vector3f.values);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(this.values);
    }

    public float x() {
        return this.values[0];
    }

    public float y() {
        return this.values[1];
    }

    public float z() {
        return this.values[2];
    }

    public void mul(float f) {
        for (int i = 0; i < 3; i++) {
            this.values[i] = this.values[i] * f;
        }
    }

    public void clamp(float f, float g) {
        this.values[0] = MathHelper.clamp(this.values[0], f, g);
        this.values[1] = MathHelper.clamp(this.values[1], f, g);
        this.values[2] = MathHelper.clamp(this.values[2], f, g);
    }

    public void set(float f, float g, float h) {
        this.values[0] = f;
        this.values[1] = g;
        this.values[2] = h;
    }

    public void add(float f, float g, float h) {
        this.values[0] = this.values[0] + f;
        this.values[1] = this.values[1] + g;
        this.values[2] = this.values[2] + h;
    }

    public void sub(Vector3f vector3f) {
        for (int i = 0; i < 3; i++) {
            this.values[i] = this.values[i] - vector3f.values[i];
        }
    }

    public float dot(Vector3f vector3f) {
        float f = 0.0F;

        for (int i = 0; i < 3; i++) {
            f += this.values[i] * vector3f.values[i];
        }

        return f;
    }

    public void normalize() {
        float f = 0.0F;

        for (int i = 0; i < 3; i++) {
            f += this.values[i] * this.values[i];
        }

        for (int j = 0; j < 3; j++) {
            this.values[j] = this.values[j] / f;
        }
    }

    public void cross(Vector3f vector3f) {
        float f = this.values[0];
        float g = this.values[1];
        float h = this.values[2];
        float i = vector3f.x();
        float j = vector3f.y();
        float k = vector3f.z();
        this.values[0] = g * k - h * j;
        this.values[1] = h * i - f * k;
        this.values[2] = f * j - g * i;
    }
}

