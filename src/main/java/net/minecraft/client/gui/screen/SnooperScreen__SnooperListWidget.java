package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.vertex.Tesselator;

@Environment(EnvType.CLIENT)
class SnooperScreen__SnooperListWidget extends ListWidget {
    public SnooperScreen__SnooperListWidget(SnooperScreen var1) {
        super(var1.minecraft, var1.width, var1.height, 80, var1.height - 40, var1.textRenderer.fontHeight + 1);
        this.screen = var1;
    }

    @Override
    protected int size() {
        return SnooperScreen.m_81995055(this.screen).size();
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
        this.screen.textRenderer.draw((String)SnooperScreen.m_81995055(this.screen).get(var1), 10, var3, 16777215);
        this.screen.textRenderer.draw((String)SnooperScreen.m_01629650(this.screen).get(var1), 230, var3, 16777215);
    }

    @Override
    protected int getScrollbarPosition() {
        return this.width - 10;
    }
}

