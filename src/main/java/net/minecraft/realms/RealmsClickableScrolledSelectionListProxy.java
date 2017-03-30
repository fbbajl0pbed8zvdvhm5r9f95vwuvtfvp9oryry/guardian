package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;
import org.lwjgl.input.Mouse;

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
    protected void entryClicked(int i, boolean bl, int j, int k) {
        this.delegate.selectItem(i, bl, j, k);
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

    public int getMouseY() {
        return this.mouseY;
    }

    public int getMouseX() {
        return this.mouseX;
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
    public void handleMouse() {
        super.handleMouse();
        if (this.scrollSpeedMultiplier > 0.0F && Mouse.getEventButtonState()) {
            this.delegate.customMouseEvent(this.minY, this.maxY, this.headerHeight, this.scrollAmount, this.entryHeight);
        }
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
}

