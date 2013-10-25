package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.Tessellator;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;

@Environment(EnvType.CLIENT)
class class_405 extends ListWidget {
    public class_405(StatsScreen var1) {
        super(StatsScreen.method_1097(var1), var1.field_22535, var1.field_22536, 32, var1.field_22536 - 64, 10);
        this.field_1336 = var1;
        this.method_21903(false);
    }

    @Override
    protected int method_21905() {
        return Stats.GENERAL.size();
    }

    @Override
    protected void method_21901(int var1, boolean var2, int var3, int var4) {
    }

    @Override
    protected boolean method_21895(int var1) {
        return false;
    }

    @Override
    protected int method_21914() {
        return this.method_21905() * 10;
    }

    @Override
    protected void method_21894() {
        this.field_1336.method_21946();
    }

    @Override
    protected void method_21899(int var1, int var2, int var3, int var4, Tessellator var5, int var6, int var7) {
        Stat var8 = (Stat)Stats.GENERAL.get(var1);
        this.field_1336
            .method_21884(
                StatsScreen.method_1102(this.field_1336), var8.getText().asUnformattedString(), var2 + 2, var3 + 1, var1 % 2 == 0 ? 16777215 : 9474192
            );
        String var9 = var8.formatValue(StatsScreen.method_1106(this.field_1336).getStatLevel(var8));
        this.field_1336
            .method_21884(
                StatsScreen.method_1107(this.field_1336),
                var9,
                var2 + 2 + 213 - StatsScreen.method_1108(this.field_1336).getStringWidth(var9),
                var3 + 1,
                var1 % 2 == 0 ? 16777215 : 9474192
            );
    }
}

