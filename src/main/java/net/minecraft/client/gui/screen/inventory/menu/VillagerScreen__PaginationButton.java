package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class VillagerScreen__PaginationButton extends ButtonWidget {
    private final boolean hasHeight;

    public VillagerScreen__PaginationButton(int var1, int var2, int var3, boolean var4) {
        super(var1, var2, var3, 12, 19, "");
        this.hasHeight = var4;
    }

    @Override
    public void render(Minecraft var1, int var2, int var3) {
        if (this.visible) {
            GL11.glBindTexture(3553, var1.textureManager.load("/gui/trading.png"));
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            boolean var4 = var2 >= this.x && var3 >= this.y && var2 < this.x + this.width && var3 < this.y + this.height;
            int var5 = 0;
            int var6 = 176;
            if (!this.active) {
                var6 += this.width * 2;
            } else if (var4) {
                var6 += this.width;
            }

            if (!this.hasHeight) {
                var5 += this.height;
            }

            this.drawTexture(this.x, this.y, var6, var5, this.width, this.height);
        }
    }
}

