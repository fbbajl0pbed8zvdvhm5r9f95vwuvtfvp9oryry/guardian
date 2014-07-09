package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum DoorBlock__Hinge implements StringSerializable {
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

