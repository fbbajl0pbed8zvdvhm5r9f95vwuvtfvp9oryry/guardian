package net.minecraft.block.enums;

import net.minecraft.util.SnakeCaseIdentifiable;

public enum ComparatorMode implements SnakeCaseIdentifiable {
    field_12576("compare"),
    field_12578("subtract");

    private final String name;

    ComparatorMode(String string) {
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

