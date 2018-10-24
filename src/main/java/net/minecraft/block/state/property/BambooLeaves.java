package net.minecraft.block.state.property;

import net.minecraft.util.StringSerializable;

public enum BambooLeaves implements StringSerializable {
    NONE("none"),
    SMALL("small"),
    LARGE("large");

    private final String name;

    BambooLeaves(String string) {
        this.name = string;
    }

    @Override
    public String toString() {
        return this.name;
    }

    @Override
    public String serializeToString() {
        return this.name;
    }
}

