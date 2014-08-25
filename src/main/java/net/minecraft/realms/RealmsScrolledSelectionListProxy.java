package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;

@Environment(EnvType.CLIENT)
public class RealmsScrolledSelectionListProxy extends ListWidget {
    private final RealmsScrolledSelectionList delegate;

    public RealmsScrolledSelectionListProxy(RealmsScrolledSelectionList var1, int var2, int var3, int var4, int var5, int var6) {
        super(Minecraft.getInstance(), var2, var3, var4, var5, var6);
        this.delegate = var1;
    }

    @Override
    protected int size() {
        return this.delegate.size();
    }

    @Override
    protected void entryClicked(int var1, boolean var2, int var3, int var4) {
        this.delegate.entryClicked(var1, var2, var3, var4);
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return this.delegate.isEntrySelected(var1);
    }

    @Override
    protected void renderBackground() {
        this.delegate.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.delegate.renderEntry(var1, var2, var3, var4, var5, var6);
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

