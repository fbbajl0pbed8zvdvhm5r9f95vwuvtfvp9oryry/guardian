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
        this.f_0258353 = var1;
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
        this.f_0258353.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5, int var6, int var7) {
        Stat var8 = (Stat)Stats.GENERAL.get(var1);
        this.f_0258353
            .drawString(StatsScreen.m_4545999(this.f_0258353), var8.getDecoratedName().getString(), var2 + 2, var3 + 1, var1 % 2 == 0 ? 16777215 : 9474192);
        String var9 = var8.format(StatsScreen.m_1540510(this.f_0258353).get(var8));
        this.f_0258353
            .drawString(
                StatsScreen.m_4103539(this.f_0258353),
                var9,
                var2 + 2 + 213 - StatsScreen.m_7344937(this.f_0258353).getWidth(var9),
                var3 + 1,
                var1 % 2 == 0 ? 16777215 : 9474192
            );
    }
}

