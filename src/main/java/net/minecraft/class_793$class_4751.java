package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum class_793$class_4751 {
    field_21858("front"),
    field_21859("side");

    private final String field_21860;

    class_793$class_4751(String string) {
        this.field_21860 = string;
    }

    public static class_793$class_4751 method_24300(String string) {
        for (class_793$class_4751 enum_ : values()) {
            if (enum_.field_21860.equals(string)) {
                return enum_;
            }
        }

        throw new IllegalArgumentException("Invalid gui light: " + string);
    }

    public boolean method_24299() {
        return this == field_21859;
    }
}

