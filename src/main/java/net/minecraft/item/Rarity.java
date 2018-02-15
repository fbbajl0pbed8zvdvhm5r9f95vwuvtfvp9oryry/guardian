package net.minecraft.item;

import net.minecraft.text.Formatting;

public enum Rarity {
    COMMON(Formatting.WHITE),
    UNCOMMON(Formatting.YELLOW),
    RARE(Formatting.AQUA),
    EPIC(Formatting.LIGHT_PURPLE);

    public final Formatting formatting;

    Rarity(Formatting formatting) {
        this.formatting = formatting;
    }
}

