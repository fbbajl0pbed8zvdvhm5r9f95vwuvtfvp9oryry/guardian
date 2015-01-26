package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class RealmsSliderButton extends RealmsButton {
    public float value = 1.0F;
    public boolean dragging;
    private final float min;
    private final float max;
    private int f_52753498;

    public RealmsSliderButton(int i, int j, int k, int l, int m, int n) {
        this(i, j, k, l, n, 0, 1.0F, m);
    }

    public RealmsSliderButton(int i, int j, int k, int l, int m, int n, float f, float g) {
        super(i, j, k, l, 20, "");
        this.min = f;
        this.max = g;
        this.value = this.normalize(n);
        this.getProxy().message = this.getMessage();
    }

    public String getMessage() {
        return "";
    }

    public float normalize(float f) {
        return MathHelper.clamp((this.m_62135529(f) - this.min) / (this.max - this.min), 0.0F, 1.0F);
    }

    public float denormalize(float f) {
        return this.m_62135529(this.min + (this.max - this.min) * MathHelper.clamp(f, 0.0F, 1.0F));
    }

    public float m_62135529(float f) {
        f = this.m_76977555(f);
        return MathHelper.clamp(f, this.min, this.max);
    }

    protected float m_76977555(float f) {
        if (this.f_52753498 > 0) {
            f = this.f_52753498 * Math.round(f / this.f_52753498);
        }

        return f;
    }

    @Override
    public int getSuperYImage(boolean bl) {
        return 0;
    }

    @Override
    public void renderBackground(int i, int j) {
        if (this.getProxy().visible) {
            if (this.dragging) {
                this.value = (float)(i - (this.getProxy().x + 4)) / (this.getProxy().getWidth() - 8);
                this.value = MathHelper.clamp(this.value, 0.0F, 1.0F);
                float f = this.denormalize(this.value);
                this.onChanged(f);
                this.value = this.normalize(f);
                this.getProxy().message = this.getMessage();
            }

            Minecraft.getInstance().getTextureManager().bind(TEXTURE_LOCATION);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexture(this.getProxy().x + (int)(this.value * (this.getProxy().getWidth() - 8)), this.getProxy().y, 0, 66, 4, 20);
            this.drawTexture(this.getProxy().x + (int)(this.value * (this.getProxy().getWidth() - 8)) + 4, this.getProxy().y, 196, 66, 4, 20);
        }
    }

    @Override
    public void mouseClicked(int i, int j) {
        this.value = (float)(i - (this.getProxy().x + 4)) / (this.getProxy().getWidth() - 8);
        this.value = MathHelper.clamp(this.value, 0.0F, 1.0F);
        this.onChanged(this.denormalize(this.value));
        this.getProxy().message = this.getMessage();
        this.dragging = true;
    }

    public void onChanged(float f) {
    }

    @Override
    public void mouseReleased(int i, int j) {
        this.dragging = false;
    }
}

