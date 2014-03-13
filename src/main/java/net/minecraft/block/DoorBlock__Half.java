package net.minecraft.block;

enum DoorBlock__Half {
    UPPER,
    LOWER;

    @Override
    public String toString() {
        return this == UPPER ? "upper" : "lower";
    }
}

