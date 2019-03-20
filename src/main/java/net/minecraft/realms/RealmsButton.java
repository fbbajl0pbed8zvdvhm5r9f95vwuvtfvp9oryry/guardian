package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public abstract class RealmsButton extends AbstractRealmsButton<RealmsButtonProxy> {
    protected static final Identifier WIDGETS_LOCATION = new Identifier("textures/gui/widgets.png");
    private final int f_6143627;
    private final RealmsButtonProxy proxy;

    public RealmsButton(int i, int j, int k, String string) {
        this.f_6143627 = i;
        this.proxy = new RealmsButtonProxy(this, j, k, string);
    }

    public RealmsButton(int i, int j, int k, int l, int m, String string) {
        this.f_6143627 = i;
        this.proxy = new RealmsButtonProxy(this, j, k, string, l, m);
    }

    public RealmsButtonProxy getProxy() {
        return this.proxy;
    }

    public int m_0992267() {
        return this.f_6143627;
    }

    public void setMessage(String string) {
        this.proxy.setMessage(string);
    }

    public int getWidth() {
        return this.proxy.getWidth();
    }

    public int getHeight() {
        return this.proxy.getHeight();
    }

    public int m_7400977() {
        return this.proxy.m_6917855();
    }

    public void renderBg(int i, int j) {
    }

    public int getYImage(boolean bl) {
        return this.proxy.getSuperYImage(bl);
    }

    public abstract void onPress();

    public void onRelease(double d, double e) {
    }
}

