package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
abstract class C_62213745 extends ButtonWidget {
    private final boolean f_53639415;

    public C_62213745(int i, int j, int k, boolean bl) {
        super(i, j, k, 23, 13, "");
        this.f_53639415 = bl;
    }

    @Override
    public void renderButton(int i, int j, float f) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        Minecraft.getInstance().getTextureManager().bind(C_41700772.f_23010677);
        int k = 0;
        int l = 192;
        if (this.isHovered()) {
            k += 23;
        }

        if (!this.f_53639415) {
            l += 13;
        }

        this.drawTexture(this.x, this.y, k, l, 23, 13);
    }
}

