package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.hud.spectator.SpectatorMenu;
import net.minecraft.client.gui.hud.spectator.SpectatorMenuCommand;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
final class class_4750 implements SpectatorMenuCommand {
    @Override
    public void use(SpectatorMenu var1) {
    }

    @Override
    public Text getName() {
        return new LiteralText("");
    }

    @Override
    public void renderIcon(float var1, int var2) {
    }

    @Override
    public boolean isEnabled() {
        return false;
    }
}

