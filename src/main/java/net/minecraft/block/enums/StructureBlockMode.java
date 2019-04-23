package net.minecraft.block.enums;

import net.minecraft.util.SnakeCaseIdentifiable;

public enum StructureBlockMode implements SnakeCaseIdentifiable {
    field_12695("save"),
    field_12697("load"),
    field_12699("corner"),
    field_12696("data");

    private final String name;

    StructureBlockMode(String string) {
        this.name = string;
    }

    @Override
    public String toSnakeCase() {
        return this.name;
    }
}

