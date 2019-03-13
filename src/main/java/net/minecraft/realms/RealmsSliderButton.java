package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_13865880;
import net.minecraft.unmapped.C_72272942;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public abstract class RealmsSliderButton extends C_13865880<C_72272942> {
    protected static final Identifier f_13481833 = new Identifier("textures/gui/widgets.png");
    private final int f_01817494;
    private final C_72272942 f_71415354;
    private final double f_13714593;
    private final double f_57093906;

    public RealmsSliderButton(int i, int j, int k, int l, int m, double d, double e) {
        this.f_01817494 = i;
        this.f_13714593 = d;
        this.f_57093906 = e;
        this.f_71415354 = new C_72272942(this, j, k, l, 20, this.m_26170371(m));
        this.m_33412050().setMessage(this.m_80001556());
    }

    public String m_80001556() {
        return "";
    }

    public double m_26170371(double d) {
        return MathHelper.clamp((this.m_68659310(d) - this.f_13714593) / (this.f_57093906 - this.f_13714593), 0.0, 1.0);
    }

    public double m_09888365(double d) {
        return this.m_68659310(MathHelper.m_23874002(MathHelper.clamp(d, 0.0, 1.0), this.f_13714593, this.f_57093906));
    }

    public double m_68659310(double d) {
        return MathHelper.clamp(d, this.f_13714593, this.f_57093906);
    }

    public int m_52384351(boolean bl) {
        return 0;
    }

    public void m_86880754(double d, double e) {
    }

    public void m_73523046(double d, double e) {
    }

    public C_72272942 m_33412050() {
        return this.f_71415354;
    }

    public double m_77507446() {
        return this.f_71415354.m_19958715();
    }

    public void m_99313249(double d) {
        this.f_71415354.m_74146158(d);
    }

    public int m_38239294() {
        return this.f_01817494;
    }

    public void m_24652969(String string) {
        this.f_71415354.setMessage(string);
    }

    public int m_59047025() {
        return this.f_71415354.getWidth();
    }

    public int m_60901547() {
        return this.f_71415354.m_09971756();
    }

    public int m_24774223() {
        return this.f_71415354.m_53964793();
    }

    public abstract void m_63154378();

    public void m_29028089() {
        this.f_71415354.setMessage(this.m_80001556());
    }
}

