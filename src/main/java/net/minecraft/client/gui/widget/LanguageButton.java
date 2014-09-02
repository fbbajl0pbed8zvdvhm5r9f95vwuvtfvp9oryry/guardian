package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public class LanguageButton extends ButtonWidget {
    public LanguageButton(int var1, int var2, int var3) {
        super(var1, var2, var3, 20, 20, "");
    }

    @Override
    public void render(MinecraftClient var1, int var2, int var3) {
        if (this.visible) {
            var1.getTextureManager().bindTexture(ButtonWidget.WIDGETS_LOCATION);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            boolean var4 = var2 >= this.x && var3 >= this.y && var2 < this.x + this.width && var3 < this.y + this.height;
            int var5 = 106;
            if (var4) {
                var5 += this.height;
            }

            this.drawTexture(this.x, this.y, 0, var5, this.width, this.height);
        }
    }
}

