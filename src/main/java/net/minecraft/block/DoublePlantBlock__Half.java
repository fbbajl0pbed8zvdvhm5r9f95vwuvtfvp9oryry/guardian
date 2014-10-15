package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum DoublePlantBlock__Half implements StringSerializable {
    UPPER,
    LOWER;

    @Override
    public String toString() {
        return this.serializeToString();
    }

    @Override
    public String serializeToString() {
        return this == UPPER ? "upper" : "lower";
    }
}

