package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.realms.RealmsScrolledSelectionList;

@Environment(EnvType.CLIENT)
public class C_4760572 extends ListWidget {
    private final RealmsScrolledSelectionList f_1884035;

    public C_4760572(RealmsScrolledSelectionList realmsScrolledSelectionList, int i, int j, int k, int l, int m) {
        super(Minecraft.getInstance(), i, j, k, l, m);
        this.f_1884035 = realmsScrolledSelectionList;
    }

    @Override
    protected int size() {
        return this.f_1884035.getItemCount();
    }

    @Override
    protected boolean entryClicked(int i, int j, double d, double e) {
        return this.f_1884035.selectItem(i, j, d, e);
    }

    @Override
    protected boolean isEntrySelected(int i) {
        return this.f_1884035.isSelectedItem(i);
    }

    @Override
    protected void renderBackground() {
        this.f_1884035.renderBackground();
    }

    @Override
    protected void renderEntry(int i, int j, int k, int l, int m, int n, float f) {
        this.f_1884035.renderItem(i, j, k, l, m, n);
    }

    public int m_2011993() {
        return this.width;
    }

    @Override
    protected int getHeight() {
        return this.f_1884035.getMaxPosition();
    }

    @Override
    protected int getScrollbarPosition() {
        return this.f_1884035.getScrollbarPosition();
    }

    @Override
    public boolean mouseScrolled(double d, double e, double f) {
        return this.f_1884035.mouseScrolled(d, e, f) ? true : super.mouseScrolled(d, e, f);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return this.f_1884035.mouseClicked(d, e, i) ? true : super.mouseClicked(d, e, i);
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        return this.f_1884035.mouseReleased(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.f_1884035.mouseDragged(d, e, i, f, g);
    }
}

