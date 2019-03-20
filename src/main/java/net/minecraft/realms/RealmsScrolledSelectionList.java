package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;

@Environment(EnvType.CLIENT)
public abstract class RealmsScrolledSelectionList extends RealmsGuiEventListener {
    private final RealmsScrolledSelectionListProxy f_56062285;

    public RealmsScrolledSelectionList(int i, int j, int k, int l, int m) {
        this.f_56062285 = new RealmsScrolledSelectionListProxy(this, i, j, k, l, m);
    }

    public void m_89072669(int i, int j, float f) {
        this.f_56062285.render(i, j, f);
    }

    public int m_18427624() {
        return this.f_56062285.m_67751933();
    }

    protected void m_59319414(int i, int j, int k, int l, Tezzelator tezzelator, int m, int n) {
    }

    public void m_33236647(int i, int j, int k, int l, int m, int n) {
        this.m_59319414(i, j, k, l, Tezzelator.INSTANCE, m, n);
    }

    public int m_84863416() {
        return 0;
    }

    public boolean m_91412450(int i, int j, double d, double e) {
        return true;
    }

    public boolean m_08164471(int i) {
        return false;
    }

    public void m_58677050() {
    }

    public int m_14555163() {
        return 0;
    }

    public int m_97779025() {
        return this.f_56062285.m_67751933() / 2 + 124;
    }

    public void m_33005269(int i) {
        this.f_56062285.scroll(i);
    }

    public int m_31454649() {
        return this.f_56062285.getScrollAmount();
    }

    protected void m_64546992(int i, int j, int k, int l) {
    }

    @Override
    public GuiEventListener m_32960168() {
        return this.f_56062285;
    }
}

