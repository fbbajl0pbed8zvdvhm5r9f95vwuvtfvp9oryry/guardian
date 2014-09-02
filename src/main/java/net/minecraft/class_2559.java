package net.minecraft;

public enum class_2559 {
    POSITIVE(1, "Towards positive"),
    NEGATIVE(-1, "Towards negative");

    private final int field_11474;
    private final String field_11475;

    class_2559(int var3, String var4) {
        this.field_11474 = var3;
        this.field_11475 = var4;
    }

    public int method_10548() {
        return this.field_11474;
    }

    @Override
    public String toString() {
        return this.field_11475;
    }
}

