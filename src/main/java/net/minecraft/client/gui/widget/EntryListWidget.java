package net.minecraft.client.gui.widget;

import com.google.common.collect.Lists;
import java.util.AbstractList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiEventListener;

@Environment(EnvType.CLIENT)
public abstract class EntryListWidget<E extends EntryListWidget.Entry<E>> extends ListWidget {
    private final List<E> children = new EntryListWidget.EntryList();

    public EntryListWidget(Minecraft minecraft, int i, int j, int k, int l, int m) {
        super(minecraft, i, j, k, l, m);
    }

    @Override
    protected boolean entryClicked(int i, int j, double d, double e) {
        return this.getEntry(i).mouseClicked(d, e, j);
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
        this.getEntry(i).render(this.getRowWidth(), l, m, n, this.isMouseInList(m, n) && this.getEntryAt(m, n) == i, f);
    }

    @Override
    protected void renderEntryOutOfBounds(int i, int j, int k, float f) {
        this.getEntry(i).renderOutOfBounds(f);
    }

    @Override
    public final List<E> getChildren() {
        return this.children;
    }

    protected final void clear() {
        this.children.clear();
    }

    public void m_05038732(E entry) {
        int i = entry.getY() - this.minY - 4 - this.getEntryHeight();
        if (i < 0) {
            this.scroll(i);
        }

        int j = this.maxY - entry.getY() - this.getEntryHeight() - this.getEntryHeight();
        if (j < 0) {
            this.scroll(-j);
        }
    }

    private E getEntry(int i) {
        return this.getChildren().get(i);
    }

    protected final int add(E entry) {
        this.children.add(entry);
        return this.children.size() - 1;
    }

    @Override
    protected final int size() {
        return this.getChildren().size();
    }

    @Environment(EnvType.CLIENT)
    public abstract static class Entry<E extends EntryListWidget.Entry<E>> implements GuiEventListener {
        protected EntryListWidget<E> list;
        protected int index;

        protected EntryListWidget<E> getList() {
            return this.list;
        }

        protected int getIndex() {
            return this.index;
        }

        public int getY() {
            return this.list.minY + 4 - this.list.getScrollAmount() + this.index * this.list.entryHeight + this.list.headerHeight;
        }

        protected int getX() {
            return this.list.minX + this.list.width / 2 - this.list.getRowWidth() / 2 + 2;
        }

        protected void renderOutOfBounds(float f) {
        }

        public abstract void render(int i, int j, int k, int l, boolean bl, float f);

        @Override
        public boolean m_74503738(double d, double e) {
            return this.list.getEntryAt(d, e) == this.index;
        }
    }

    @Environment(EnvType.CLIENT)
    class EntryList extends AbstractList<E> {
        private final List<E> entries = Lists.newArrayList();

        private EntryList() {
        }

        public E get(int i) {
            return this.entries.get(i);
        }

        @Override
        public int size() {
            return this.entries.size();
        }

        public E set(int i, E entry) {
            E entry2 = this.entries.set(i, entry);
            entry.list = EntryListWidget.this;
            entry.index = i;
            return entry2;
        }

        public void add(int i, E entry) {
            this.entries.add(i, entry);
            entry.list = EntryListWidget.this;
            entry.index = i;
            int j = i + 1;

            while (j < this.size()) {
                this.get(j).index = j++;
            }
        }

        public E remove(int i) {
            E entry = this.entries.remove(i);
            int j = i;

            while (j < this.size()) {
                this.get(j).index = j++;
            }

            return entry;
        }
    }
}

