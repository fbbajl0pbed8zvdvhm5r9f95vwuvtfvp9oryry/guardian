package net.minecraft.world;

public enum Difficulty {
    PEACEFUL(0, "options.difficulty.peaceful"),
    EASY(1, "options.difficulty.easy"),
    NORMAL(2, "options.difficulty.normal"),
    HARD(3, "options.difficulty.hard");

    private static final Difficulty[] DIFFICULTIES = new Difficulty[values().length];
    private final int id;
    private final String name;

    Difficulty(int var3, String var4) {
        this.id = var3;
        this.name = var4;
    }

    public int getId() {
        return this.id;
    }

    public static Difficulty byOrdinal(int var0) {
        return DIFFICULTIES[var0 % DIFFICULTIES.length];
    }

    public String getName() {
        return this.name;
    }

    static {
        for (Difficulty var3 : values()) {
            DIFFICULTIES[var3.id] = var3;
        }
    }
}

