package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.vertex.Tesselator;

@Environment(EnvType.CLIENT)
public abstract class EntryListWidget extends ListWidget {
    public EntryListWidget(Minecraft var1, int var2, int var3, int var4, int var5, int var6) {
        super(var1, var2, var3, var4, var5, var6);
    }

    @Override
    protected void entryClicked(int var1, boolean var2, int var3, int var4) {
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return false;
    }

    @Override
    protected void renderBackground() {
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5, int var6, int var7) {
        this.getEntry(var1).render(var1, var2, var3, this.getRowWidth(), var4, var5, var6, var7, this.getEntryAt(var6, var7) == var1);
    }

    @Override
    protected void renderEntryOutOfBounds(int var1, int var2, int var3) {
        this.getEntry(var1).renderOutOfBounds(var1, var2, var3);
    }

    public boolean mouseClicked(int var1, int var2, int var3) {
        if (this.isMouseInList(var2)) {
            int var4 = this.getEntryAt(var1, var2);
            if (var4 >= 0) {
                int var5 = this.minX + this.width / 2 - this.getRowWidth() / 2 + 2;
                int var6 = this.minY + 4 - this.getScrollAmount() + var4 * this.entryHeight + this.headerHeight;
                int var7 = var1 - var5;
                int var8 = var2 - var6;
                if (this.getEntry(var4).mouseClicked(var4, var1, var2, var3, var7, var8)) {
                    this.setScrolling(false);
                    return true;
                }
            }
        }

        return false;
    }

    public boolean mouseReleased(int var1, int var2, int var3) {
        for (int var4 = 0; var4 < this.size(); var4++) {
            int var5 = this.minX + this.width / 2 - this.getRowWidth() / 2 + 2;
            int var6 = this.minY + 4 - this.getScrollAmount() + var4 * this.entryHeight + this.headerHeight;
            int var7 = var1 - var5;
            int var8 = var2 - var6;
            this.getEntry(var4).mouseReleased(var4, var1, var2, var3, var7, var8);
        }

        this.setScrolling(true);
        return false;
    }

    public abstract EntryListWidget__Entry getEntry(int i);
}

