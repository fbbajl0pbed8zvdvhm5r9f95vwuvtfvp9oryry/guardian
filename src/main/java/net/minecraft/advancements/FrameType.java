package net.minecraft.advancements;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public enum FrameType {
    TASK("task", ChatFormatting.GREEN),
    CHALLENGE("challenge", ChatFormatting.DARK_PURPLE),
    GOAL("goal", ChatFormatting.GREEN);

    private final String name;
    private final ChatFormatting chatColor;
    private final Component displayName;

    FrameType(String name, ChatFormatting chatColor) {
        this.name = name;
        this.chatColor = chatColor;
        this.displayName = Component.translatable("advancements.toast." + name);
    }

    public String getName() {
        return this.name;
    }

    public static FrameType byName(String name) {
        for (FrameType frameType : values()) {
            if (frameType.name.equals(name)) {
                return frameType;
            }
        }

        throw new IllegalArgumentException("Unknown frame type '" + name + "'");
    }

    public ChatFormatting getChatColor() {
        return this.chatColor;
    }

    public Component getDisplayName() {
        return this.displayName;
    }
}

