package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.vertex.Tesselator;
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
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5, int var6, int var7) {
        Entities__SpawnEggData var8 = (Entities__SpawnEggData)this.entries.get(var1);
        String var9 = I18n.translate("entity." + Entities.getKey(var8.id) + ".name");
        int var10 = StatsScreen.m_44330805(this.f_08981689).get(var8.killEntityStat);
        int var11 = StatsScreen.m_44330805(this.f_08981689).get(var8.entityKilledByStat);
        String var12 = I18n.translate("stat.entityKills", var10, var9);
        String var13 = I18n.translate("stat.entityKilledBy", var9, var11);
        if (var10 == 0) {
            var12 = I18n.translate("stat.entityKills.none", var9);
        }

        if (var11 == 0) {
            var13 = I18n.translate("stat.entityKilledBy.none", var9);
        }

        this.f_08981689.drawString(StatsScreen.m_56167938(this.f_08981689), var9, var2 + 2 - 10, var3 + 1, 16777215);
        this.f_08981689
            .drawString(
                StatsScreen.m_85761210(this.f_08981689),
                var12,
                var2 + 2,
                var3 + 1 + StatsScreen.m_86565080(this.f_08981689).fontHeight,
                var10 == 0 ? 6316128 : 9474192
            );
        this.f_08981689
            .drawString(
                StatsScreen.m_12754094(this.f_08981689),
                var13,
                var2 + 2,
                var3 + 1 + StatsScreen.m_74013740(this.f_08981689).fontHeight * 2,
                var11 == 0 ? 6316128 : 9474192
            );
    }
}

