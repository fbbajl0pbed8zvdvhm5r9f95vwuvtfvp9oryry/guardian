package net.minecraft.block.enums;

import net.minecraft.util.StringIdentifiable;

public enum ChestType implements StringIdentifiable {
    field_12569("single", 0),
    field_12574("left", 2),
    field_12571("right", 1);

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

