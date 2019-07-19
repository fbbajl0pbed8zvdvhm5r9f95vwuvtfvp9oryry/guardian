package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ScrolledSelectionList;

@Environment(EnvType.CLIENT)
public class RealmsScrolledSelectionListProxy extends ScrolledSelectionList {
    private final RealmsScrolledSelectionList realmsScrolledSelectionList;

    public RealmsScrolledSelectionListProxy(RealmsScrolledSelectionList realmsScrolledSelectionList, int i, int j, int k, int l, int m) {
        super(Minecraft.getInstance(), i, j, k, l, m);
        this.realmsScrolledSelectionList = realmsScrolledSelectionList;
    }

    public int getItemCount() {
        return this.realmsScrolledSelectionList.getItemCount();
    }

    public boolean selectItem(int i, int j, double d, double e) {
        return this.realmsScrolledSelectionList.selectItem(i, j, d, e);
    }

    public boolean isSelectedItem(int i) {
        return this.realmsScrolledSelectionList.isSelectedItem(i);
    }

    public void renderBackground() {
        this.realmsScrolledSelectionList.renderBackground();
    }

    public void renderItem(int i, int j, int k, int l, int m, int n, float f) {
        this.realmsScrolledSelectionList.renderItem(i, j, k, l, m, n);
    }

    public int getWidth() {
        return this.width;
    }

    public int getMaxPosition() {
        return this.realmsScrolledSelectionList.getMaxPosition();
    }

    public int getScrollbarPosition() {
        return this.realmsScrolledSelectionList.getScrollbarPosition();
    }

    public boolean mouseScrolled(double d, double e, double f) {
        return this.realmsScrolledSelectionList.mouseScrolled(d, e, f) ? true : super.mouseScrolled(d, e, f);
    }

    public boolean mouseClicked(double d, double e, int i) {
        return this.realmsScrolledSelectionList.mouseClicked(d, e, i) ? true : super.mouseClicked(d, e, i);
    }

    public boolean mouseReleased(double d, double e, int i) {
        return this.realmsScrolledSelectionList.mouseReleased(d, e, i);
    }

    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.realmsScrolledSelectionList.mouseDragged(d, e, i, f, g);
    }
}

