package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1803;

@Environment(EnvType.CLIENT)
public abstract class EntryListWidget extends ListWidget {
    public EntryListWidget(MinecraftClient var1, int var2, int var3, int var4, int var5, int var6) {
        super(var1, var2, var3, var4, var5, var6);
    }

    @Override
    protected void selectEntry(int var1, boolean var2, int var3, int var4) {
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return false;
    }

    @Override
    protected void renderBackground() {
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.method_6697(var1).method_6700(var1, var2, var3, this.getRowWidth(), var4, var5, var6, this.getEntryAt(var5, var6) == var1);
    }

    @Override
    protected void updateItemPosition(int var1, int var2, int var3) {
        this.method_6697(var1).method_9473(var1, var2, var3);
    }

    public boolean mouseClicked(int var1, int var2, int var3) {
        if (this.isMouseInList(var2)) {
            int var4 = this.getEntryAt(var1, var2);
            if (var4 >= 0) {
                int var5 = this.xStart + this.width / 2 - this.getRowWidth() / 2 + 2;
                int var6 = this.yStart + 4 - this.getScrollAmount() + var4 * this.entryHeight + this.headerHeight;
                int var7 = var1 - var5;
                int var8 = var2 - var6;
                if (this.method_6697(var4).method_6699(var4, var1, var2, var3, var7, var8)) {
                    this.setDragging(false);
                    return true;
                }
            }
        }

        return false;
    }

    public boolean mouseReleased(int var1, int var2, int var3) {
        for (int var4 = 0; var4 < this.getEntryCount(); var4++) {
            int var5 = this.xStart + this.width / 2 - this.getRowWidth() / 2 + 2;
            int var6 = this.yStart + 4 - this.getScrollAmount() + var4 * this.entryHeight + this.headerHeight;
            int var7 = var1 - var5;
            int var8 = var2 - var6;
            this.method_6697(var4).method_6701(var4, var1, var2, var3, var7, var8);
        }

        this.setDragging(true);
        return false;
    }

    public abstract class_1803 method_6697(int i);
}

