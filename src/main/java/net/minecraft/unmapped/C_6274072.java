package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget;

@Environment(EnvType.CLIENT)
public abstract class C_6274072<E extends EntryListWidget.Entry<E>> extends EntryListWidget<E> {
    private boolean inFocus;

    public C_6274072(Minecraft minecraft, int i, int j, int k, int l, int m) {
        super(minecraft, i, j, k, l, m);
    }

    @Override
    public boolean changeFocus(boolean bl) {
        if (!this.inFocus && this.getItemCount() == 0) {
            return false;
        }

        this.inFocus = !this.inFocus;
        if (this.inFocus && this.getSelected() == null && this.getItemCount() > 0) {
            this.moveSelection(1);
        } else if (this.inFocus && this.getSelected() != null) {
            this.moveSelection(0);
        }

        return this.inFocus;
    }

    @Environment(EnvType.CLIENT)
    public abstract static class C_7057267<E extends C_6274072.C_7057267<E>> extends EntryListWidget.Entry<E> {
        @Override
        public boolean changeFocus(boolean bl) {
            return false;
        }
    }
}

