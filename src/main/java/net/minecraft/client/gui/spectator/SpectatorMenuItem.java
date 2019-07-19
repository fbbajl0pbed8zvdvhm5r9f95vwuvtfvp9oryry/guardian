package net.minecraft.client.gui.spectator;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public interface SpectatorMenuItem {
    void selectItem(SpectatorMenu var1);

    Component getName();

    void renderIcon(float var1, int var2);

    boolean isEnabled();
}

