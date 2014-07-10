package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class RealmsSliderButton extends RealmsButton {
    public float value = 1.0F;
    public boolean dragging;
    private final float min;
    private final float max;
    private int f_52753498;

    public RealmsSliderButton(int var1, int var2, int var3, int var4, int var5, int var6) {
        this(var1, var2, var3, var4, var6, 0, 1.0F, var5);
    }

    public RealmsSliderButton(int var1, int var2, int var3, int var4, int var5, int var6, float var7, float var8) {
        super(var1, var2, var3, var4, 20, "");
        this.min = var7;
        this.max = var8;
        this.value = this.normalize(var6);
        this.getProxy().message = this.getMessage();
    }

    public String getMessage() {
        return "";
    }

    public float normalize(float var1) {
        return MathHelper.clamp((this.m_62135529(var1) - this.min) / (this.max - this.min), 0.0F, 1.0F);
    }

    public float denormalize(float var1) {
        return this.m_62135529(this.min + (this.max - this.min) * MathHelper.clamp(var1, 0.0F, 1.0F));
    }

    public float m_62135529(float var1) {
        var1 = this.m_76977555(var1);
        return MathHelper.clamp(var1, this.min, this.max);
    }

    protected float m_76977555(float var1) {
        if (this.f_52753498 > 0) {
            var1 = this.f_52753498 * Math.round(var1 / this.f_52753498);
        }

        return var1;
    }

    @Override
    public int getSuperYImage(boolean var1) {
        return 0;
    }

    @Override
    public void renderBackground(int var1, int var2) {
        if (this.getProxy().visible) {
            if (this.dragging) {
                this.value = (float)(var1 - (this.getProxy().x + 4)) / (this.getProxy().getWidth() - 8);
                if (this.value < 0.0F) {
                    this.value = 0.0F;
                }

                if (this.value > 1.0F) {
                    this.value = 1.0F;
                }

                float var3 = this.denormalize(this.value);
                this.onChanged(var3);
                this.value = this.normalize(var3);
                this.getProxy().message = this.getMessage();
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexture(this.getProxy().x + (int)(this.value * (this.getProxy().getWidth() - 8)), this.getProxy().y, 0, 66, 4, 20);
            this.drawTexture(this.getProxy().x + (int)(this.value * (this.getProxy().getWidth() - 8)) + 4, this.getProxy().y, 196, 66, 4, 20);
        }
    }

    @Override
    public void mouseClicked(int var1, int var2) {
        this.value = (float)(var1 - (this.getProxy().x + 4)) / (this.getProxy().getWidth() - 8);
        if (this.value < 0.0F) {
            this.value = 0.0F;
        }

        if (this.value > 1.0F) {
            this.value = 1.0F;
        }

        this.onChanged(this.denormalize(this.value));
        this.getProxy().message = this.getMessage();
        this.dragging = true;
    }

    public void onChanged(float var1) {
    }

    @Override
    public void mouseReleased(int var1, int var2) {
        this.dragging = false;
    }
}

