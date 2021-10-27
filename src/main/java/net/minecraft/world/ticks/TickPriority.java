package net.minecraft.world.ticks;

public enum TickPriority {
    EXTREMELY_HIGH(-3),
    VERY_HIGH(-2),
    HIGH(-1),
    NORMAL(0),
    LOW(1),
    VERY_LOW(2),
    EXTREMELY_LOW(3);

    private final int value;

    private TickPriority(int i) {
        this.value = i;
    }

    public static TickPriority byValue(int i) {
        TickPriority[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            TickPriority tickPriority = var1[var3];
            if (tickPriority.value == i) {
                return tickPriority;
            }
        }

        if (i < EXTREMELY_HIGH.value) {
            return EXTREMELY_HIGH;
        } else {
            return EXTREMELY_LOW;
        }
    }

    public int getValue() {
        return this.value;
    }
}

