package net.minecraft.client.gui.spectator;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public interface SpectatorMenuItem {
    void select(SpectatorMenu spectatorMenu);

    Text getDisplayName();

    void render(float f, int i);

    boolean isEnabled();
}

