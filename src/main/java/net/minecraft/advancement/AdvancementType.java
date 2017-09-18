package net.minecraft.advancement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Formatting;

public enum AdvancementType {
    TASK("task", 0, Formatting.GREEN),
    CHALLENGE("challenge", 26, Formatting.DARK_PURPLE),
    GOAL("goal", 52, Formatting.GREEN);

    private final String type;
    private final int textureOffset;
    private final Formatting color;

    AdvancementType(String string, int i, Formatting formatting) {
        this.type = string;
        this.textureOffset = i;
        this.color = formatting;
    }

    public String getType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public int getTextureOffset() {
        return this.textureOffset;
    }

    public static AdvancementType fromString(String type) {
        for (AdvancementType advancementType : values()) {
            if (advancementType.type.equals(type)) {
                return advancementType;
            }
        }

        throw new IllegalArgumentException("Unknown frame type '" + type + "'");
    }

    public Formatting getColor() {
        return this.color;
    }
}

