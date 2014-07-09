package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entities__SpawnEggData;

@Environment(EnvType.CLIENT)
class StatsScreen__EntityStatsListWidget extends ListWidget {
    private final List entries;

    public StatsScreen__EntityStatsListWidget(StatsScreen var1, Minecraft var2) {
        super(var2, var1.width, var1.height, 32, var1.height - 64, StatsScreen.m_80641361(var1).fontHeight * 4);
        this.f_08981689 = var1;
        this.entries = Lists.newArrayList();
        this.setRenderSelectionHighlight(false);

        for (Entities__SpawnEggData var4 : Entities.SPAWN_EGG_DATA.values()) {
            if (StatsScreen.m_44330805(var1).get(var4.killEntityStat) > 0 || StatsScreen.m_44330805(var1).get(var4.entityKilledByStat) > 0) {
                this.entries.add(var4);
            }
        }
    }

    @Override
    protected int size() {
        return this.entries.size();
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
        return this.size() * StatsScreen.m_53649556(this.f_08981689).fontHeight * 4;
    }

    @Override
    protected void renderBackground() {
        this.f_08981689.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        Entities__SpawnEggData var7 = (Entities__SpawnEggData)this.entries.get(var1);
        String var8 = I18n.translate("entity." + Entities.getKey(var7.id) + ".name");
        int var9 = StatsScreen.m_44330805(this.f_08981689).get(var7.killEntityStat);
        int var10 = StatsScreen.m_44330805(this.f_08981689).get(var7.entityKilledByStat);
        String var11 = I18n.translate("stat.entityKills", var9, var8);
        String var12 = I18n.translate("stat.entityKilledBy", var8, var10);
        if (var9 == 0) {
            var11 = I18n.translate("stat.entityKills.none", var8);
        }

        if (var10 == 0) {
            var12 = I18n.translate("stat.entityKilledBy.none", var8);
        }

        this.f_08981689.drawString(StatsScreen.m_56167938(this.f_08981689), var8, var2 + 2 - 10, var3 + 1, 16777215);
        this.f_08981689
            .drawString(
                StatsScreen.m_85761210(this.f_08981689),
                var11,
                var2 + 2,
                var3 + 1 + StatsScreen.m_86565080(this.f_08981689).fontHeight,
                var9 == 0 ? 6316128 : 9474192
            );
        this.f_08981689
            .drawString(
                StatsScreen.m_12754094(this.f_08981689),
                var12,
                var2 + 2,
                var3 + 1 + StatsScreen.m_74013740(this.f_08981689).fontHeight * 2,
                var10 == 0 ? 6316128 : 9474192
            );
    }
}

