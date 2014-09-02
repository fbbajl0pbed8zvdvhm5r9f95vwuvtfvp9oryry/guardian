package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2299;
import net.minecraft.client.MinecraftClient;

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
    public void render(MinecraftClient var1, int var2, int var3) {
        if (this.visible) {
            var1.getTextureManager().bindTexture(ButtonWidget.WIDGETS_LOCATION);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            boolean var4 = var2 >= this.x && var3 >= this.y && var2 < this.x + this.width && var3 < this.y + this.height;
            class_2299 var5;
            if (this.locked) {
                if (!this.active) {
                    var5 = class_2299.LOCKED_DISABLED;
                } else if (var4) {
                    var5 = class_2299.LOCKED_HOVER;
                } else {
                    var5 = class_2299.LOCKED;
                }
            } else if (!this.active) {
                var5 = class_2299.UNLOCKED_DISABLED;
            } else if (var4) {
                var5 = class_2299.UNLOCKED_HOVER;
            } else {
                var5 = class_2299.UNLOCKED;
            }

            this.drawTexture(this.x, this.y, var5.method_9471(), var5.method_9472(), this.width, this.height);
        }
    }
}

