package net.minecraft.block.state.property;

import net.minecraft.util.StringSerializable;

public enum ChestType implements StringSerializable {
    SINGLE("single", 0),
    LEFT("left", 2),
    RIGHT("right", 1);

    public static final ChestType[] BY_ID = values();
    private final String name;
    private final int oppositeId;

    ChestType(String string, int i) {
        this.name = string;
        this.oppositeId = i;
    }

    @Override
    public String serializeToString() {
        return this.name;
    }

    public ChestType getOpposite() {
        return BY_ID[this.oppositeId];
    }
}

