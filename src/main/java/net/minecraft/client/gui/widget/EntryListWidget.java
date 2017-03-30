package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public abstract class EntryListWidget extends ListWidget {
    public EntryListWidget(Minecraft minecraft, int i, int j, int k, int l, int m) {
        super(minecraft, i, j, k, l, m);
    }

    @Override
    protected void entryClicked(int i, boolean bl, int j, int k) {
    }

    @Override
    protected boolean isEntrySelected(int i) {
        return false;
    }

    @Override
    protected void renderBackground() {
    }

    @Override
    protected void renderEntry(int i, int j, int k, int l, int m, int n, float f) {
        this.getEntry(i).render(i, j, k, this.getRowWidth(), l, m, n, this.isMouseInList(n) && this.getEntryAt(m, n) == i, f);
    }

    @Override
    protected void renderEntryOutOfBounds(int i, int j, int k, float f) {
        this.getEntry(i).renderOutOfBounds(i, j, k, f);
    }

    public boolean mouseClicked(int i, int j, int k) {
        if (this.isMouseInList(j)) {
            int l = this.getEntryAt(i, j);
            if (l >= 0) {
                int m = this.minX + this.width / 2 - this.getRowWidth() / 2 + 2;
                int n = this.minY + 4 - this.getScrollAmount() + l * this.entryHeight + this.headerHeight;
                int o = i - m;
                int p = j - n;
                if (this.getEntry(l).mouseClicked(l, i, j, k, o, p)) {
                    this.setScrolling(false);
                    return true;
                }
            }
        }

        return false;
    }

    public boolean mouseReleased(int i, int j, int k) {
        for (int l = 0; l < this.size(); l++) {
            int m = this.minX + this.width / 2 - this.getRowWidth() / 2 + 2;
            int n = this.minY + 4 - this.getScrollAmount() + l * this.entryHeight + this.headerHeight;
            int o = i - m;
            int p = j - n;
            this.getEntry(l).mouseReleased(l, i, j, k, o, p);
        }

        this.setScrolling(true);
        return false;
    }

    public abstract EntryListWidget.Entry getEntry(int i);

    @Environment(EnvType.CLIENT)
    public interface Entry {
        void renderOutOfBounds(int i, int j, int k, float f);

        void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f);

        boolean mouseClicked(int i, int j, int k, int l, int m, int n);

        void mouseReleased(int i, int j, int k, int l, int m, int n);
    }
}

