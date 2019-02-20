package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.widget.Widget;

@Environment(EnvType.CLIENT)
public abstract class Overlay extends GuiElement implements Widget {
    public boolean isPauseScreen() {
        return true;
    }
}

