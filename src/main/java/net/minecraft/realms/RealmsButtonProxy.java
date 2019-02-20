package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
public class RealmsButtonProxy extends ButtonWidget {
    private final RealmsButton delegate;

    public RealmsButtonProxy(RealmsButton realmsButton, int i, int j, String string) {
        super(i, j, string);
        this.delegate = realmsButton;
    }

    public RealmsButtonProxy(RealmsButton realmsButton, int i, int j, String string, int k, int l) {
        super(i, j, k, l, string);
        this.delegate = realmsButton;
    }

    public boolean m_8905958() {
        return this.active;
    }

    public void m_1812825(boolean bl) {
        this.active = bl;
    }

    @Override
    public void setMessage(String string) {
        super.setMessage(string);
    }

    @Override
    public int getWidth() {
        return super.getWidth();
    }

    public int m_0346081() {
        return this.y;
    }

    @Override
    public void click(double d, double e) {
        this.delegate.onClick(d, e);
    }

    @Override
    public void release(double d, double e) {
        this.delegate.onRelease(d, e);
    }

    @Override
    public void renderBackground(Minecraft minecraft, int i, int j) {
        this.delegate.renderBg(i, j);
    }

    public RealmsButton get() {
        return this.delegate;
    }

    @Override
    public int getYImage(boolean bl) {
        return this.delegate.getYImage(bl);
    }

    public int getSuperYImage(boolean bl) {
        return super.getYImage(bl);
    }

    public int m_6917855() {
        return this.height;
    }
}

