package net.minecraft;

public enum class_2055 {
    PERFORM_RESPAWN(0),
    REQUEST_STATS(1),
    OPEN_INVENTORY_ACHIEVEMENT(2);

    private final int field_8767;
    private static final class_2055[] field_8768 = new class_2055[values().length];

    class_2055(int var3) {
        this.field_8767 = var3;
    }

    static {
        for (class_2055 var3 : values()) {
            field_8768[var3.field_8767] = var3;
        }
    }
}

