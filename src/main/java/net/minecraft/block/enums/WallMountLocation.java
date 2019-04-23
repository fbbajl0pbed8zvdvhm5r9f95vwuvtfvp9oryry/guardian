package net.minecraft.block.enums;

import net.minecraft.util.SnakeCaseIdentifiable;

public enum WallMountLocation implements SnakeCaseIdentifiable {
    field_12475("floor"),
    field_12471("wall"),
    field_12473("ceiling");

    private final String name;

    WallMountLocation(String string) {
        this.name = string;
    }

    @Override
    public String toSnakeCase() {
        return this.name;
    }
}

