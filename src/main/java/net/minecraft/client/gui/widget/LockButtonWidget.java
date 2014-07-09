package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;

@Environment(EnvType.CLIENT)
public class LockButtonWidget extends ButtonWidget {
    private boolean locked = false;

    public LockButtonWidget(int var1, int var2, int var3) {
        super(var1, var2, var3, 20, 20, "");
    }

    public boolean isLocked() {
        return this.locked;
    }

    public void setLocked(boolean var1) {
        this.locked = var1;
    }

    @Override
    public void render(Minecraft var1, int var2, int var3) {
        if (this.visible) {
            var1.getTextureManager().bind(ButtonWidget.WIDGETS_LOCATION);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            boolean var4 = var2 >= this.x && var3 >= this.y && var2 < this.x + this.width && var3 < this.y + this.height;
            LockButtonWidget__Icon var5;
            if (this.locked) {
                if (!this.active) {
                    var5 = LockButtonWidget__Icon.LOCKED_DISABLED;
                } else if (var4) {
                    var5 = LockButtonWidget__Icon.LOCKED_HOVER;
                } else {
                    var5 = LockButtonWidget__Icon.LOCKED;
                }
            } else if (!this.active) {
                var5 = LockButtonWidget__Icon.UNLOCKED_DISABLED;
            } else if (var4) {
                var5 = LockButtonWidget__Icon.UNLOCKED_HOVER;
            } else {
                var5 = LockButtonWidget__Icon.UNLOCKED;
            }

            this.drawTexture(this.x, this.y, var5.getU(), var5.getV(), this.width, this.height);
        }
    }
}

