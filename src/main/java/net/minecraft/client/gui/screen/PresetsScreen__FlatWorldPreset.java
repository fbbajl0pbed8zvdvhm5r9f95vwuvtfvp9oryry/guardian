package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;

@Environment(EnvType.CLIENT)
class PresetsScreen__FlatWorldPreset {
    public Item presetItem;
    public String presetName;
    public String presetLayers;

    public PresetsScreen__FlatWorldPreset(Item var1, String var2, String var3) {
        this.presetItem = var1;
        this.presetName = var2;
        this.presetLayers = var3;
    }
}

