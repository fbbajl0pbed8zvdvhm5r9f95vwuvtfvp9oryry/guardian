package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum ConfirmationType {
    WARNING("Warning!", 16711680),
    INFO("Info!", 8226750);

    public final int color;
    public final String text;

    ConfirmationType(String var3, int var4) {
        this.text = var3;
        this.color = var4;
    }
}

