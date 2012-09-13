package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class PresetsScreen__FlatWorldPreset {
    public int icon;
    public String presetName;
    public String presetLayers;

    public PresetsScreen__FlatWorldPreset(int var1, String var2, String var3) {
        this.icon = var1;
        this.presetName = var2;
        this.presetLayers = var3;
    }
}

