package net.minecraft.client.gui.screen.inventory;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;

@Environment(EnvType.CLIENT)
class BookEditScreen__BookButton extends ButtonWidget {
    private final boolean clickable;

    public BookEditScreen__BookButton(int var1, int var2, int var3, boolean var4) {
        super(var1, var2, var3, 23, 13, "");
        this.clickable = var4;
    }

    @Override
    public void render(Minecraft var1, int var2, int var3) {
        if (this.visible) {
            boolean var4 = var2 >= this.x && var3 >= this.y && var2 < this.x + this.width && var3 < this.y + this.height;
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            var1.getTextureManager().bind(BookEditScreen.m_79662972());
            byte var5 = 0;
            short var6 = 192;
            if (var4) {
                var5 += 23;
            }

            if (!this.clickable) {
                var6 += 13;
            }

            this.drawTexture(this.x, this.y, var5, var6, 23, 13);
        }
    }
}

