package net.minecraft.world;

import java.util.Arrays;
import java.util.Comparator;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;

public enum Difficulty {
    PEACEFUL(0, "peaceful"),
    EASY(1, "easy"),
    NORMAL(2, "normal"),
    HARD(3, "hard");

    private static final Difficulty[] BY_ID = (Difficulty[])Arrays.stream(values()).sorted(Comparator.comparingInt(Difficulty::getId)).toArray((i) -> {
        return new Difficulty[i];
    });
    private final int id;
    private final String key;

    private Difficulty(int i, String string) {
        this.id = i;
        this.key = string;
    }

    public int getId() {
        return this.id;
    }

    public Component getDisplayName() {
        return new TranslatableComponent("options.difficulty." + this.key);
    }

    public static Difficulty byId(int i) {
        return BY_ID[i % BY_ID.length];
    }

    @Nullable
    public static Difficulty byName(String string) {
        Difficulty[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            Difficulty difficulty = var1[var3];
            if (difficulty.key.equals(string)) {
                return difficulty;
            }
        }

        return null;
    }

    public String getKey() {
        return this.key;
    }

    @Environment(EnvType.CLIENT)
    public Difficulty nextById() {
        return BY_ID[(this.id + 1) % BY_ID.length];
    }
}

