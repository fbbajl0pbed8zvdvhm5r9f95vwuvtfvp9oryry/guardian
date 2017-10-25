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

    public int width() {
        return this.proxy.getWidth();
    }

    protected void renderItem(int i, int j, int k, int l, Tezzelator tezzelator, int m, int n) {
    }

    public void renderItem(int i, int j, int k, int l, int m, int n) {
        this.renderItem(i, j, k, l, Tezzelator.instance, m, n);
    }

    public int getItemCount() {
        return 0;
    }

    public boolean selectItem(int i, int j, double d, double e) {
        return true;
    }

    public boolean isSelectedItem(int i) {
        return false;
    }

    public void renderBackground() {
    }

    public int getMaxPosition() {
        return 0;
    }

    public int getScrollbarPosition() {
        return this.proxy.getWidth() / 2 + 124;
    }

    @Override
    public boolean mouseScrolled(double d) {
        return this.proxy.mouseScrolled(d);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return this.proxy.mouseClicked(d, e, i);
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        return this.proxy.mouseReleased(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.proxy.mouseDragged(d, e, i, f, g);
    }

    public void scroll(int i) {
        this.proxy.scroll(i);
    }

    public int getScroll() {
        return this.proxy.getScrollAmount();
    }

    protected void renderList(int i, int j, int k, int l) {
    }

    public void itemClicked(int i, int j, double d, double e, int k) {
    }

    public void renderSelected(int i, int j, int k, Tezzelator tezzelator) {
    }

    public void setLeftPos(int i) {
        this.proxy.setX(i);
    }

    public int getMouseY() {
        return this.proxy.getMouseY();
    }

    public int getMouseX() {
        return this.proxy.getMouseX();
    }

    public int headerHeight() {
        return this.proxy.m_5809134();
    }

    public double m_1769643() {
        return this.proxy.m_8446822();
    }

    public int itemHeight() {
        return this.proxy.m_8874549();
    }

    public boolean isVisible() {
        return this.proxy.isVisible();
    }
}

