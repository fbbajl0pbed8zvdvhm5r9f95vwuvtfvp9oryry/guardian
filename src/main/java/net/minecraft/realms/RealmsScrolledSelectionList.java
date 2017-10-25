package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsScrolledSelectionList extends RealmsGuiEventListener {
    private final RealmsScrolledSelectionListProxy proxy;

    public RealmsScrolledSelectionList(int i, int j, int k, int l, int m) {
        this.proxy = new RealmsScrolledSelectionListProxy(this, i, j, k, l, m);
    }

    public void render(int i, int j, float f) {
        this.proxy.render(i, j, f);
    }

    public int getWidth() {
        return this.proxy.getWidth();
    }

    protected void renderEntry(int i, int j, int k, int l, Tezzelator tezzelator, int m, int n) {
    }

    public void renderEntry(int i, int j, int k, int l, int m, int n) {
        this.renderEntry(i, j, k, l, Tezzelator.INSTANCE, m, n);
    }

    public int size() {
        return 0;
    }

    public boolean entryClicked(int i, int j, double d, double e) {
        return true;
    }

    public boolean isEntrySelected(int i) {
        return false;
    }

    public void renderBackground() {
    }

    public int getHeight() {
        return 0;
    }

    public int getScrollbarPosition() {
        return this.proxy.getWidth() / 2 + 124;
    }

    public void scroll(int i) {
        this.proxy.scroll(i);
    }

    public int getScrollAmount() {
        return this.proxy.getScrollAmount();
    }

    protected void m_55472119(int i, int j, int k, int l) {
    }

    @Override
    public boolean m_02564084(double d) {
        return this.proxy.mouseScrolled(d);
    }

    @Override
    public boolean m_10802945(double d, double e, int i) {
        return this.proxy.mouseClicked(d, e, i);
    }

    @Override
    public boolean m_73025846(double d, double e, int i) {
        return this.proxy.mouseReleased(d, e, i);
    }

    @Override
    public boolean m_00867218(double d, double e, int i, double f, double g) {
        return this.proxy.mouseDragged(d, e, i, f, g);
    }
}

