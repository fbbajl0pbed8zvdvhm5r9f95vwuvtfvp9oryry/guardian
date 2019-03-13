package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_01559903;
import net.minecraft.unmapped.C_40362503;

@Environment(EnvType.CLIENT)
public class RealmsButtonProxy extends C_01559903 implements C_40362503<RealmsButton> {
    private final RealmsButton delegate;

    public RealmsButtonProxy(RealmsButton realmsButton, int i, int j, String string) {
        super(i, j, string);
        this.delegate = realmsButton;
    }

    public RealmsButtonProxy(RealmsButton realmsButton, int i, int j, String string, int k, int l) {
        super(i, j, k, l, string);
        this.delegate = realmsButton;
    }

    @Override
    public boolean m_35809149() {
        return this.active;
    }

    @Override
    public void m_74182679(boolean bl) {
        this.active = bl;
    }

    @Override
    public boolean m_27545598() {
        return this.visible;
    }

    @Override
    public void m_03063377(boolean bl) {
        this.visible = bl;
    }

    @Override
    public void setMessage(String string) {
        super.setMessage(string);
    }

    @Override
    public int getWidth() {
        return super.getWidth();
    }

    public int m_32786324() {
        return this.y;
    }

    @Override
    public void m_83430595() {
        this.delegate.mouseClicked();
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

    public int m_71845070() {
        return this.height;
    }
}

