package net.minecraft.world.tick;

public enum TickPriority {
    EXTREMELY_HIGH(-3),
    VERY_HIGH(-2),
    HIGH(-1),
    NORMAL(0),
    LOW(1),
    VERY_LOW(2),
    EXTREMELY_LOW(3);

    private final int id;

    TickPriority(int i) {
        this.id = i;
    }

    public static TickPriority byId(int i) {
        for (TickPriority tickPriority : values()) {
            if (tickPriority.id == i) {
                return tickPriority;
            }
        }

        return i < EXTREMELY_HIGH.id ? EXTREMELY_HIGH : EXTREMELY_LOW;
    }

    public int getId() {
        return this.id;
    }
}

