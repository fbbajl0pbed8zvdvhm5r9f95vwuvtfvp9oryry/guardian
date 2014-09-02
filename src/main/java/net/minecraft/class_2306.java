package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_2306 {
    private final int field_10393;
    private final String field_10394;
    private final boolean field_10395;

    public class_2306(int var1, String var2, boolean var3) {
        this.field_10393 = var1;
        this.field_10394 = var2;
        this.field_10395 = var3;
    }

    public int method_9512() {
        return this.field_10393;
    }

    public String method_9513() {
        return this.field_10394;
    }

    public boolean method_9514() {
        return this.field_10395;
    }
}

