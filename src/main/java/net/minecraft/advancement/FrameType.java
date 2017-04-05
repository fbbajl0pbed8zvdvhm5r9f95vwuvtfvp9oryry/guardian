package net.minecraft.advancement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum FrameType {
    TASK("task", 0),
    CHALLENGE("challenge", 26),
    GOAL("goal", 52);

    private final String key;
    private final int id;

    FrameType(String string, int i) {
        this.key = string;
        this.id = i;
    }

    @Environment(EnvType.CLIENT)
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
}

