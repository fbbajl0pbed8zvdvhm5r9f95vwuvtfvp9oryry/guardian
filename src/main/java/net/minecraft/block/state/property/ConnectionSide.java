package net.minecraft.block.state.property;

import net.minecraft.util.StringSerializable;

public enum ConnectionSide implements StringSerializable {
    UP("up"),
    SIDE("side"),
    NONE("none");

    private final String name;

    ConnectionSide(String string) {
        this.name = string;
    }

    @Override
    public String toString() {
        return this.serializeToString();
    }

    @Override
    public String serializeToString() {
        return this.name;
    }
}

