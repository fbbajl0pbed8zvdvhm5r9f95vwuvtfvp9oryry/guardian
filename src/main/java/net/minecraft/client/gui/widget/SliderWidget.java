package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2296;
import net.minecraft.class_2302;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class SliderWidget extends ButtonWidget {
    private float progress = 1.0F;
    public boolean focused;
    private String label;
    private final float min;
    private final float max;
    private final class_2302 field_10363;
    private class_2296 field_10364;

    public SliderWidget(class_2302 var1, int var2, int var3, int var4, String var5, float var6, float var7, float var8, class_2296 var9) {
        super(var2, var3, var4, 150, 20, "");
        this.label = var5;
        this.min = var6;
        this.max = var7;
        this.progress = (var8 - var6) / (var7 - var6);
        this.field_10364 = var9;
        this.field_10363 = var1;
        this.message = this.getMessage();
    }

    public float getSliderValue() {
        return this.min + (this.max - this.min) * this.progress;
    }

    public void setSliderValue(float var1, boolean var2) {
        this.progress = (var1 - this.min) / (this.max - this.min);
        this.message = this.getMessage();
        if (var2) {
            this.field_10363.method_9494(this.id, this.getSliderValue());
        }
    }

    /**
     * Returns a progress value between 0 and 1
     */
    public float getProgress() {
        return this.progress;
    }

    private String getMessage() {
        return this.field_10364 == null
            ? I18n.translate(this.label) + ": " + this.getSliderValue()
            : this.field_10364.method_9464(this.id, I18n.translate(this.label), this.getSliderValue());
    }

    @Override
    protected int getYImage(boolean var1) {
        return 0;
    }

    @Override
    protected void mouseDragged(MinecraftClient var1, int var2, int var3) {
        if (this.visible) {
            if (this.focused) {
                this.progress = (float)(var2 - (this.x + 4)) / (this.width - 8);
                if (this.progress < 0.0F) {
                    this.progress = 0.0F;
                }

                if (this.progress > 1.0F) {
                    this.progress = 1.0F;
                }

                this.message = this.getMessage();
                this.field_10363.method_9494(this.id, this.getSliderValue());
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexture(this.x + (int)(this.progress * (this.width - 8)), this.y, 0, 66, 4, 20);
            this.drawTexture(this.x + (int)(this.progress * (this.width - 8)) + 4, this.y, 196, 66, 4, 20);
        }
    }

    public void setSliderProgress(float var1) {
        this.progress = var1;
        this.message = this.getMessage();
        this.field_10363.method_9494(this.id, this.getSliderValue());
    }

    @Override
    public boolean isMouseOver(MinecraftClient var1, int var2, int var3) {
        if (super.isMouseOver(var1, var2, var3)) {
            this.progress = (float)(var2 - (this.x + 4)) / (this.width - 8);
            if (this.progress < 0.0F) {
                this.progress = 0.0F;
            }

            if (this.progress > 1.0F) {
                this.progress = 1.0F;
            }

            this.message = this.getMessage();
            this.field_10363.method_9494(this.id, this.getSliderValue());
            this.focused = true;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void mouseReleased(int var1, int var2) {
        this.focused = false;
    }
}

