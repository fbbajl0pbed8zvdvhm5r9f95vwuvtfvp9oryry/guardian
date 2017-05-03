package net.minecraft.advancement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Formatting;

public enum FrameType {
    TASK("task", 0, Formatting.GREEN),
    CHALLENGE("challenge", 26, Formatting.DARK_PURPLE),
    GOAL("goal", 52, Formatting.GREEN);

    private final String key;
    private final int id;
    private final Formatting color;

    FrameType(String string, int i, Formatting formatting) {
        this.key = string;
        this.id = i;
        this.color = formatting;
    }

    public String getKey() {
        return this.key;
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    public static FrameType byKey(String string) {
        for (FrameType frameType : values()) {
            if (frameType.key.equals(string)) {
                return frameType;
            }
        }

        throw new IllegalArgumentException("Unknown frame type '" + string + "'");
    }

    public Formatting getColor() {
        return this.color;
    }
}

