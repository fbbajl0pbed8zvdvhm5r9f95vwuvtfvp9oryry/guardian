package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public abstract class RealmsButton {
    protected static final Identifier WIDGETS_LOCATION = new Identifier("textures/gui/widgets.png");
    private final int f_6143627;
    private final RealmsButtonProxy proxy;

    public RealmsButton(int i, int j, int k, String string) {
        this.f_6143627 = i;
        this.proxy = new RealmsButtonProxy(this, j, k, string) {
            @Override
            public void click(double d, double e) {
                RealmsButton.this.onClick(d, e);
            }
        };
    }

    public RealmsButton(int i, int j, int k, int l, int m, String string) {
        this.f_6143627 = i;
        this.proxy = new RealmsButtonProxy(this, j, k, string, l, m) {
            @Override
            public void click(double d, double e) {
                RealmsButton.this.onClick(d, e);
            }
        };
    }

    public ButtonWidget getProxy() {
        return this.proxy;
    }

    public int m_0992267() {
        return this.f_6143627;
    }

    public boolean active() {
        return this.proxy.m_8905958();
    }

    public void active(boolean bl) {
        this.proxy.m_1812825(bl);
    }

    public void setMessage(String string) {
        this.proxy.setMessage(string);
    }

    public int getWidth() {
        return this.proxy.getWidth();
    }

    public int getHeight() {
        return this.proxy.m_6917855();
    }

    public int m_2722692() {
        return this.proxy.m_0346081();
    }

    public void render(int i, int j, float f) {
        this.proxy.render(i, j, f);
    }

    public void blit(int i, int j, int k, int l, int m, int n) {
        this.proxy.drawTexture(i, j, k, l, m, n);
    }

    public void renderBg(int i, int j) {
    }

    public int getYImage(boolean bl) {
        return this.proxy.getSuperYImage(bl);
    }

    public abstract void onClick(double d, double e);

    public void onRelease(double d, double e) {
    }
}

