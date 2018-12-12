package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
abstract class C_7331599 extends ButtonWidget {
    private final boolean f_7333806;

    public C_7331599(int i, int j, int k, boolean bl) {
        super(i, j, k, 23, 13, "");
        this.f_7333806 = bl;
    }

    @Override
    public void render(int i, int j, float f) {
        if (this.visible) {
            boolean bl = i >= this.x && j >= this.y && i < this.x + this.width && j < this.y + this.height;
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            Minecraft.getInstance().getTextureManager().bind(C_0729582.f_5276970);
            int k = 0;
            int l = 192;
            if (bl) {
                k += 23;
            }

            if (!this.f_7333806) {
                l += 13;
            }

            this.drawTexture(this.x, this.y, k, l, 23, 13);
        }
    }
}

