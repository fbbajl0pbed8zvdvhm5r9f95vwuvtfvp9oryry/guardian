package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.realms.RealmsClickableScrolledSelectionList;
import net.minecraft.realms.Tezzelator;

@Environment(EnvType.CLIENT)
public class C_2877231 extends ListWidget {
    private final RealmsClickableScrolledSelectionList f_3030780;

    public C_2877231(RealmsClickableScrolledSelectionList realmsClickableScrolledSelectionList, int i, int j, int k, int l, int m) {
        super(Minecraft.getInstance(), i, j, k, l, m);
        this.f_3030780 = realmsClickableScrolledSelectionList;
    }

    @Override
    protected int size() {
        return this.f_3030780.getItemCount();
    }

    @Override
    protected boolean entryClicked(int i, int j, double d, double e) {
        return this.f_3030780.selectItem(i, j, d, e);
    }

    @Override
    protected boolean isEntrySelected(int i) {
        return this.f_3030780.isSelectedItem(i);
    }

    @Override
    protected void renderBackground() {
        this.f_3030780.renderBackground();
    }

    @Override
    protected void renderEntry(int i, int j, int k, int l, int m, int n, float f) {
        this.f_3030780.renderItem(i, j, k, l, m, n);
    }

    public int m_3643456() {
        return this.width;
    }

    @Override
    protected int getHeight() {
        return this.f_3030780.getMaxPosition();
    }

    @Override
    protected int getScrollbarPosition() {
        return this.f_3030780.getScrollbarPosition();
    }

    @Override
    public boolean mouseScrolled(double d, double e, double f) {
        return this.f_3030780.mouseScrolled(d, e, f) ? true : super.mouseScrolled(d, e, f);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return this.f_3030780.mouseClicked(d, e, i) ? true : m_1330884(this, d, e, i);
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        return this.f_3030780.mouseReleased(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.f_3030780.mouseDragged(d, e, i, f, g) ? true : super.mouseDragged(d, e, i, f, g);
    }

    public void m_1167454(int i, int j, int k, Tezzelator tezzelator) {
        this.f_3030780.renderSelected(i, j, k, tezzelator);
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
                this.m_1167454(this.width, o, p, Tezzelator.instance);
            }

            this.renderEntry(n, i, o, p, k, l, f);
        }
    }

    public int m_0162661() {
        return this.minY;
    }

    public int m_0887055() {
        return this.maxY;
    }

    public int m_5290424() {
        return this.headerHeight;
    }

    public double m_0306118() {
        return this.scrollAmount;
    }

    public int m_0766658() {
        return this.entryHeight;
    }
}

