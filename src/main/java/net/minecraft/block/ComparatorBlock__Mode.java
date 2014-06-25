package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum ComparatorBlock__Mode implements StringSerializable {
    COMPARE("compare"),
    SUBTRACT("subtract");

    private final String key;

    ComparatorBlock__Mode(String var3) {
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

