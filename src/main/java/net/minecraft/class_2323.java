package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.hud.SpectatorHud;
import net.minecraft.client.gui.hud.spectator.SpectatorMenu;
import net.minecraft.client.gui.hud.spectator.SpectatorMenuCommand;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
class class_2323 implements SpectatorMenuCommand {
    private class_2323() {
    }

    @Override
    public void use(SpectatorMenu var1) {
        var1.close();
    }

    @Override
    public Text getName() {
        return new LiteralText("Close menu");
    }

    @Override
    public void renderIcon(float var1, int var2) {
        MinecraftClient.getInstance().getTextureManager().bindTexture(SpectatorHud.SPECTATOR_TEXTURE);
        DrawableHelper.drawTexture(0, 0, 128.0F, 0.0F, 16, 16, 256.0F, 256.0F);
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}

