package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;

@Environment(EnvType.CLIENT)
public class RealmsClickableScrolledSelectionListProxy extends ListWidget {
    private final RealmsClickableScrolledSelectionList delegate;

    public RealmsClickableScrolledSelectionListProxy(
        RealmsClickableScrolledSelectionList realmsClickableScrolledSelectionList, int i, int j, int k, int l, int m
    ) {
        super(Minecraft.getInstance(), i, j, k, l, m);
        this.delegate = realmsClickableScrolledSelectionList;
    }

    @Override
    protected int size() {
        return this.delegate.getItemCount();
    }

    @Override
    protected boolean entryClicked(int i, int j, double d, double e) {
        return this.delegate.selectItem(i, j, d, e);
    }

    @Override
    protected boolean isEntrySelected(int i) {
        return this.delegate.isSelectedItem(i);
    }

    @Override
    protected void renderBackground() {
        this.delegate.renderBackground();
    }

    @Override
    protected void renderEntry(int i, int j, int k, int l, int m, int n, float f) {
        this.delegate.renderItem(i, j, k, l, m, n);
    }

    public int getWidth() {
        return this.width;
    }

    @Override
    protected int getHeight() {
        return this.delegate.getMaxPosition();
    }

    @Override
    protected int getScrollbarPosition() {
        return this.delegate.getScrollbarPosition();
    }

    @Override
    public boolean mouseScrolled(double d) {
        return this.delegate.mouseScrolled(d) ? true : super.mouseScrolled(d);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return this.delegate.mouseClicked(d, e, i) ? true : m_1358821(this, d, e, i);
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        return this.delegate.mouseReleased(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.delegate.mouseDragged(d, e, i, f, g);
    }

    public void renderSelected(int i, int j, int k, Tezzelator tezzelator) {
        this.delegate.renderSelected(i, j, k, tezzelator);
    }

    @Override
    protected void renderList(int i, int j, int k, int l, float f) {
        int m = this.size();

        for (int n = 0; n < m; n++) {
            int o = j + n * this.entryHeight + this.headerHeight;
            int p = this.entryHeight - 4;
            if (o > this.maxY || o + p < this.minY) {
                this.renderEntryOutOfBounds(n, i, o, f);
            }

            if (this.renderSelectionHighlight && this.isEntrySelected(n)) {
                this.renderSelected(this.width, o, p, Tezzelator.instance);
            }

            this.renderEntry(n, i, o, p, k, l, f);
        }
    }

    public int getMouseY() {
        return this.minY;
    }

    public int getMouseX() {
        return this.maxY;
    }

    public int m_5809134() {
        return this.headerHeight;
    }

    public double m_8446822() {
        return this.scrollAmount;
    }

    public int m_8874549() {
        return this.entryHeight;
    }
}

