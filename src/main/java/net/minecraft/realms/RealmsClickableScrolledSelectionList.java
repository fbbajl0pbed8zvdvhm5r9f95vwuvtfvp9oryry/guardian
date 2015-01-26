package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsClickableScrolledSelectionList {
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

    public int getMouseY() {
        return this.proxy.getMouseY();
    }

    public int getMouseX() {
        return this.proxy.getMouseX();
    }

    protected void renderItem(int i, int j, int k, int l, Tezzelator tezzelator, int m, int n) {
    }

    public void renderItem(int i, int j, int k, int l, int m, int n) {
        this.renderItem(i, j, k, l, Tezzelator.instance, m, n);
    }

    public int getItemCount() {
        return 0;
    }

    public void selectItem(int i, boolean bl, int j, int k) {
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

    public void mouseEvent() {
        this.proxy.handleMouse();
    }

    public void customMouseEvent(int i, int j, int k, float f, int l) {
    }

    public void scroll(int i) {
        this.proxy.scroll(i);
    }

    public int getScroll() {
        return this.proxy.getScrollAmount();
    }

    protected void renderList(int i, int j, int k, int l) {
    }

    public void itemClicked(int i, int j, int k, int l, int m) {
    }

    public void renderSelected(int i, int j, int k, Tezzelator tezzelator) {
    }

    public void setLeftPos(int i) {
        this.proxy.setX(i);
    }
}

