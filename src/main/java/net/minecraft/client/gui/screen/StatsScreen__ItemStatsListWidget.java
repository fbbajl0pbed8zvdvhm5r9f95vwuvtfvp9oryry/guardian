package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.item.Item;
import net.minecraft.stat.ItemStat;
import net.minecraft.stat.Stats;

@Environment(EnvType.CLIENT)
class StatsScreen__ItemStatsListWidget extends StatsScreen__AbstractStatsListWidget {
    public StatsScreen__ItemStatsListWidget(StatsScreen var1, Minecraft var2) {
        super(var1, var2);
        this.f_51360214 = var1;
        this.entries = Lists.newArrayList();

        for (ItemStat var4 : Stats.USED) {
            boolean var5 = false;
            int var6 = Item.getId(var4.getItem());
            if (StatsScreen.m_44330805(var1).get(var4) > 0) {
                var5 = true;
            } else if (Stats.ITEMS_BROKEN[var6] != null && StatsScreen.m_44330805(var1).get(Stats.ITEMS_BROKEN[var6]) > 0) {
                var5 = true;
            } else if (Stats.ITEMS_CRAFTED[var6] != null && StatsScreen.m_44330805(var1).get(Stats.ITEMS_CRAFTED[var6]) > 0) {
                var5 = true;
            }

            if (var5) {
                this.entries.add(var4);
            }
        }

        this.statComparator = new StatsScreen__ItemStatsListWidget__94908875(this, var1);
    }

    @Override
    protected void renderHeader(int var1, int var2, Tesselator var3) {
        super.renderHeader(var1, var2, var3);
        if (this.clickedIconId == 0) {
            StatsScreen.m_89183527(this.f_51360214, var1 + 115 - 18 + 1, var2 + 1 + 1, 72, 18);
        } else {
            StatsScreen.m_89183527(this.f_51360214, var1 + 115 - 18, var2 + 1, 72, 18);
        }

        if (this.clickedIconId == 1) {
            StatsScreen.m_89183527(this.f_51360214, var1 + 165 - 18 + 1, var2 + 1 + 1, 18, 18);
        } else {
            StatsScreen.m_89183527(this.f_51360214, var1 + 165 - 18, var2 + 1, 18, 18);
        }

        if (this.clickedIconId == 2) {
            StatsScreen.m_89183527(this.f_51360214, var1 + 215 - 18 + 1, var2 + 1 + 1, 36, 18);
        } else {
            StatsScreen.m_89183527(this.f_51360214, var1 + 215 - 18, var2 + 1, 36, 18);
        }
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5, int var6, int var7) {
        ItemStat var8 = this.getEntry(var1);
        Item var9 = var8.getItem();
        StatsScreen.m_49463678(this.f_51360214, var2 + 40, var3, var9);
        int var10 = Item.getId(var9);
        this.renderStat(Stats.ITEMS_BROKEN[var10], var2 + 115, var3, var1 % 2 == 0);
        this.renderStat(Stats.ITEMS_CRAFTED[var10], var2 + 165, var3, var1 % 2 == 0);
        this.renderStat(var8, var2 + 215, var3, var1 % 2 == 0);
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

