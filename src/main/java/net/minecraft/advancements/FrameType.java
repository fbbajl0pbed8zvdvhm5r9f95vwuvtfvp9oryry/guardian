package net.minecraft.advancements;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;

public enum FrameType {
    TASK("task", 0, ChatFormatting.GREEN),
    CHALLENGE("challenge", 26, ChatFormatting.DARK_PURPLE),
    GOAL("goal", 52, ChatFormatting.GREEN);

    private final String name;
    private final int texture;
    private final ChatFormatting chatColor;

    FrameType(String string, int i, ChatFormatting chatFormatting) {
        this.name = string;
        this.texture = i;
        this.chatColor = chatFormatting;
    }

    public String getName() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public int getTexture() {
        return this.texture;
    }

    public static FrameType byName(String string) {
        for (FrameType frameType : values()) {
            if (frameType.name.equals(string)) {
                return frameType;
            }
        }

        throw new IllegalArgumentException("Unknown frame type '" + string + "'");
    }

    public ChatFormatting getChatColor() {
        return this.chatColor;
    }
}

