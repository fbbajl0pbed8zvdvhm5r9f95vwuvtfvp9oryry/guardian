package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.realms.RealmsSliderButton;

@Environment(EnvType.CLIENT)
public class C_1060588 extends OptionSliderWidget implements C_4446418<RealmsSliderButton> {
    private final RealmsSliderButton f_0420313;

    public C_1060588(RealmsSliderButton realmsSliderButton, int i, int j, int k, int l, double d) {
        super(i, j, k, l, d);
        this.f_0420313 = realmsSliderButton;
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

    public int m_4901924() {
        return this.y;
    }

    @Override
    public void m_6397447(double d, double e) {
        this.f_0420313.onClick(d, e);
    }

    @Override
    public void release(double d, double e) {
        this.f_0420313.onRelease(d, e);
    }

    @Override
    protected void update() {
        this.f_0420313.updateMessage();
    }

    @Override
    protected void m_8748433() {
        this.f_0420313.applyValue();
    }

    public double m_0277907() {
        return this.value;
    }

    public void m_2407473(double d) {
        this.value = d;
    }

    @Override
    public void renderBackground(Minecraft minecraft, int i, int j) {
        super.renderBackground(minecraft, i, j);
    }

    public RealmsSliderButton get() {
        return this.f_0420313;
    }

    @Override
    public int getYImage(boolean bl) {
        return this.f_0420313.getYImage(bl);
    }

    public int m_5776072() {
        return this.height;
    }
}

