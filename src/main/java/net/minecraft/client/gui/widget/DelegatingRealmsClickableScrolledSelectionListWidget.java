package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.realms.RealmsClickableScrolledSelectionList;
import net.minecraft.realms.Tezzelator;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
public class DelegatingRealmsClickableScrolledSelectionListWidget extends ListWidget {
    private final RealmsClickableScrolledSelectionList list;

    public DelegatingRealmsClickableScrolledSelectionListWidget(RealmsClickableScrolledSelectionList var1, int var2, int var3, int var4, int var5, int var6) {
        super(MinecraftClient.getInstance(), var2, var3, var4, var5, var6);
        this.list = var1;
    }

    @Override
    protected int getEntryCount() {
        return this.list.getItemCount();
    }

    @Override
    protected void selectEntry(int var1, boolean var2, int var3, int var4) {
        this.list.selectItem(var1, var2, var3, var4);
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return this.list.isSelectedItem(var1);
    }

    @Override
    protected void renderBackground() {
        this.list.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.list.renderEntry(var1, var2, var3, var4, var5, var6);
    }

    public int getWidth() {
        return super.width;
    }

    public int getLastMouseY() {
        return super.lastMouseY;
    }

    public int getLastMouseX() {
        return super.lastMouseX;
    }

    @Override
    protected int getMaxPosition() {
        return this.list.getMaxPosition();
    }

    @Override
    protected int getScrollbarPosition() {
        return this.list.getScrollbarPosition();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        if (this.scrollSpeed > 0.0F && Mouse.getEventButtonState()) {
            this.list.customMouseEvent(this.yStart, this.yEnd, this.headerHeight, this.scrollAmount, this.entryHeight);
        }
    }

    public void renderSelected(int var1, int var2, int var3, Tezzelator var4) {
        this.list.renderSelected(var1, var2, var3, var4);
    }

    @Override
    protected void renderList(int var1, int var2, int var3, int var4) {
        int var5 = this.getEntryCount();

        for (int var6 = 0; var6 < var5; var6++) {
            int var7 = var2 + var6 * this.entryHeight + this.headerHeight;
            int var8 = this.entryHeight - 4;
            if (var7 > this.yEnd || var7 + var8 < this.yStart) {
                this.updateItemPosition(var6, var1, var7);
            }

            if (this.renderSelection && this.isEntrySelected(var6)) {
                this.renderSelected(this.width, var7, var8, Tezzelator.instance);
            }

            this.renderEntry(var6, var1, var7, var8, var3, var4);
        }
    }
}

