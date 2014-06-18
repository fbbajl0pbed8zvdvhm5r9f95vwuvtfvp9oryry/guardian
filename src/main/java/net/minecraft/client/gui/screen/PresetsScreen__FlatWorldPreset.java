package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;

@Environment(EnvType.CLIENT)
class PresetsScreen__FlatWorldPreset {
    public Item presetItem;
    public int presetItemMetadata;
    public String presetName;
    public String presetLayers;

    public PresetsScreen__FlatWorldPreset(Item var1, int var2, String var3, String var4) {
        this.presetItem = var1;
        this.presetItemMetadata = var2;
        this.presetName = var3;
        this.presetLayers = var4;
    }
}

