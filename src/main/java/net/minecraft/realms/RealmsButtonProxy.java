package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
public class RealmsButtonProxy extends ButtonWidget {
    private final RealmsButton delegate;

    public RealmsButtonProxy(RealmsButton realmsButton, int i, int j, int k, String string) {
        super(i, j, k, string);
        this.delegate = realmsButton;
    }

    public RealmsButtonProxy(RealmsButton realmsButton, int i, int j, int k, String string, int l, int m) {
        super(i, j, k, l, m, string);
        this.delegate = realmsButton;
    }

    public int m_49682450() {
        return this.id;
    }

    public boolean m_35809149() {
        return this.active;
    }

    public void m_74182679(boolean bl) {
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

    public int m_71845070() {
        return this.y;
    }

    @Override
    public void click(double d, double e) {
        this.delegate.mouseClicked(d, e);
    }

    @Override
    public void release(double d, double e) {
        this.delegate.mouseReleased(d, e);
    }

    @Override
    public void renderBackground(Minecraft minecraft, int i, int j) {
        this.delegate.renderBackground(i, j);
    }

    public RealmsButton get() {
        return this.delegate;
    }

    @Override
    public int getYImage(boolean bl) {
        return this.delegate.getSuperYImage(bl);
    }

    public int getSuperYImage(boolean bl) {
        return super.getYImage(bl);
    }

    public int m_32786324() {
        return this.height;
    }
}

