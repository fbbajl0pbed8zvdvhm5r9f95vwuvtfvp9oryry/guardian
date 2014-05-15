package net.minecraft.client.gui.spectator;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
final class SpectatorMenu__53806397 implements SpectatorMenuItem {
    @Override
    public void select(SpectatorMenu var1) {
    }

    @Override
    public Text getDisplayName() {
        return new LiteralText("");
    }

    @Override
    public void render(float var1, int var2) {
    }

    @Override
    public boolean isEnabled() {
        return false;
    }
}

