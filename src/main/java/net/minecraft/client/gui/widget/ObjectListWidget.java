package net.minecraft.client.gui.widget;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.unmapped.C_5751893;

@Environment(EnvType.CLIENT)
public abstract class ObjectListWidget<E extends ObjectListWidget.Entry<E>> extends EntryListWidget<E> {
    public ObjectListWidget(Minecraft minecraft, int i, int j, int k, int l, int m) {
        super(minecraft, i, j, k, l, m);
    }

    @Override
    protected boolean isSelected(int i) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public abstract static class Entry<E extends ObjectListWidget.Entry<E>> extends EntryListWidget.Entry<E> implements C_5751893 {
        @Nullable
        private GuiEventListener focussed;
        private boolean dragging;

        @Override
        public boolean isDragging() {
            return this.dragging;
        }

        @Override
        public void setDragging(boolean bl) {
            this.dragging = bl;
        }

        @Override
        public void setFocused(@Nullable GuiEventListener guiEventListener) {
            this.focussed = guiEventListener;
        }

        @Nullable
        @Override
        public GuiEventListener getFocused() {
            return this.focussed;
        }

        @Override
        public boolean isPartOfFocusCycle() {
            return true;
        }
    }
}

