package net.minecraft.client.gui.screen.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface GeneratorOptionSlider__ValueFormatter {
    String formatValue(int i, String string, float f);
}

