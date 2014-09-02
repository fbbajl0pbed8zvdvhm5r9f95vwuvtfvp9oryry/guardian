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
class class_2324 implements SpectatorMenuCommand {
    private final int field_10507;
    private final boolean field_10508;

    public class_2324(int var1, boolean var2) {
        this.field_10507 = var1;
        this.field_10508 = var2;
    }

    @Override
    public void use(SpectatorMenu var1) {
        SpectatorMenu.method_9616(var1, this.field_10507);
    }

    @Override
    public Text getName() {
        return this.field_10507 < 0 ? new LiteralText("Previous Page") : new LiteralText("Next Page");
    }

    @Override
    public void renderIcon(float var1, int var2) {
        MinecraftClient.getInstance().getTextureManager().bindTexture(SpectatorHud.SPECTATOR_TEXTURE);
        if (this.field_10507 < 0) {
            DrawableHelper.drawTexture(0, 0, 144.0F, 0.0F, 16, 16, 256.0F, 256.0F);
        } else {
            DrawableHelper.drawTexture(0, 0, 160.0F, 0.0F, 16, 16, 256.0F, 256.0F);
        }
    }

    @Override
    public boolean isEnabled() {
        return this.field_10508;
    }
}

