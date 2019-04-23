package net.minecraft.block.enums;

import net.minecraft.util.SnakeCaseIdentifiable;

public enum BedPart implements SnakeCaseIdentifiable {
    field_12560("head"),
    field_12557("foot");

    private final String name;

    BedPart(String string) {
        this.name = string;
    }

    @Override
    public String toString() {
        return this.name;
    }

    @Override
    public String toSnakeCase() {
        return this.name;
    }
}

