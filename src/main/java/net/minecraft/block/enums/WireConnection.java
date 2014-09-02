package net.minecraft.block.enums;

import net.minecraft.util.StringIdentifiable;

enum WireConnection implements StringIdentifiable {
    UP("up"),
    SIDE("side"),
    NONE("none");

    private final String name;

    WireConnection(String var3) {
        this.name = var3;
    }

    @Override
    public String toString() {
        return this.asString();
    }

    @Override
    public String asString() {
        return this.name;
    }
}

