package net.minecraft.block.enums;

import net.minecraft.util.StringIdentifiable;

public enum ChestType implements StringIdentifiable {
    SINGLE("single", 0),
    LEFT("left", 2),
    RIGHT("right", 1);

    public static final ChestType[] VALUES = values();
    private final String name;
    private final int opposite;

    ChestType(String string, int i) {
        this.name = string;
        this.opposite = i;
    }

    @Override
    public String asString() {
        return this.name;
    }

    public ChestType getOpposite() {
        return VALUES[this.opposite];
    }
}

