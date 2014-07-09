package net.minecraft.block;

import net.minecraft.util.StringSerializable;

public enum BedBlock__Part implements StringSerializable {
    HEAD("head"),
    FOOT("foot");

    private final String key;

    BedBlock__Part(String var3) {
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

