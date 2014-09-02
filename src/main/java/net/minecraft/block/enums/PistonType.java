package net.minecraft.block.enums;

import net.minecraft.util.StringIdentifiable;

public enum PistonType implements StringIdentifiable {
    DEFAULT("normal"),
    STICKY("sticky");

    private final String name;

    PistonType(String var3) {
        this.name = var3;
    }

    @Override
    public String toString() {
        return this.name;
    }

    @Override
    public String asString() {
        return this.name;
    }
}

