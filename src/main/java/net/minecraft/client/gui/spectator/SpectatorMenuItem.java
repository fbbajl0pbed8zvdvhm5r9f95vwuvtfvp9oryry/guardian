package net.minecraft.client.gui.spectator;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public interface SpectatorMenuItem {
    void selectItem(SpectatorMenu var1);

    Component getName();

    void renderIcon(GuiGraphics var1, float var2, int var3);

    boolean isEnabled();
}

