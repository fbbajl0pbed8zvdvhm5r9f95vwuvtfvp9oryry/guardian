package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_01559903;

@Environment(EnvType.CLIENT)
public class RealmsButtonProxy extends C_01559903 implements RealmsAbstractButtonProxy<RealmsButton> {
    private final RealmsButton f_34736096;

    public RealmsButtonProxy(RealmsButton realmsButton, int i, int j, String string) {
        super(i, j, string);
        this.f_34736096 = realmsButton;
    }

    public RealmsButtonProxy(RealmsButton realmsButton, int i, int j, String string, int k, int l) {
        super(i, j, k, l, string);
        this.f_34736096 = realmsButton;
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
        this.f_34736096.mouseClicked();
    }

    @Override
    public void release(double d, double e) {
        this.f_34736096.mouseReleased(d, e);
    }

    @Override
    public void renderBackground(Minecraft minecraft, int i, int j) {
        this.f_34736096.renderBackground(i, j);
    }

    public RealmsButton m_63636182() {
        return this.f_34736096;
    }

    @Override
    public int getYImage(boolean bl) {
        return this.f_34736096.getSuperYImage(bl);
    }

    public int m_25695969(boolean bl) {
        return super.getYImage(bl);
    }

    public int m_71845070() {
        return this.height;
    }
}

