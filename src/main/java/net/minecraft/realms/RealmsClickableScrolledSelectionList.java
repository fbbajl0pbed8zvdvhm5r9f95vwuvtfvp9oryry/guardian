package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsClickableScrolledSelectionList extends RealmsGuiEventListener {
    private final RealmsClickableScrolledSelectionListProxy proxy;

    public RealmsClickableScrolledSelectionList(int i, int j, int k, int l, int m) {
        this.proxy = new RealmsClickableScrolledSelectionListProxy(this, i, j, k, l, m);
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

    public boolean entrySelected(int i, int j, double d, double e) {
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

    public void scroll(int i) {
        this.proxy.scroll(i);
    }

    public int getScrollAmount() {
        return this.proxy.getScrollAmount();
    }

    protected void m_04740973(int i, int j, int k, int l) {
    }

    public void m_21550757(int i, int j, double d, double e, int k) {
    }

    public void renderSelected(int i, int j, int k, Tezzelator tezzelator) {
    }

    public void setX(int i) {
        this.proxy.setX(i);
    }

    public int getMouseY() {
        return this.proxy.getMouseY();
    }

    public int getMouseX() {
        return this.proxy.getMouseX();
    }

    public int m_75431053() {
        return this.proxy.m_38469269();
    }

    public double m_74114446() {
        return this.proxy.m_84042234();
    }

    public int m_79852584() {
        return this.proxy.m_53541776();
    }

    public boolean m_90514375() {
        return this.proxy.isVisible();
    }
}

