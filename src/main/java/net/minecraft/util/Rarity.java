package net.minecraft.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum Rarity {
    COMMON(15, "Common"),
    UNCOMMON(14, "Uncommon"),
    RARE(11, "Rare"),
    EPIC(13, "Epic");

    public final int field_4389;
    public final String name;

    Rarity(int var3, String var4) {
        this.field_4389 = var3;
        this.name = var4;
    }
}

