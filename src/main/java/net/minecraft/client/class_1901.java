package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum class_1901 {
    NONE(0),
    LINEAR(2);

    private final int field_8164;

    class_1901(int var3) {
        this.field_8164 = var3;
    }

    public int method_7082() {
        return this.field_8164;
    }
}

