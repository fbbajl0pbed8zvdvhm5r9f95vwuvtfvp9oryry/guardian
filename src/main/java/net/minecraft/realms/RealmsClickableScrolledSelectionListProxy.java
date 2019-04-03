package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;

@Environment(EnvType.CLIENT)
public class RealmsClickableScrolledSelectionListProxy extends ListWidget {
    private final RealmsClickableScrolledSelectionList f_93974343;

    public RealmsClickableScrolledSelectionListProxy(
        RealmsClickableScrolledSelectionList realmsClickableScrolledSelectionList, int i, int j, int k, int l, int m
    ) {
        super(Minecraft.getInstance(), i, j, k, l, m);
        this.f_93974343 = realmsClickableScrolledSelectionList;
    }

    @Override
    public int size() {
        return this.f_93974343.m_24937026();
    }

    @Override
    public boolean entryClicked(int i, int j, double d, double e) {
        return this.f_93974343.m_33182724(i, j, d, e);
    }

    @Override
    public boolean isEntrySelected(int i) {
        return this.f_93974343.m_65004080(i);
    }

    @Override
    public void renderBackground() {
        this.f_93974343.m_91732685();
    }

    @Override
    public void renderEntry(int i, int j, int k, int l, int m, int n, float f) {
        this.f_93974343.m_23423900(i, j, k, l, m, n);
    }

    public int m_97176778() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return this.f_93974343.m_68743105();
    }

    @Override
    public int getScrollbarPosition() {
        return this.f_93974343.m_97975207();
    }

    public void m_16866137(int i, int j, int k, int l, int m) {
        this.f_93974343.m_87546991(i, j, k, l, m);
    }

    @Override
    public boolean mouseScrolled(double d, double e, double f) {
        return this.f_93974343.m_71516961(d, e, f) ? true : super.mouseScrolled(d, e, f);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return this.f_93974343.m_10802945(d, e, i) ? true : super.mouseClicked(d, e, i);
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        return this.f_93974343.m_73025846(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.f_93974343.m_00867218(d, e, i, f, g) ? true : super.mouseDragged(d, e, i, f, g);
    }

    public void m_56109868(int i, int j, int k, Tezzelator tezzelator) {
        this.f_93974343.m_62108565(i, j, k, tezzelator);
    }

    @Override
    public void renderList(int i, int j, int k, int l, float f) {
        int m = this.size();

        for (int n = 0; n < m; n++) {
            int o = j + n * this.entryHeight + this.headerHeight;
            int p = this.entryHeight - 4;
            if (o > this.maxY || o + p < this.minY) {
                this.renderEntryOutOfBounds(n, i, o, f);
            }

            if (this.renderSelectionHighlight && this.isEntrySelected(n)) {
                this.m_56109868(this.width, o, p, Tezzelator.INSTANCE);
            }

            this.renderEntry(n, i, o, p, k, l, f);
        }
    }

    public int m_75548148() {
        return this.minY;
    }

    public int m_55808316() {
        return this.maxY;
    }

    public int m_16343621() {
        return this.headerHeight;
    }

    public double m_64599126() {
        return this.scrollAmount;
    }

    public int m_44248644() {
        return this.entryHeight;
    }
}

