package net.minecraft.block.state.property;

import net.minecraft.util.StringSerializable;

public enum BambooLeaves implements StringSerializable {
    f_0126596("none"),
    f_3503324("small"),
    f_6119958("large");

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

