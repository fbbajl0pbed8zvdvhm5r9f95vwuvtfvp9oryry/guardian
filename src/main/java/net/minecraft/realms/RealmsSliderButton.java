package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public abstract class RealmsSliderButton extends RealmsButton {
    public double value = 1.0;
    public boolean dragging;
    private final double min;
    private final double max;
    private int f_52753498;

    public RealmsSliderButton(int i, int j, int k, int l, int m, int n) {
        this(i, j, k, l, n, 0, 1.0, m);
    }

    public RealmsSliderButton(int i, int j, int k, int l, int m, int n, double d, double e) {
        super(i, j, k, l, 20, "");
        this.min = d;
        this.max = e;
        this.value = this.normalize(n);
        this.getProxy().message = this.getMessage();
    }

    public String getMessage() {
        return "";
    }

    public double normalize(double d) {
        return MathHelper.clamp((this.m_62135529(d) - this.min) / (this.max - this.min), 0.0, 1.0);
    }

    public double denormalize(double d) {
        return this.m_62135529(this.min + (this.max - this.min) * MathHelper.clamp(d, 0.0, 1.0));
    }

    public double m_62135529(double d) {
        d = this.m_76977555(d);
        return MathHelper.clamp(d, this.min, this.max);
    }

    protected double m_76977555(double d) {
        if (this.f_52753498 > 0) {
            d = this.f_52753498 * Math.round(d / this.f_52753498);
        }

        return d;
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
                this.value = MathHelper.clamp(this.value, 0.0, 1.0);
                double d = this.denormalize(this.value);
                this.onChanged(d);
                this.value = this.normalize(d);
                this.getProxy().message = this.getMessage();
            }

            Minecraft.getInstance().getTextureManager().bind(TEXTURE_LOCATION);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexture(this.getProxy().x + (int)(this.value * (this.getProxy().getWidth() - 8)), this.getProxy().y, 0, 66, 4, 20);
            this.drawTexture(this.getProxy().x + (int)(this.value * (this.getProxy().getWidth() - 8)) + 4, this.getProxy().y, 196, 66, 4, 20);
        }
    }

    @Override
    public void mouseClicked(double d, double e) {
        this.value = (d - (this.getProxy().x + 4)) / (this.getProxy().getWidth() - 8);
        this.value = MathHelper.clamp(this.value, 0.0, 1.0);
        this.onChanged(this.denormalize(this.value));
        this.getProxy().message = this.getMessage();
        this.dragging = true;
    }

    public void onChanged(double d) {
    }

    @Override
    public void mouseReleased(double d, double e) {
        this.dragging = false;
    }
}

