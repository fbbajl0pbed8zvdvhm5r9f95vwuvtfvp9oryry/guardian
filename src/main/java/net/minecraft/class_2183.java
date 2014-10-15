package net.minecraft;

import net.minecraft.util.StringIdentifiable;

public enum class_2183 implements StringIdentifiable {
    UPPER,
    LOWER;

    @Override
    public String toString() {
        return this.asString();
    }

    @Override
    public String asString() {
        return this == UPPER ? "upper" : "lower";
    }
}

