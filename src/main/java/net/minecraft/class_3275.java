package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum class_3275 {
    OBTAINED(0),
    UNOBTAINED(1);

    private final int field_16006;

    class_3275(int i) {
        this.field_16006 = i;
    }

    public int method_14542() {
        return this.field_16006;
    }
}

