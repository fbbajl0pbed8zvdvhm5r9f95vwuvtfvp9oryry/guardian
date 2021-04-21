package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class class_4184$class_6355 {
    private final Vec3d field_33622;
    private final Vec3d field_33623;
    private final Vec3d field_33624;

    private class_4184$class_6355(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3) {
        this.field_33622 = vec3d;
        this.field_33623 = vec3d2;
        this.field_33624 = vec3d3;
    }

    public Vec3d method_36426() {
        return this.field_33622.add(this.field_33624).add(this.field_33623);
    }

    public Vec3d method_36429() {
        return this.field_33622.add(this.field_33624).subtract(this.field_33623);
    }

    public Vec3d method_36430() {
        return this.field_33622.subtract(this.field_33624).add(this.field_33623);
    }

    public Vec3d method_36431() {
        return this.field_33622.subtract(this.field_33624).subtract(this.field_33623);
    }

    public Vec3d method_36427(float f, float g) {
        return this.field_33622.add(this.field_33624.multiply(g)).subtract(this.field_33623.multiply(f));
    }
}

