package net.minecraft.block.enums;

import net.minecraft.util.StringIdentifiable;

public enum BedPart implements StringIdentifiable {
    HEAD("head"),
    FOOT("foot");

    private final String name;

    BedPart(String var3) {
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

