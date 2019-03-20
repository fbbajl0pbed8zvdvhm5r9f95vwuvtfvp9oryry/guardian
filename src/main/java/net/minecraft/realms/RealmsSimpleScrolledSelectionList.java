package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;

@Environment(EnvType.CLIENT)
public abstract class RealmsSimpleScrolledSelectionList extends RealmsGuiEventListener {
    private final RealmsSimpleScrolledSelectionListProxy f_82246537;

    public RealmsSimpleScrolledSelectionList(int i, int j, int k, int l, int m) {
        this.f_82246537 = new RealmsSimpleScrolledSelectionListProxy(this, i, j, k, l, m);
    }

    public void m_21079432(int i, int j, float f) {
        this.f_82246537.render(i, j, f);
    }

    public int m_39205332() {
        return this.f_82246537.m_79411853();
    }

    protected void m_34583387(int i, int j, int k, int l, Tezzelator tezzelator, int m, int n) {
    }

    public void m_65060137(int i, int j, int k, int l, int m, int n) {
        this.m_34583387(i, j, k, l, Tezzelator.INSTANCE, m, n);
    }

    public int m_39761354() {
        return 0;
    }

    public boolean m_37672738(int i, int j, double d, double e) {
        return true;
    }

    public boolean m_13145658(int i) {
        return false;
    }

    public void m_20060187() {
    }

    public int m_02516299() {
        return 0;
    }

    public int m_18148881() {
        return this.f_82246537.m_79411853() / 2 + 124;
    }

    @Override
    public GuiEventListener m_32960168() {
        return this.f_82246537;
    }

    public void m_46439946(int i) {
        this.f_82246537.scroll(i);
    }

    public int m_15437918() {
        return this.f_82246537.getScrollAmount();
    }

    protected void m_35872912(int i, int j, int k, int l) {
    }
}

