package net.minecraft.client;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
class class_411 extends ButtonWidget {
    private final boolean field_1370;

    public class_411(int var1, int var2, int var3, boolean var4) {
        super(var1, var2, var3, 23, 13, "");
        this.field_1370 = var4;
    }

    @Override
    public void render(MinecraftClient var1, int var2, int var3) {
        if (this.visible) {
            boolean var4 = var2 >= this.x && var3 >= this.y && var2 < this.x + this.width && var3 < this.y + this.height;
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            var1.getTextureManager().bindTexture(BookEditScreen.method_5594());
            byte var5 = 0;
            short var6 = 192;
            if (var4) {
                var5 += 23;
            }

            if (!this.field_1370) {
                var6 += 13;
            }

            this.drawTexture(this.x, this.y, var5, var6, 23, 13);
        }
    }
}

