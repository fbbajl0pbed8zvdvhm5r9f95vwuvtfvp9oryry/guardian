package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;

@Environment(EnvType.CLIENT)
class StatsScreen__GeneralStatsListWidget extends ListWidget {
    public StatsScreen__GeneralStatsListWidget(StatsScreen var1, Minecraft var2) {
        super(var2, var1.width, var1.height, 32, var1.height - 64, 10);
        this.f_53137500 = var1;
        this.setRenderSelectionHighlight(false);
    }

    @Override
    protected int size() {
        return Stats.GENERAL.size();
    }

    @Override
    protected void entryClicked(int var1, boolean var2, int var3, int var4) {
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return false;
    }

    @Override
    protected int getHeight() {
        return this.size() * 10;
    }

    @Override
    protected void renderBackground() {
        this.f_53137500.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5, int var6, int var7) {
        Stat var8 = (Stat)Stats.GENERAL.get(var1);
        this.f_53137500
            .drawString(StatsScreen.m_24223308(this.f_53137500), var8.getDecoratedName().getString(), var2 + 2, var3 + 1, var1 % 2 == 0 ? 16777215 : 9474192);
        String var9 = var8.format(StatsScreen.m_44330805(this.f_53137500).get(var8));
        this.f_53137500
            .drawString(
                StatsScreen.m_71603545(this.f_53137500),
                var9,
                var2 + 2 + 213 - StatsScreen.m_95432984(this.f_53137500).getWidth(var9),
                var3 + 1,
                var1 % 2 == 0 ? 16777215 : 9474192
            );
    }
}

