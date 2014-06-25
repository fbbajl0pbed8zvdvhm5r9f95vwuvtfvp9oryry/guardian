package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum StairsBlock__Half implements StringSerializable {
    TOP("top"),
    BOTTOM("bottom");

    private final String key;

    StairsBlock__Half(String var3) {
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

