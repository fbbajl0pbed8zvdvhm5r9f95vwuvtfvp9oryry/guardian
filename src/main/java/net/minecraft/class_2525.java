package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum class_2525 {
    POSITION("Position"),
    NORMAL("Normal"),
    COLOR("Vertex Color"),
    UV("UV"),
    MATRIX("Bone Matrix"),
    BLEND_WEIGHT("Blend Weight"),
    PADDING("Padding");

    private final String field_11254;

    class_2525(String var3) {
        this.field_11254 = var3;
    }

    public String method_10357() {
        return this.field_11254;
    }
}

