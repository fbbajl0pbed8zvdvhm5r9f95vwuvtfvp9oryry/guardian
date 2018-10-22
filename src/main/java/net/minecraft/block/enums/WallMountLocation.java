package net.minecraft.block.enums;

import net.minecraft.util.StringIdentifiable;

public enum WallMountLocation implements StringIdentifiable {
    FLOOR("floor"),
    WALL("wall"),
    CEILING("ceiling");

    private final String name;

    WallMountLocation(String string) {
        this.name = string;
    }

    @Override
    public String asString() {
        return this.name;
    }
}

