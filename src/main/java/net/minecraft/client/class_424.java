package net.minecraft.client;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ingame.VillagerTradingScreen;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
class class_424 extends ButtonWidget {
    private final boolean field_1409;

    public class_424(int var1, int var2, int var3, boolean var4) {
        super(var1, var2, var3, 12, 19, "");
        this.field_1409 = var4;
    }

    @Override
    public void render(MinecraftClient var1, int var2, int var3) {
        if (this.visible) {
            var1.getTextureManager().bindTexture(VillagerTradingScreen.method_5596());
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            boolean var4 = var2 >= this.x && var3 >= this.y && var2 < this.x + this.width && var3 < this.y + this.height;
            int var5 = 0;
            int var6 = 176;
            if (!this.active) {
                var6 += this.width * 2;
            } else if (var4) {
                var6 += this.width;
            }

            if (!this.field_1409) {
                var5 += this.height;
            }

            this.drawTexture(this.x, this.y, var6, var5, this.width, this.height);
        }
    }
}

