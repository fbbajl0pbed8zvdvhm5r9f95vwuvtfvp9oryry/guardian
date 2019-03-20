package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;

@Environment(EnvType.CLIENT)
public abstract class RealmsClickableScrolledSelectionList extends RealmsGuiEventListener {
    private final RealmsClickableScrolledSelectionListProxy f_61355575;

    public RealmsClickableScrolledSelectionList(int i, int j, int k, int l, int m) {
        this.f_61355575 = new RealmsClickableScrolledSelectionListProxy(this, i, j, k, l, m);
    }

    public void m_09636689(int i, int j, float f) {
        this.f_61355575.render(i, j, f);
    }

    public int m_51609876() {
        return this.f_61355575.m_97176778();
    }

    protected void m_78244244(int i, int j, int k, int l, Tezzelator tezzelator, int m, int n) {
    }

    public void m_23423900(int i, int j, int k, int l, int m, int n) {
        this.m_78244244(i, j, k, l, Tezzelator.INSTANCE, m, n);
    }

    public int m_24937026() {
        return 0;
    }

    public boolean m_33182724(int i, int j, double d, double e) {
        return true;
    }

    public boolean m_65004080(int i) {
        return false;
    }

    public void m_91732685() {
    }

    public int m_68743105() {
        return 0;
    }

    public int m_97975207() {
        return this.f_61355575.m_97176778() / 2 + 124;
    }

    @Override
    public GuiEventListener m_32960168() {
        return this.f_61355575;
    }

    public void m_36719874(int i) {
        this.f_61355575.scroll(i);
    }

    public int m_16925870() {
        return this.f_61355575.getScrollAmount();
    }

    protected void m_22416701(int i, int j, int k, int l) {
    }

    public void m_87546991(int i, int j, double d, double e, int k) {
    }

    public void m_62108565(int i, int j, int k, Tezzelator tezzelator) {
    }

    public void m_98514196(int i) {
        this.f_61355575.setX(i);
    }

    public int m_49736294() {
        return this.f_61355575.m_75548148();
    }

    public int m_59511475() {
        return this.f_61355575.m_55808316();
    }

    public int m_96012769() {
        return this.f_61355575.m_16343621();
    }

    public double m_74007614() {
        return this.f_61355575.m_64599126();
    }

    public int m_77705766() {
        return this.f_61355575.m_44248644();
    }

    public boolean m_60303254() {
        return this.f_61355575.isVisible();
    }
}

