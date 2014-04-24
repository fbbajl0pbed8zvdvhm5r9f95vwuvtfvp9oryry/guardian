package net.minecraft.block;

enum DoublePlantBlock__Half {
    UPPER,
    LOWER;

    @Override
    public String toString() {
        return this == UPPER ? "upper" : "lower";
    }
}

