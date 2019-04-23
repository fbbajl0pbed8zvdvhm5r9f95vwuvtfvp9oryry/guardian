package net.minecraft.block.enums;

import net.minecraft.util.SnakeCaseIdentifiable;

public enum BambooLeaves implements SnakeCaseIdentifiable {
    field_12469("none"),
    field_12466("small"),
    field_12468("large");

    private final String name;

    BambooLeaves(String string) {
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

