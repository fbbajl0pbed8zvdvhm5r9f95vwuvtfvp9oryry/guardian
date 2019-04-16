package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget;

@Environment(EnvType.CLIENT)
public abstract class C_08318585<E extends EntryListWidget.Entry<E>> extends EntryListWidget<E> {
    private boolean f_17508169;

    public C_08318585(Minecraft minecraft, int i, int j, int k, int l, int m) {
        super(minecraft, i, j, k, l, m);
    }

    @Override
    public boolean m_92379633(boolean bl) {
        if (!this.f_17508169 && this.size() == 0) {
            return false;
        }

        this.f_17508169 = !this.f_17508169;
        if (this.f_17508169 && this.getSelected() == null && this.size() > 0) {
            this.m_64376010(1);
        } else if (this.f_17508169 && this.getSelected() != null) {
            this.m_64376010(0);
        }

        return this.f_17508169;
    }

    @Environment(EnvType.CLIENT)
    public abstract static class C_95756557<E extends C_08318585.C_95756557<E>> extends EntryListWidget.Entry<E> {
        @Override
        public boolean m_92379633(boolean bl) {
            return false;
        }
    }
}

