package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum PistonHeadBlock__Type implements StringSerializable {
    DEFAULT("default"),
    STICKY("sticky");

    private final String key;

    PistonHeadBlock__Type(String var3) {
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

