package net.minecraft.block.state.property;

import net.minecraft.util.StringSerializable;

public enum PistonType implements StringSerializable {
    NORMAL("normal"),
    STICKY("sticky");

    private final String name;

    PistonType(String string) {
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

