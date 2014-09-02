package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_2307 extends class_2306 {
    private final class_2296 field_10396;
    private final float field_10397;
    private final float field_10398;
    private final float field_10399;

    public class_2307(int var1, String var2, boolean var3, class_2296 var4, float var5, float var6, float var7) {
        super(var1, var2, var3);
        this.field_10396 = var4;
        this.field_10397 = var5;
        this.field_10398 = var6;
        this.field_10399 = var7;
    }

    public class_2296 method_9515() {
        return this.field_10396;
    }

    public float method_9516() {
        return this.field_10397;
    }

    public float method_9517() {
        return this.field_10398;
    }

    public float method_9518() {
        return this.field_10399;
    }
}

