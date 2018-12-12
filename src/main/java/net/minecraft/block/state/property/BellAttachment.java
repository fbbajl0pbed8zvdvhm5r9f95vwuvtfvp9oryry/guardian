package net.minecraft.block.state.property;

import net.minecraft.util.StringSerializable;

public enum BellAttachment implements StringSerializable {
    FLOOR("floor"),
    CEILING("ceiling"),
    SINGLE_WALL("single_wall"),
    DOUBLE_WALL("double_wall");

    private final String name;

    BellAttachment(String string) {
        this.name = string;
    }

    @Override
    public String serializeToString() {
        return this.name;
    }
}

