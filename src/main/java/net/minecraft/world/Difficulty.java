package net.minecraft.world;

import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public enum Difficulty {
    PEACEFUL(0, "peaceful"),
    EASY(1, "easy"),
    NORMAL(2, "normal"),
    HARD(3, "hard");

    private static final Difficulty[] BY_ID = new Difficulty[values().length];
    private final int id;
    private final String key;

    Difficulty(int i, String string) {
        this.id = i;
        this.key = string;
    }

    public int getId() {
        return this.id;
    }

    public Text getDisplayName() {
        return new TranslatableText("options.difficulty." + this.key);
    }

    public static Difficulty byId(int i) {
        return BY_ID[i % BY_ID.length];
    }

    public String getKey() {
        return this.key;
    }

    static {
        for (Difficulty difficulty : values()) {
            BY_ID[difficulty.id] = difficulty;
        }
    }
}

