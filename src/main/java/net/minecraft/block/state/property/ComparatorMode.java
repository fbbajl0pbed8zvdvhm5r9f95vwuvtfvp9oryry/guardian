package net.minecraft.block.state.property;

import net.minecraft.util.StringSerializable;

public enum ComparatorMode implements StringSerializable {
    COMPARE("compare"),
    SUBTRACT("subtract");

    private final String name;

    ComparatorMode(String string) {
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

