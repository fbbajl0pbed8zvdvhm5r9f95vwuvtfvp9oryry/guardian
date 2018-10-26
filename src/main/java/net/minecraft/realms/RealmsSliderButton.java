package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public abstract class RealmsSliderButton extends RealmsButton {
    public double f_29778622 = 1.0;
    public boolean f_46502210;
    private final double f_57093906;
    private final double f_13714593;
    private int f_40026312;

    public RealmsSliderButton(int i, int j, int k, int l, int m, int n) {
        this(i, j, k, l, n, 0, 1.0, m);
    }

    public RealmsSliderButton(int i, int j, int k, int l, int m, int n, double d, double e) {
        super(i, j, k, l, 20, "");
        this.f_57093906 = d;
        this.f_13714593 = e;
        this.f_29778622 = this.m_26170371(n);
        this.getProxy().message = this.m_80001556();
    }

    public String m_80001556() {
        return "";
    }

    public double m_26170371(double d) {
        return MathHelper.clamp((this.m_68659310(d) - this.f_57093906) / (this.f_13714593 - this.f_57093906), 0.0, 1.0);
    }

    public double m_09888365(double d) {
        return this.m_68659310(this.f_57093906 + (this.f_13714593 - this.f_57093906) * MathHelper.clamp(d, 0.0, 1.0));
    }

    public double m_68659310(double d) {
        d = this.m_57312330(d);
        return MathHelper.clamp(d, this.f_57093906, this.f_13714593);
    }

    protected double m_57312330(double d) {
        if (this.f_40026312 > 0) {
            d = this.f_40026312 * Math.round(d / this.f_40026312);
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
            if (this.f_46502210) {
                this.f_29778622 = (float)(i - (this.getProxy().x + 4)) / (this.getProxy().getWidth() - 8);
                this.f_29778622 = MathHelper.clamp(this.f_29778622, 0.0, 1.0);
                double d = this.m_09888365(this.f_29778622);
                this.m_24205579(d);
                this.f_29778622 = this.m_26170371(d);
                this.getProxy().message = this.m_80001556();
            }

            Minecraft.getInstance().getTextureManager().bind(TEXTURE_LOCATION);
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            this.m_68370729(this.getProxy().x + (int)(this.f_29778622 * (this.getProxy().getWidth() - 8)), this.getProxy().y, 0, 66, 4, 20);
            this.m_68370729(this.getProxy().x + (int)(this.f_29778622 * (this.getProxy().getWidth() - 8)) + 4, this.getProxy().y, 196, 66, 4, 20);
        }
    }

    @Override
    public void mouseClicked(double d, double e) {
        this.f_29778622 = (d - (this.getProxy().x + 4)) / (this.getProxy().getWidth() - 8);
        this.f_29778622 = MathHelper.clamp(this.f_29778622, 0.0, 1.0);
        this.m_24205579(this.m_09888365(this.f_29778622));
        this.getProxy().message = this.m_80001556();
        this.f_46502210 = true;
    }

    public void m_24205579(double d) {
    }

    @Override
    public void mouseReleased(double d, double e) {
        this.f_46502210 = false;
    }
}

