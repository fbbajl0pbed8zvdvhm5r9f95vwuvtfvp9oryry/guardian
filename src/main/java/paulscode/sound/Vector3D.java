package paulscode.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Vector3D {
    public float field_4100;
    public float field_4101;
    public float field_4102;

    public Vector3D() {
        this.field_4100 = 0.0F;
        this.field_4101 = 0.0F;
        this.field_4102 = 0.0F;
    }

    public Vector3D(float var1, float var2, float var3) {
        this.field_4100 = var1;
        this.field_4101 = var2;
        this.field_4102 = var3;
    }

    public Vector3D clone() {
        return new Vector3D(this.field_4100, this.field_4101, this.field_4102);
    }

    public Vector3D cross(Vector3D var1, Vector3D var2) {
        return new Vector3D(
            var1.field_4101 * var2.field_4102 - var2.field_4101 * var1.field_4102,
            var1.field_4102 * var2.field_4100 - var2.field_4102 * var1.field_4100,
            var1.field_4100 * var2.field_4101 - var2.field_4100 * var1.field_4101
        );
    }

    public Vector3D cross(Vector3D var1) {
        return new Vector3D(
            this.field_4101 * var1.field_4102 - var1.field_4101 * this.field_4102,
            this.field_4102 * var1.field_4100 - var1.field_4102 * this.field_4100,
            this.field_4100 * var1.field_4101 - var1.field_4100 * this.field_4101
        );
    }

    public float dot(Vector3D var1, Vector3D var2) {
        return var1.field_4100 * var2.field_4100 + var1.field_4101 * var2.field_4101 + var1.field_4102 * var2.field_4102;
    }

    public float dot(Vector3D var1) {
        return this.field_4100 * var1.field_4100 + this.field_4101 * var1.field_4101 + this.field_4102 * var1.field_4102;
    }

    public Vector3D add(Vector3D var1, Vector3D var2) {
        return new Vector3D(var1.field_4100 + var2.field_4100, var1.field_4101 + var2.field_4101, var1.field_4102 + var2.field_4102);
    }

    public Vector3D add(Vector3D var1) {
        return new Vector3D(this.field_4100 + var1.field_4100, this.field_4101 + var1.field_4101, this.field_4102 + var1.field_4102);
    }

    public Vector3D subtract(Vector3D var1, Vector3D var2) {
        return new Vector3D(var1.field_4100 - var2.field_4100, var1.field_4101 - var2.field_4101, var1.field_4102 - var2.field_4102);
    }

    public Vector3D subtract(Vector3D var1) {
        return new Vector3D(this.field_4100 - var1.field_4100, this.field_4101 - var1.field_4101, this.field_4102 - var1.field_4102);
    }

    public float length() {
        return (float)Math.sqrt(this.field_4100 * this.field_4100 + this.field_4101 * this.field_4101 + this.field_4102 * this.field_4102);
    }

    public void normalize() {
        double var1 = Math.sqrt(this.field_4100 * this.field_4100 + this.field_4101 * this.field_4101 + this.field_4102 * this.field_4102);
        this.field_4100 = (float)(this.field_4100 / var1);
        this.field_4101 = (float)(this.field_4101 / var1);
        this.field_4102 = (float)(this.field_4102 / var1);
    }

    @Override
    public String toString() {
        return "Vector3D (" + this.field_4100 + ", " + this.field_4101 + ", " + this.field_4102 + ")";
    }
}

