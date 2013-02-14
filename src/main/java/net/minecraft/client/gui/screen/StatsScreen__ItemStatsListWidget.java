package net.minecraft.client.gui.screen;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.StatsScreen__ItemStatsListWidget$net.minecraft.client.gui.screen.StatsScreen__ItemStatsListWidget__1;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.stat.ItemStat;
import net.minecraft.stat.Stats;

@Environment(EnvType.CLIENT)
class StatsScreen__ItemStatsListWidget extends StatsScreen__AbstractStatsListWidget {
    public StatsScreen__ItemStatsListWidget(StatsScreen var1) {
        super(var1);
        this.f_2839217 = var1;
        this.entries = new ArrayList<>();

        for (ItemStat var3 : Stats.USED) {
            boolean var4 = false;
            int var5 = var3.getItem();
            if (StatsScreen.m_1540510(var1).get(var3) > 0) {
                var4 = true;
            } else if (Stats.ITEMS_BROKEN[var5] != null && StatsScreen.m_1540510(var1).get(Stats.ITEMS_BROKEN[var5]) > 0) {
                var4 = true;
            } else if (Stats.ITEMS_CRAFTED[var5] != null && StatsScreen.m_1540510(var1).get(Stats.ITEMS_CRAFTED[var5]) > 0) {
                var4 = true;
            }

            if (var4) {
                this.entries.add(var3);
            }
        }

        this.statComparator = new StatsScreen__ItemStatsListWidget__1(this, var1);
    }

    @Override
    protected void renderHeader(int var1, int var2, Tesselator var3) {
        super.renderHeader(var1, var2, var3);
        if (this.clickedIconId == 0) {
            StatsScreen.m_6827389(this.f_2839217, var1 + 115 - 18 + 1, var2 + 1 + 1, 72, 18);
        } else {
            StatsScreen.m_6827389(this.f_2839217, var1 + 115 - 18, var2 + 1, 72, 18);
        }

        if (this.clickedIconId == 1) {
            StatsScreen.m_6827389(this.f_2839217, var1 + 165 - 18 + 1, var2 + 1 + 1, 18, 18);
        } else {
            StatsScreen.m_6827389(this.f_2839217, var1 + 165 - 18, var2 + 1, 18, 18);
        }

        if (this.clickedIconId == 2) {
            StatsScreen.m_6827389(this.f_2839217, var1 + 215 - 18 + 1, var2 + 1 + 1, 36, 18);
        } else {
            StatsScreen.m_6827389(this.f_2839217, var1 + 215 - 18, var2 + 1, 36, 18);
        }
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5) {
        ItemStat var6 = this.getEntry(var1);
        int var7 = var6.getItem();
        StatsScreen.m_5340343(this.f_2839217, var2 + 40, var3, var7);
        this.renderStat((ItemStat)Stats.ITEMS_BROKEN[var7], var2 + 115, var3, var1 % 2 == 0);
        this.renderStat((ItemStat)Stats.ITEMS_CRAFTED[var7], var2 + 165, var3, var1 % 2 == 0);
        this.renderStat(var6, var2 + 215, var3, var1 % 2 == 0);
    }

    @Override
    protected String getColumnHeader(int var1) {
        if (var1 == 1) {
            return "stat.crafted";
        } else {
            return var1 == 2 ? "stat.used" : "stat.depleted";
        }
    }
}

