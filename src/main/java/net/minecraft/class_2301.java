package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_2301 extends class_2306 {
    private final boolean field_10387;

    public class_2301(int var1, String var2, boolean var3, boolean var4) {
        super(var1, var2, var3);
        this.field_10387 = var4;
    }

    public boolean method_9493() {
        return this.field_10387;
    }
}

