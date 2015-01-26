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
        return this.delegate.size();
    }

    @Override
    protected void entryClicked(int i, boolean bl, int j, int k) {
        this.delegate.entryClicked(i, bl, j, k);
    }

    @Override
    protected boolean isEntrySelected(int i) {
        return this.delegate.isEntrySelected(i);
    }

    @Override
    protected void renderBackground() {
        this.delegate.renderBackground();
    }

    @Override
    protected void renderEntry(int i, int j, int k, int l, int m, int n) {
        this.delegate.renderEntry(i, j, k, l, m, n);
    }

    public int getWidth() {
        return super.width;
    }

    public int getMouseY() {
        return super.mouseY;
    }

    public int getMouseX() {
        return super.mouseX;
    }

    @Override
    protected int getHeight() {
        return this.delegate.getHeight();
    }

    @Override
    protected int getScrollbarPosition() {
        return this.delegate.getScrollbarPosition();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
    }
}

