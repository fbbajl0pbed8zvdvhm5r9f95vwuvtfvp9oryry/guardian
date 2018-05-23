package net.minecraft.block.state.property;

import net.minecraft.util.StringSerializable;

public enum DoorHinge implements StringSerializable {
    LEFT,
    RIGHT;

    @Override
    public String toString() {
        return this.serializeToString();
    }

    @Override
    public String serializeToString() {
        return this == LEFT ? "left" : "right";
    }
}

