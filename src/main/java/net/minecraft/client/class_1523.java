package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_1523 {
    private final Object field_5929;
    private final Object field_5930;

    protected class_1523(Object var1, Object var2) {
        this.field_5929 = var1;
        this.field_5930 = var2;
    }

    public static class_1523 method_5128(Object var0, Object var1) {
        return new class_1523(var0, var1);
    }

    public Object method_5127() {
        return this.field_5929;
    }

    public Object method_5129() {
        return this.field_5930;
    }
}

