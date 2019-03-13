package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.realms.RealmsScrolledSelectionList;

@Environment(EnvType.CLIENT)
public class C_39378648 extends ListWidget {
    private final RealmsScrolledSelectionList f_10515040;

    public C_39378648(RealmsScrolledSelectionList realmsScrolledSelectionList, int i, int j, int k, int l, int m) {
        super(Minecraft.getInstance(), i, j, k, l, m);
        this.f_10515040 = realmsScrolledSelectionList;
    }

    @Override
    protected int size() {
        return this.f_10515040.m_84863416();
    }

    @Override
    protected boolean entryClicked(int i, int j, double d, double e) {
        return this.f_10515040.m_91412450(i, j, d, e);
    }

    @Override
    protected boolean isEntrySelected(int i) {
        return this.f_10515040.m_08164471(i);
    }

    @Override
    protected void renderBackground() {
        this.f_10515040.m_58677050();
    }

    @Override
    protected void renderEntry(int i, int j, int k, int l, int m, int n, float f) {
        this.f_10515040.m_33236647(i, j, k, l, m, n);
    }

    public int m_67751933() {
        return this.width;
    }

    @Override
    protected int getHeight() {
        return this.f_10515040.m_14555163();
    }

    @Override
    protected int getScrollbarPosition() {
        return this.f_10515040.m_97779025();
    }

    @Override
    public boolean mouseScrolled(double d, double e, double f) {
        return this.f_10515040.m_71516961(d, e, f) ? true : super.mouseScrolled(d, e, f);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return this.f_10515040.m_10802945(d, e, i) ? true : super.mouseClicked(d, e, i);
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        return this.f_10515040.m_73025846(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.f_10515040.m_00867218(d, e, i, f, g);
    }
}

