package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_13865880;

@Environment(EnvType.CLIENT)
public abstract class RealmsButton extends C_13865880<RealmsButtonProxy> {
    protected static final Identifier TEXTURE_LOCATION = new Identifier("textures/gui/widgets.png");
    private final int f_15338406;
    private final RealmsButtonProxy proxy;

    public RealmsButton(int i, int j, int k, String string) {
        this.f_15338406 = i;
        this.proxy = new RealmsButtonProxy(this, j, k, string);
    }

    public RealmsButton(int i, int j, int k, int l, int m, String string) {
        this.f_15338406 = i;
        this.proxy = new RealmsButtonProxy(this, j, k, string, l, m);
    }

    public RealmsButtonProxy getProxy() {
        return this.proxy;
    }

    public int m_62117189() {
        return this.f_15338406;
    }

    public void m_81866445(String string) {
        this.proxy.setMessage(string);
    }

    public int m_56000747() {
        return this.proxy.getWidth();
    }

    public int m_34325953() {
        return this.proxy.m_71845070();
    }

    public int m_66208207() {
        return this.proxy.m_32786324();
    }

    public void renderBackground(int i, int j) {
    }

    public int getSuperYImage(boolean bl) {
        return this.proxy.getSuperYImage(bl);
    }

    public abstract void mouseClicked();

    public void mouseReleased(double d, double e) {
    }
}

