package net.minecraft.advancements;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;

public enum FrameType {
    TASK("task", 0, ChatFormatting.GREEN),
    CHALLENGE("challenge", 26, ChatFormatting.DARK_PURPLE),
    GOAL("goal", 52, ChatFormatting.GREEN);

    private final String name;
    private final int texture;
    private final ChatFormatting chatColor;
    private final Component displayName;

    FrameType(String name, int texture, ChatFormatting chatColor) {
        this.name = name;
        this.texture = texture;
        this.chatColor = chatColor;
        this.displayName = new TranslatableComponent("advancements.toast." + name);
    }

    public String getName() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public int getTexture() {
        return this.texture;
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

    @Environment(EnvType.CLIENT)
    public Component getDisplayName() {
        return this.displayName;
    }
}

