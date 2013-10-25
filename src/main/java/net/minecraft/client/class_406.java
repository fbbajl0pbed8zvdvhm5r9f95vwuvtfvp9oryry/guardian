package net.minecraft.client;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.render.Tessellator;
import net.minecraft.item.Item;
import net.minecraft.stat.CraftingStat;
import net.minecraft.stat.Stats;

@Environment(EnvType.CLIENT)
class class_406 extends class_408 {
    public class_406(StatsScreen var1) {
        super(var1);
        this.field_1337 = var1;
        this.field_1341 = new ArrayList();

        for (CraftingStat var3 : Stats.ITEM) {
            boolean var4 = false;
            int var5 = Item.getRawId(var3.getItem());
            if (StatsScreen.method_1106(var1).getStatLevel(var3) > 0) {
                var4 = true;
            } else if (Stats.BROKEN[var5] != null && StatsScreen.method_1106(var1).getStatLevel(Stats.BROKEN[var5]) > 0) {
                var4 = true;
            } else if (Stats.CRAFTING_STATS[var5] != null && StatsScreen.method_1106(var1).getStatLevel(Stats.CRAFTING_STATS[var5]) > 0) {
                var4 = true;
            }

            if (var4) {
                this.field_1341.add(var3);
            }
        }

        this.field_1342 = new class_407(this, var1);
    }

    @Override
    protected void method_21900(int var1, int var2, Tessellator var3) {
        super.method_21900(var1, var2, var3);
        if (this.field_1340 == 0) {
            StatsScreen.method_1099(this.field_1337, var1 + 115 - 18 + 1, var2 + 1 + 1, 72, 18);
        } else {
            StatsScreen.method_1099(this.field_1337, var1 + 115 - 18, var2 + 1, 72, 18);
        }

        if (this.field_1340 == 1) {
            StatsScreen.method_1099(this.field_1337, var1 + 165 - 18 + 1, var2 + 1 + 1, 18, 18);
        } else {
            StatsScreen.method_1099(this.field_1337, var1 + 165 - 18, var2 + 1, 18, 18);
        }

        if (this.field_1340 == 2) {
            StatsScreen.method_1099(this.field_1337, var1 + 215 - 18 + 1, var2 + 1 + 1, 36, 18);
        } else {
            StatsScreen.method_1099(this.field_1337, var1 + 215 - 18, var2 + 1, 36, 18);
        }
    }

    @Override
    protected void method_21899(int var1, int var2, int var3, int var4, Tessellator var5, int var6, int var7) {
        CraftingStat var8 = this.method_1125(var1);
        Item var9 = var8.getItem();
        StatsScreen.method_1098(this.field_1337, var2 + 40, var3, var9);
        int var10 = Item.getRawId(var9);
        this.method_1123(Stats.BROKEN[var10], var2 + 115, var3, var1 % 2 == 0);
        this.method_1123(Stats.CRAFTING_STATS[var10], var2 + 165, var3, var1 % 2 == 0);
        this.method_1123(var8, var2 + 215, var3, var1 % 2 == 0);
    }

    @Override
    protected String method_1124(int var1) {
        if (var1 == 1) {
            return "stat.crafted";
        } else {
            return var1 == 2 ? "stat.used" : "stat.depleted";
        }
    }
}

