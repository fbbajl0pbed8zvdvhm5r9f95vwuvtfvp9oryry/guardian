package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.GameOption;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class class_394 extends ButtonWidget {
    public float field_1281 = 1.0F;
    public boolean field_1282;
    private GameOption field_1283;

    public class_394(int var1, int var2, int var3, GameOption var4, String var5, float var6) {
        super(var1, var2, var3, 150, 20, var5);
        this.field_1283 = var4;
        this.field_1281 = var6;
    }

    @Override
    protected int getYImage(boolean var1) {
        return 0;
    }

    @Override
    protected void mouseDragged(MinecraftClient var1, int var2, int var3) {
        if (this.visible) {
            if (this.field_1282) {
                this.field_1281 = (float)(var2 - (this.x + 4)) / (this.width - 8);
                if (this.field_1281 < 0.0F) {
                    this.field_1281 = 0.0F;
                }

                if (this.field_1281 > 1.0F) {
                    this.field_1281 = 1.0F;
                }

                var1.options.setOption(this.field_1283, this.field_1281);
                this.message = var1.options.getStringOption(this.field_1283);
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexture(this.x + (int)(this.field_1281 * (this.width - 8)), this.y, 0, 66, 4, 20);
            this.drawTexture(this.x + (int)(this.field_1281 * (this.width - 8)) + 4, this.y, 196, 66, 4, 20);
        }
    }

    @Override
    public boolean isMouseOver(MinecraftClient var1, int var2, int var3) {
        if (super.isMouseOver(var1, var2, var3)) {
            this.field_1281 = (float)(var2 - (this.x + 4)) / (this.width - 8);
            if (this.field_1281 < 0.0F) {
                this.field_1281 = 0.0F;
            }

            if (this.field_1281 > 1.0F) {
                this.field_1281 = 1.0F;
            }

            var1.options.setOption(this.field_1283, this.field_1281);
            this.message = var1.options.getStringOption(this.field_1283);
            this.field_1282 = true;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void mouseReleased(int var1, int var2) {
        this.field_1282 = false;
    }
}

