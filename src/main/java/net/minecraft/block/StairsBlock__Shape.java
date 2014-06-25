package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum StairsBlock__Shape implements StringSerializable {
    STRAIGHT("straight"),
    INNER_LEFT("inner_left"),
    INNER_RIGHT("inner_right"),
    OUTER_LEFT("outer_left"),
    OUTER_RIGHT("outer_right");

    private final String key;

    StairsBlock__Shape(String var3) {
        this.key = var3;
    }

    @Override
    public String toString() {
        return this.key;
    }

    @Override
    public String serializeToString() {
        return this.key;
    }
}

