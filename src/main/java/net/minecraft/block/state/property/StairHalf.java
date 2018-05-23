package net.minecraft.block.state.property;

import net.minecraft.util.StringSerializable;

public enum StairHalf implements StringSerializable {
    TOP("top"),
    BOTTOM("bottom");

    private final String name;

    StairHalf(String string) {
        this.name = string;
    }

    @Override
    public String toString() {
        return this.name;
    }

    @Override
    public String serializeToString() {
        return this.name;
    }
}

