package net.minecraft.client.gui.screen.StatsScreen__ItemStatsListWidget$net.minecraft.client.gui.screen;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.screen.StatsScreen__ItemStatsListWidget;
import net.minecraft.stat.ItemStat;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;

@Environment(EnvType.CLIENT)
class StatsScreen__ItemStatsListWidget__1 implements Comparator<ItemStat> {
    StatsScreen__ItemStatsListWidget__1(StatsScreen__ItemStatsListWidget var1, StatsScreen var2) {
        this.f_0801395 = var1;
        this.f_5869461 = var2;
    }

    public int compare(ItemStat var1, ItemStat var2) {
        int var3 = var1.getItem();
        int var4 = var2.getItem();
        Stat var5 = null;
        Stat var6 = null;
        if (this.f_0801395.selectedTab == 0) {
            var5 = Stats.ITEMS_BROKEN[var3];
            var6 = Stats.ITEMS_BROKEN[var4];
        } else if (this.f_0801395.selectedTab == 1) {
            var5 = Stats.ITEMS_CRAFTED[var3];
            var6 = Stats.ITEMS_CRAFTED[var4];
        } else if (this.f_0801395.selectedTab == 2) {
            var5 = Stats.ITEMS_USED[var3];
            var6 = Stats.ITEMS_USED[var4];
        }

        if (var5 != null || var6 != null) {
            if (var5 == null) {
                return 1;
            }

            if (var6 == null) {
                return -1;
            }

            int var7 = StatsScreen.m_1540510(this.f_0801395.f_2839217).get(var5);
            int var8 = StatsScreen.m_1540510(this.f_0801395.f_2839217).get(var6);
            if (var7 != var8) {
                return (var7 - var8) * this.f_0801395.statSortOrder;
            }
        }

        return var3 - var4;
    }
}

