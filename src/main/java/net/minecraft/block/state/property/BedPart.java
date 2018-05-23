package net.minecraft.block.state.property;

import net.minecraft.util.StringSerializable;

public enum BedPart implements StringSerializable {
    HEAD("head"),
    FOOT("foot");

    private final String name;

    BedPart(String string) {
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

