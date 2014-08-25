package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsClickableScrolledSelectionList {
    private final RealmsClickableScrolledSelectionListProxy proxy;

    public RealmsClickableScrolledSelectionList(int var1, int var2, int var3, int var4, int var5) {
        this.proxy = new RealmsClickableScrolledSelectionListProxy(this, var1, var2, var3, var4, var5);
    }

    public void render(int var1, int var2, float var3) {
        this.proxy.render(var1, var2, var3);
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

    protected void renderEntry(int var1, int var2, int var3, int var4, Tezzelator var5, int var6, int var7) {
    }

    public void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.renderEntry(var1, var2, var3, var4, Tezzelator.INSTANCE, var5, var6);
    }

    public int size() {
        return 0;
    }

    public void entrySelected(int var1, boolean var2, int var3, int var4) {
    }

    public boolean isEntrySelected(int var1) {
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

    public void m_89478448(int var1, int var2, int var3, float var4, int var5) {
    }

    public void scroll(int var1) {
        this.proxy.scroll(var1);
    }

    public int getScrollAmount() {
        return this.proxy.getScrollAmount();
    }

    protected void m_04740973(int var1, int var2, int var3, int var4) {
    }

    public void m_21550757(int var1, int var2, int var3, int var4, int var5) {
    }

    public void renderSelected(int var1, int var2, int var3, Tezzelator var4) {
    }

    public void setX(int var1) {
        this.proxy.setX(var1);
    }
}

