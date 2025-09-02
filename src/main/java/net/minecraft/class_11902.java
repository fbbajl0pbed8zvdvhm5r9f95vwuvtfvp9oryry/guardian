package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class class_11902 {
    private Vec3d field_62568 = Vec3d.ZERO;
    private float field_62569;
    private float field_62570;
    private double field_62571;
    private double field_62572;
    private double field_62573;
    private double field_62574;
    private double field_62575;
    private double field_62576;
    private float field_62577;
    private float field_62578;

    public void method_74198(Vec3d vec3d, Vec3d vec3d2) {
        this.field_62570 = this.field_62569;
        this.field_62568 = vec3d2;
        this.method_74197(vec3d);
    }

    public void method_74196(float f) {
        this.field_62569 += f;
    }

    public Vec3d method_74195() {
        return this.field_62568;
    }

    private void method_74197(Vec3d vec3d) {
        this.field_62574 = this.field_62571;
        this.field_62575 = this.field_62572;
        this.field_62576 = this.field_62573;
        double d = vec3d.getX() - this.field_62571;
        double e = vec3d.getY() - this.field_62572;
        double f = vec3d.getZ() - this.field_62573;
        double g = 10.0;
        if (!(d > 10.0) && !(d < -10.0)) {
            this.field_62571 += d * 0.25;
        } else {
            this.field_62571 = vec3d.getX();
            this.field_62574 = this.field_62571;
        }

        if (!(e > 10.0) && !(e < -10.0)) {
            this.field_62572 += e * 0.25;
        } else {
            this.field_62572 = vec3d.getY();
            this.field_62575 = this.field_62572;
        }

        if (!(f > 10.0) && !(f < -10.0)) {
            this.field_62573 += f * 0.25;
        } else {
            this.field_62573 = vec3d.getZ();
            this.field_62576 = this.field_62573;
        }
    }

    public double method_74200(float f) {
        return MathHelper.lerp(f, this.field_62574, this.field_62571);
    }

    public double method_74201(float f) {
        return MathHelper.lerp(f, this.field_62575, this.field_62572);
    }

    public double method_74202(float f) {
        return MathHelper.lerp(f, this.field_62576, this.field_62573);
    }

    public void method_74203(float f) {
        this.field_62578 = this.field_62577;
        this.field_62577 = this.field_62577 + (f - this.field_62577) * 0.4F;
    }

    public void method_74199() {
        this.field_62578 = this.field_62577;
        this.field_62577 = 0.0F;
    }

    public float method_74204(float f) {
        return MathHelper.lerp(f, this.field_62578, this.field_62577);
    }

    public float method_74205(float f) {
        float g = this.field_62569 - this.field_62570;
        return -(this.field_62569 + g * f);
    }

    public float method_74206(float f) {
        return MathHelper.lerp(f, this.field_62570, this.field_62569);
    }
}

