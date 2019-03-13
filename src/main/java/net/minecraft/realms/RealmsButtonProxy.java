package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_0818095;
import net.minecraft.unmapped.C_4446418;

@Environment(EnvType.CLIENT)
public class RealmsButtonProxy extends C_0818095 implements C_4446418<RealmsButton> {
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
    public boolean m_8905958() {
        return this.active;
    }

    @Override
    public void m_1812825(boolean bl) {
        this.active = bl;
    }

    @Override
    public boolean m_6071077() {
        return this.visible;
    }

    @Override
    public void m_2346325(boolean bl) {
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

    public int m_6917855() {
        return this.y;
    }

    @Override
    public void m_9319498() {
        this.delegate.onPress();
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

    public int m_0346081() {
        return this.height;
    }
}

