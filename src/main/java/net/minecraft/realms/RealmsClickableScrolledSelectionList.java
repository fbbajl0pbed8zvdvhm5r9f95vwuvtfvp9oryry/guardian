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

    public int getWidth() {
        return this.proxy.getWidth();
    }

    public int getMouseY() {
        return this.proxy.getMouseY();
    }

    public int getMouseX() {
        return this.proxy.getMouseX();
    }

    protected void renderEntry(int i, int j, int k, int l, Tezzelator tezzelator, int m, int n) {
    }

    public void renderEntry(int i, int j, int k, int l, int m, int n) {
        this.renderEntry(i, j, k, l, Tezzelator.INSTANCE, m, n);
    }

    public int size() {
        return 0;
    }

    public void entrySelected(int i, boolean bl, int j, int k) {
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

    public void handleMouse() {
        this.proxy.handleMouse();
    }

    public void m_89478448(int i, int j, int k, float f, int l) {
    }

    public void scroll(int i) {
        this.proxy.scroll(i);
    }

    public int getScrollAmount() {
        return this.proxy.getScrollAmount();
    }

    protected void m_04740973(int i, int j, int k, int l) {
    }

    public void m_21550757(int i, int j, int k, int l, int m) {
    }

    public void renderSelected(int i, int j, int k, Tezzelator tezzelator) {
    }

    public void setX(int i) {
        this.proxy.setX(i);
    }
}

