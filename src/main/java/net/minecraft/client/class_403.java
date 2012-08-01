package net.minecraft.client;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.render.Tessellator;
import net.minecraft.stat.CraftingStat;
import net.minecraft.stat.Stats;

@Environment(EnvType.CLIENT)
class class_403 extends class_408 {
    public class_403(StatsScreen var1) {
        super(var1);
        this.field_1333 = var1;
        this.field_1341 = new ArrayList();

        for (CraftingStat var3 : Stats.MINE) {
            boolean var4 = false;
            int var5 = var3.method_2260();
            if (StatsScreen.method_1106(var1).getStatLevel(var3) > 0) {
                var4 = true;
            } else if (Stats.USED[var5] != null && StatsScreen.method_1106(var1).getStatLevel(Stats.USED[var5]) > 0) {
                var4 = true;
            } else if (Stats.CRAFTING_STATS[var5] != null && StatsScreen.method_1106(var1).getStatLevel(Stats.CRAFTING_STATS[var5]) > 0) {
                var4 = true;
            }

            if (var4) {
                this.field_1341.add(var3);
            }
        }

        this.field_1342 = new class_404(this, var1);
    }

    @Override
    protected void renderHeader(int var1, int var2, Tessellator var3) {
        super.renderHeader(var1, var2, var3);
        if (this.field_1340 == 0) {
            StatsScreen.method_1099(this.field_1333, var1 + 115 - 18 + 1, var2 + 1 + 1, 18, 18);
        } else {
            StatsScreen.method_1099(this.field_1333, var1 + 115 - 18, var2 + 1, 18, 18);
        }

        if (this.field_1340 == 1) {
            StatsScreen.method_1099(this.field_1333, var1 + 165 - 18 + 1, var2 + 1 + 1, 36, 18);
        } else {
            StatsScreen.method_1099(this.field_1333, var1 + 165 - 18, var2 + 1, 36, 18);
        }

        if (this.field_1340 == 2) {
            StatsScreen.method_1099(this.field_1333, var1 + 215 - 18 + 1, var2 + 1 + 1, 54, 18);
        } else {
            StatsScreen.method_1099(this.field_1333, var1 + 215 - 18, var2 + 1, 54, 18);
        }
    }

    @Override
    protected void method_1055(int var1, int var2, int var3, int var4, Tessellator var5) {
        CraftingStat var6 = this.method_1125(var1);
        int var7 = var6.method_2260();
        StatsScreen.method_1098(this.field_1333, var2 + 40, var3, var7);
        this.method_1123((CraftingStat)Stats.CRAFTING_STATS[var7], var2 + 115, var3, var1 % 2 == 0);
        this.method_1123((CraftingStat)Stats.USED[var7], var2 + 165, var3, var1 % 2 == 0);
        this.method_1123(var6, var2 + 215, var3, var1 % 2 == 0);
    }

    @Override
    protected String method_1124(int var1) {
        if (var1 == 0) {
            return "stat.crafted";
        } else {
            return var1 == 1 ? "stat.used" : "stat.mined";
        }
    }
}

