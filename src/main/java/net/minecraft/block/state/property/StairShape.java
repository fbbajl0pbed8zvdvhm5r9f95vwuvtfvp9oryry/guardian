package net.minecraft.block.state.property;

import net.minecraft.util.StringSerializable;

public enum StairShape implements StringSerializable {
    STRAIGHT("straight"),
    INNER_LEFT("inner_left"),
    INNER_RIGHT("inner_right"),
    OUTER_LEFT("outer_left"),
    OUTER_RIGHT("outer_right");

    private final String name;

    StairShape(String string) {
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

