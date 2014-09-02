package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.DelegatingRealmsSimpleScrolledSelectionListWidget;

@Environment(EnvType.CLIENT)
public class RealmsSimpleScrolledSelectionList {
    private final DelegatingRealmsSimpleScrolledSelectionListWidget proxy;

    public RealmsSimpleScrolledSelectionList(int var1, int var2, int var3, int var4, int var5) {
        this.proxy = new DelegatingRealmsSimpleScrolledSelectionListWidget(this, var1, var2, var3, var4, var5);
    }

    public void render(int var1, int var2, float var3) {
        this.proxy.render(var1, var2, var3);
    }

    public int width() {
        return this.proxy.getWidth();
    }

    public int getLastMouseY() {
        return this.proxy.getLastMouseY();
    }

    public int getLastMouseX() {
        return this.proxy.getLastMouseX();
    }

    protected void renderItem(int var1, int var2, int var3, int var4, Tezzelator var5, int var6, int var7) {
    }

    public void renderItem(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.renderItem(var1, var2, var3, var4, Tezzelator.instance, var5, var6);
    }

    public int getItemCount() {
        return 0;
    }

    public void selectItem(int var1, boolean var2, int var3, int var4) {
    }

    public boolean isSelectedItem(int var1) {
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

    public void scroll(int var1) {
        this.proxy.scroll(var1);
    }

    public int getScroll() {
        return this.proxy.getScrollAmount();
    }

    protected void renderList(int var1, int var2, int var3, int var4) {
    }
}

