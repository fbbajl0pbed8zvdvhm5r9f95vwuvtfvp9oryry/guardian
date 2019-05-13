package net.minecraft.block.enums;

import net.minecraft.util.StringIdentifiable;

public enum Attachment implements StringIdentifiable {
    field_17098("floor"),
    field_17099("ceiling"),
    field_17100("single_wall"),
    field_17101("double_wall");

    private final String name;

    Attachment(String string) {
        this.name = string;
    }

    @Override
    public String asString() {
        return this.name;
    }
}

