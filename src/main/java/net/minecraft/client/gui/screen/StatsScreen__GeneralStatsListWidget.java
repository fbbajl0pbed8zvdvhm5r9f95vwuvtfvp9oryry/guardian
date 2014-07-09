package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;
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
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        Stat var7 = (Stat)Stats.GENERAL.get(var1);
        this.f_53137500
            .drawString(StatsScreen.m_24223308(this.f_53137500), var7.getDecoratedName().getString(), var2 + 2, var3 + 1, var1 % 2 == 0 ? 16777215 : 9474192);
        String var8 = var7.format(StatsScreen.m_44330805(this.f_53137500).get(var7));
        this.f_53137500
            .drawString(
                StatsScreen.m_71603545(this.f_53137500),
                var8,
                var2 + 2 + 213 - StatsScreen.m_95432984(this.f_53137500).getWidth(var8),
                var3 + 1,
                var1 % 2 == 0 ? 16777215 : 9474192
            );
    }
}

