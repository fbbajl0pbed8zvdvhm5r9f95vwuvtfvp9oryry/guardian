package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.system.GlStateManager;

@Environment(EnvType.CLIENT)
public abstract class LanguageButton extends ButtonWidget {
    public LanguageButton(int i, int j, int k) {
        super(i, j, k, 20, 20, "");
    }

    @Override
    public void render(int i, int j, float f) {
        if (this.visible) {
            Minecraft.getInstance().getTextureManager().bind(ButtonWidget.WIDGETS_LOCATION);
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            boolean bl = i >= this.x && j >= this.y && i < this.x + this.width && j < this.y + this.height;
            int k = 106;
            if (bl) {
                k += this.height;
            }

            this.drawTexture(this.x, this.y, 0, k, this.width, this.height);
        }
    }
}

