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

    private FrameType(String string, ChatFormatting chatFormatting) {
        this.name = string;
        this.chatColor = chatFormatting;
        this.displayName = Component.translatable("advancements.toast." + string);
    }

    public String getName() {
        return this.name;
    }

    public static FrameType byName(String string) {
        FrameType[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            FrameType frameType = var1[var3];
            if (frameType.name.equals(string)) {
                return frameType;
            }
        }

        throw new IllegalArgumentException("Unknown frame type '" + string + "'");
    }

    public ChatFormatting getChatColor() {
        return this.chatColor;
    }

    public Component getDisplayName() {
        return this.displayName;
    }
}

