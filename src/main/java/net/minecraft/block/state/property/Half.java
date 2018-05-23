package net.minecraft.block.state.property;

import net.minecraft.util.StringSerializable;

public enum Half implements StringSerializable {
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

