package net.minecraft.client.gui.spectator;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
class SpectatorMenu__PaginationMenuItem implements SpectatorMenuItem {
    private final int slot;
    private final boolean enabled;

    public SpectatorMenu__PaginationMenuItem(int var1, boolean var2) {
        this.slot = var1;
        this.enabled = var2;
    }

    @Override
    public void select(SpectatorMenu var1) {
        SpectatorMenu.m_14155416(var1, this.slot);
    }

    @Override
    public Text getDisplayName() {
        return this.slot < 0 ? new LiteralText("Previous Page") : new LiteralText("Next Page");
    }

    @Override
    public void render(float var1, int var2) {
        Minecraft.getInstance().getTextureManager().bind(SpectatorGui.SPECTATOR_WIDGETS_LOCATION);
        if (this.slot < 0) {
            GuiElement.drawTexture(0, 0, 144.0F, 0.0F, 16, 16, 256.0F, 256.0F);
        } else {
            GuiElement.drawTexture(0, 0, 160.0F, 0.0F, 16, 16, 256.0F, 256.0F);
        }
    }

    @Override
    public boolean isEnabled() {
        return this.enabled;
    }
}

