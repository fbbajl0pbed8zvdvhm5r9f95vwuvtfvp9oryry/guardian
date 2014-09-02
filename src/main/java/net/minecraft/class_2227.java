package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class class_2227 {
    private final float[] field_9847;
    private int field_9848;

    public class_2227(float[] var1) {
        this.field_9847 = var1;
        this.field_9848 = 1;
    }

    protected void method_8978() {
        this.field_9848++;
    }

    public float[] method_8979() {
        return this.field_9847;
    }

    @Environment(EnvType.CLIENT)
    public int method_8980() {
        return this.field_9848;
    }
}

