package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;

@Environment(EnvType.CLIENT)
class class_405 extends ListWidget {
    public class_405(StatsScreen var1) {
        super(StatsScreen.method_1097(var1), var1.width, var1.height, 32, var1.height - 64, 10);
        this.field_1336 = var1;
        this.setRenderSelection(false);
    }

    @Override
    protected int getEntryCount() {
        return Stats.GENERAL.size();
    }

    @Override
    protected void method_1057(int var1, boolean var2) {
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return false;
    }

    @Override
    protected int getMaxPosition() {
        return this.getEntryCount() * 10;
    }

    @Override
    protected void renderBackground() {
        this.field_1336.renderBackground();
    }

    @Override
    protected void method_1055(int var1, int var2, int var3, int var4, Tessellator var5) {
        Stat var6 = (Stat)Stats.GENERAL.get(var1);
        this.field_1336
            .drawWithShadow(
                StatsScreen.method_1102(this.field_1336), I18n.method_5933(var6.getStringId()), var2 + 2, var3 + 1, var1 % 2 == 0 ? 16777215 : 9474192
            );
        String var7 = var6.formatValue(StatsScreen.method_1106(this.field_1336).getStatLevel(var6));
        this.field_1336
            .drawWithShadow(
                StatsScreen.method_1107(this.field_1336),
                var7,
                var2 + 2 + 213 - StatsScreen.method_1108(this.field_1336).getStringWidth(var7),
                var3 + 1,
                var1 % 2 == 0 ? 16777215 : 9474192
            );
    }
}

