package net.minecraft;

public enum class_2062 {
    INTERACT(0),
    ATTACK(1);

    private static final class_2062[] field_8792 = new class_2062[values().length];
    private final int field_8793;

    class_2062(int var3) {
        this.field_8793 = var3;
    }

    static {
        for (class_2062 var3 : values()) {
            field_8792[var3.field_8793] = var3;
        }
    }
}

