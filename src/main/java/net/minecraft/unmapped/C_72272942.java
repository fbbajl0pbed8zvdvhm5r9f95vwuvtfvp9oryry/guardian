package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.realms.RealmsSliderButton;

@Environment(EnvType.CLIENT)
public class C_72272942 extends OptionSliderWidget implements C_40362503<RealmsSliderButton> {
    private final RealmsSliderButton f_48180074;

    public C_72272942(RealmsSliderButton realmsSliderButton, int i, int j, int k, int l, double d) {
        super(i, j, k, l, d);
        this.f_48180074 = realmsSliderButton;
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

    public int m_53964793() {
        return this.y;
    }

    @Override
    public void m_15978786(double d, double e) {
        this.f_48180074.m_86880754(d, e);
    }

    @Override
    public void release(double d, double e) {
        this.f_48180074.m_73523046(d, e);
    }

    @Override
    protected void update() {
        this.f_48180074.m_29028089();
    }

    @Override
    protected void m_10325391() {
        this.f_48180074.m_63154378();
    }

    public double m_19958715() {
        return this.value;
    }

    public void m_74146158(double d) {
        this.value = d;
    }

    @Override
    public void renderBackground(Minecraft minecraft, int i, int j) {
        super.renderBackground(minecraft, i, j);
    }

    public RealmsSliderButton m_93515290() {
        return this.f_48180074;
    }

    @Override
    public int getYImage(boolean bl) {
        return this.f_48180074.m_52384351(bl);
    }

    public int m_09971756() {
        return this.height;
    }
}

