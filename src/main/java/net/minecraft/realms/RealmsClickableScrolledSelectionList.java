package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.unmapped.C_2877231;

@Environment(EnvType.CLIENT)
public abstract class RealmsClickableScrolledSelectionList extends RealmsGuiEventListener {
    private final C_2877231 proxy;

    public RealmsClickableScrolledSelectionList(int i, int j, int k, int l, int m) {
        this.proxy = new C_2877231(this, i, j, k, l, m);
    }

    public void render(int i, int j, float f) {
        this.proxy.render(i, j, f);
    }

    public int width() {
        return this.proxy.m_3643456();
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
        return this.proxy.m_3643456() / 2 + 124;
    }

    @Override
    public GuiEventListener getProxy() {
        return this.proxy;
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

    public int m_9190182() {
        return this.proxy.m_0162661();
    }

    public int m_7764786() {
        return this.proxy.m_0887055();
    }

    public int headerHeight() {
        return this.proxy.m_5290424();
    }

    public double m_8501708() {
        return this.proxy.m_0306118();
    }

    public int itemHeight() {
        return this.proxy.m_0766658();
    }

    public boolean isVisible() {
        return this.proxy.isVisible();
    }
}

