package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_1060588;
import net.minecraft.unmapped.C_5708222;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public abstract class RealmsSliderButton extends C_5708222<C_1060588> {
    protected static final Identifier WIDGETS_LOCATION = new Identifier("textures/gui/widgets.png");
    private final int f_2119660;
    private final C_1060588 proxy;
    private final double minValue;
    private final double maxValue;

    public RealmsSliderButton(int i, int j, int k, int l, int m, double d, double e) {
        this.f_2119660 = i;
        this.minValue = d;
        this.maxValue = e;
        this.proxy = new C_1060588(this, j, k, l, 20, this.toPct(m));
        this.getProxy().setMessage(this.getMessage());
    }

    public String getMessage() {
        return "";
    }

    public double toPct(double d) {
        return MathHelper.clamp((this.clamp(d) - this.minValue) / (this.maxValue - this.minValue), 0.0, 1.0);
    }

    public double toValue(double d) {
        return this.clamp(MathHelper.m_4848186(MathHelper.clamp(d, 0.0, 1.0), this.minValue, this.maxValue));
    }

    public double clamp(double d) {
        return MathHelper.clamp(d, this.minValue, this.maxValue);
    }

    public int getYImage(boolean bl) {
        return 0;
    }

    public void onClick(double d, double e) {
    }

    public void onRelease(double d, double e) {
    }

    public C_1060588 getProxy() {
        return this.proxy;
    }

    public double getValue() {
        return this.proxy.m_0277907();
    }

    public void setValue(double d) {
        this.proxy.m_2407473(d);
    }

    public int m_1024731() {
        return this.f_2119660;
    }

    public void setMessage(String string) {
        this.proxy.setMessage(string);
    }

    public int getWidth() {
        return this.proxy.getWidth();
    }

    public int getHeight() {
        return this.proxy.m_5776072();
    }

    public int m_0773410() {
        return this.proxy.m_4901924();
    }

    public abstract void applyValue();

    public void updateMessage() {
        this.proxy.setMessage(this.getMessage());
    }
}

