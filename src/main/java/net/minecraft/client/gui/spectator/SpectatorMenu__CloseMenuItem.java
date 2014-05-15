package net.minecraft.client.gui.spectator;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
class SpectatorMenu__CloseMenuItem implements SpectatorMenuItem {
    private SpectatorMenu__CloseMenuItem() {
    }

    @Override
    public void select(SpectatorMenu var1) {
        var1.close();
    }

    @Override
    public Text getDisplayName() {
        return new LiteralText("Close menu");
    }

    @Override
    public void render(float var1, int var2) {
        Minecraft.getInstance().getTextureManager().bind(SpectatorGui.SPECTATOR_WIDGETS_LOCATION);
        GuiElement.drawTexture(0, 0, 128.0F, 0.0F, 16, 16, 256.0F, 256.0F);
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}

