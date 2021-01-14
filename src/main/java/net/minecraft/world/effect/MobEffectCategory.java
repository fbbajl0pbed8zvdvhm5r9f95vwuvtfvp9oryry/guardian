package net.minecraft.world.effect;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;

public enum MobEffectCategory {
    BENEFICIAL(ChatFormatting.BLUE),
    HARMFUL(ChatFormatting.RED),
    NEUTRAL(ChatFormatting.BLUE);

    private final ChatFormatting tooltipFormatting;

    MobEffectCategory(ChatFormatting tooltipFormatting) {
        this.tooltipFormatting = tooltipFormatting;
    }

    @Environment(EnvType.CLIENT)
    public ChatFormatting getTooltipFormatting() {
        return this.tooltipFormatting;
    }
}

