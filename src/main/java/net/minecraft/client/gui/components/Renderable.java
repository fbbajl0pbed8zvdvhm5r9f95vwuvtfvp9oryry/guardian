package net.minecraft.client.gui.components;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;

@Environment(EnvType.CLIENT)
public interface Renderable {
    void render(final GuiGraphics graphics, int mouseX, int mouseY, final float a);
}

