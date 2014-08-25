package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
public class RealmsClickableScrolledSelectionListProxy extends ListWidget {
    private final RealmsClickableScrolledSelectionList delegate;

    public RealmsClickableScrolledSelectionListProxy(RealmsClickableScrolledSelectionList var1, int var2, int var3, int var4, int var5, int var6) {
        super(Minecraft.getInstance(), var2, var3, var4, var5, var6);
        this.delegate = var1;
    }

    @Override
    protected int size() {
        return this.delegate.getItemCount();
    }

    @Override
    protected void entryClicked(int var1, boolean var2, int var3, int var4) {
        this.delegate.selectItem(var1, var2, var3, var4);
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return this.delegate.isSelectedItem(var1);
    }

    @Override
    protected void renderBackground() {
        this.delegate.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.delegate.renderItem(var1, var2, var3, var4, var5, var6);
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

    public void renderSelected(int var1, int var2, int var3, Tezzelator var4) {
        this.delegate.renderSelected(var1, var2, var3, var4);
    }

    @Override
    protected void renderList(int var1, int var2, int var3, int var4) {
        int var5 = this.size();

        for (int var6 = 0; var6 < var5; var6++) {
            int var7 = var2 + var6 * this.entryHeight + this.headerHeight;
            int var8 = this.entryHeight - 4;
            if (var7 > this.maxY || var7 + var8 < this.minY) {
                this.renderEntryOutOfBounds(var6, var1, var7);
            }

            if (this.renderSelectionHighlight && this.isEntrySelected(var6)) {
                this.renderSelected(this.width, var7, var8, Tezzelator.instance);
            }

            this.renderEntry(var6, var1, var7, var8, var3, var4);
        }
    }
}

