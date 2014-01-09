package net.minecraft.util.math;

public enum Direction__AxisDirection {
    POSITIVE(1, "Towards positive"),
    NEGATIVE(-1, "Towards negative");

    private final int offset;
    private final String description;

    Direction__AxisDirection(int var3, String var4) {
        this.offset = var3;
        this.description = var4;
    }

    public int getOffset() {
        return this.offset;
    }

    @Override
    public String toString() {
        return this.description;
    }
}

