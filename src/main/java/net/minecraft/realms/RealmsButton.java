package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public abstract class RealmsButton {
    protected static final Identifier TEXTURE_LOCATION = new Identifier("textures/gui/widgets.png");
    private final int f_15338406;
    private final RealmsButtonProxy proxy;

    public RealmsButton(int i, int j, int k, String string) {
        this.f_15338406 = i;
        this.proxy = new RealmsButtonProxy(this, j, k, string) {
            @Override
            public void click(double d, double e) {
                RealmsButton.this.mouseClicked(d, e);
            }
        };
    }

    public RealmsButton(int i, int j, int k, int l, int m, String string) {
        this.f_15338406 = i;
        this.proxy = new RealmsButtonProxy(this, j, k, string, l, m) {
            @Override
            public void click(double d, double e) {
                RealmsButton.this.mouseClicked(d, e);
            }
        };
    }

    public ButtonWidget getProxy() {
        return this.proxy;
    }

    public int m_62117189() {
        return this.f_15338406;
    }

    public boolean m_12793436() {
        return this.proxy.m_35809149();
    }

    public void m_08871808(boolean bl) {
        this.proxy.m_74182679(bl);
    }

    public void m_81866445(String string) {
        this.proxy.setMessage(string);
    }

    public int m_56000747() {
        return this.proxy.getWidth();
    }

    public int m_66208207() {
        return this.proxy.m_32786324();
    }

    public int m_34325953() {
        return this.proxy.m_71845070();
    }

    public void render(int i, int j, float f) {
        this.proxy.render(i, j, f);
    }

    public void m_68370729(int i, int j, int k, int l, int m, int n) {
        this.proxy.drawTexture(i, j, k, l, m, n);
    }

    public void renderBackground(int i, int j) {
    }

    public int getSuperYImage(boolean bl) {
        return this.proxy.getSuperYImage(bl);
    }

    public abstract void mouseClicked(double d, double e);

    public void mouseReleased(double d, double e) {
    }
}

