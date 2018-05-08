package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;

@Environment(EnvType.CLIENT)
public class RealmsScrolledSelectionListProxy extends ListWidget {
    private final RealmsScrolledSelectionList delegate;

    public RealmsScrolledSelectionListProxy(RealmsScrolledSelectionList realmsScrolledSelectionList, int i, int j, int k, int l, int m) {
        super(Minecraft.getInstance(), i, j, k, l, m);
        this.delegate = realmsScrolledSelectionList;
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
        return this.delegate.mouseClicked(d, e, i) ? true : super.mouseClicked(d, e, i);
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        return this.delegate.mouseReleased(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.delegate.mouseDragged(d, e, i, f, g);
    }
}

