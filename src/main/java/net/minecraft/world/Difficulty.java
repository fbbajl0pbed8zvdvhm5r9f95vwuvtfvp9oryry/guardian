package net.minecraft.world;

public enum Difficulty {
    PEACEFUL(0, "options.difficulty.peaceful"),
    EASY(1, "options.difficulty.easy"),
    NORMAL(2, "options.difficulty.normal"),
    HARD(3, "options.difficulty.hard");

    private static final Difficulty[] BY_ID = new Difficulty[values().length];
    private final int id;
    private final String key;

    Difficulty(int var3, String var4) {
        this.id = var3;
        this.key = var4;
    }

    public int getId() {
        return this.id;
    }

    public static Difficulty byId(int var0) {
        return BY_ID[var0 % BY_ID.length];
    }

    public String getKey() {
        return this.key;
    }

    static {
        for (Difficulty var3 : values()) {
            BY_ID[var3.id] = var3;
        }
    }
}

