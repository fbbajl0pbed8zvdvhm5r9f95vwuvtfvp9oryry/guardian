package net.minecraft.block.state.property;

import net.minecraft.util.StringSerializable;

public enum StructureBlockMode implements StringSerializable {
    SAVE("save"),
    LOAD("load"),
    CORNER("corner"),
    DATA("data");

    private final String name;

    StructureBlockMode(String string) {
        this.name = string;
    }

    @Override
    public String serializeToString() {
        return this.name;
    }
}

