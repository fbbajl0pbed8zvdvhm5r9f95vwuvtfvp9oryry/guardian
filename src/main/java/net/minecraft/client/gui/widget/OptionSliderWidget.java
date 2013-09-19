package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions__Option;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class OptionSliderWidget extends ButtonWidget {
    private float value = 1.0F;
    public boolean dragging;
    private GameOptions__Option option;
    private final float min;
    private final float max;

    public OptionSliderWidget(int var1, int var2, int var3, GameOptions__Option var4) {
        this(var1, var2, var3, var4, 0.0F, 1.0F);
    }

    public OptionSliderWidget(int var1, int var2, int var3, GameOptions__Option var4, float var5, float var6) {
        super(var1, var2, var3, 150, 20, "");
        this.option = var4;
        this.min = var5;
        this.max = var6;
        Minecraft var7 = Minecraft.getInstance();
        this.value = var4.normalize(var7.options.getFloat(var4));
        this.message = var7.options.getAsString(var4);
    }

    @Override
    protected int getYImage(boolean var1) {
        return 0;
    }

    @Override
    protected void renderBackground(Minecraft var1, int var2, int var3) {
        if (this.visible) {
            if (this.dragging) {
                this.value = (float)(var2 - (this.x + 4)) / (this.width - 8);
                if (this.value < 0.0F) {
                    this.value = 0.0F;
                }

                if (this.value > 1.0F) {
                    this.value = 1.0F;
                }

                float var4 = this.option.denormalize(this.value);
                var1.options.set(this.option, var4);
                this.value = this.option.normalize(var4);
                this.message = var1.options.getAsString(this.option);
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexture(this.x + (int)(this.value * (this.width - 8)), this.y, 0, 66, 4, 20);
            this.drawTexture(this.x + (int)(this.value * (this.width - 8)) + 4, this.y, 196, 66, 4, 20);
        }
    }

    @Override
    public boolean mouseClicked(Minecraft var1, int var2, int var3) {
        if (super.mouseClicked(var1, var2, var3)) {
            this.value = (float)(var2 - (this.x + 4)) / (this.width - 8);
            if (this.value < 0.0F) {
                this.value = 0.0F;
            }

            if (this.value > 1.0F) {
                this.value = 1.0F;
            }

            var1.options.set(this.option, this.option.denormalize(this.value));
            this.message = var1.options.getAsString(this.option);
            this.dragging = true;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void mouseReleased(int var1, int var2) {
        this.dragging = false;
    }
}

