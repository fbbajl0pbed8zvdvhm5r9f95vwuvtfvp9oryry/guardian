package net.minecraft.block;

import net.minecraft.util.StringSerializable;

enum RedstoneWireBlock__ConnectionSide implements StringSerializable {
    UP("up"),
    SIDE("side"),
    NONE("none");

    private final String name;

    RedstoneWireBlock__ConnectionSide(String var3) {
        this.name = var3;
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

