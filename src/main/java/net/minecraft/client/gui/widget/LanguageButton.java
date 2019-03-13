package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_01559903;

@Environment(EnvType.CLIENT)
public abstract class LanguageButton extends C_01559903 {
    public LanguageButton(int i, int j) {
        super(i, j, 20, 20, "");
    }

    @Override
    public void renderButton(int i, int j, float f) {
        Minecraft.getInstance().getTextureManager().bind(C_01559903.WIDGETS_LOCATION);
        GlStateManager.color(1.0F, 1.0F, 1.0F, this.alpha);
        int k = 106;
        if (this.isHovered()) {
            k += this.height;
        }

        this.drawTexture(this.x, this.y, 0, k, this.width, this.height);
    }
}

