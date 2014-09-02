package net.minecraft;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_406;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.item.Item;
import net.minecraft.stat.CraftingStat;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;

@Environment(EnvType.CLIENT)
class class_4745 implements Comparator {
    class_4745(class_406 var1, StatsScreen var2) {
        this.field_1339 = var1;
        this.field_1338 = var2;
    }

    public int compare(CraftingStat var1, CraftingStat var2) {
        int var3 = Item.getRawId(var1.getItem());
        int var4 = Item.getRawId(var2.getItem());
        Stat var5 = null;
        Stat var6 = null;
        if (this.field_1339.field_1343 == 0) {
            var5 = Stats.BROKEN[var3];
            var6 = Stats.BROKEN[var4];
        } else if (this.field_1339.field_1343 == 1) {
            var5 = Stats.CRAFTING_STATS[var3];
            var6 = Stats.CRAFTING_STATS[var4];
        } else if (this.field_1339.field_1343 == 2) {
            var5 = Stats.USED[var3];
            var6 = Stats.USED[var4];
        }

        if (var5 != null || var6 != null) {
            if (var5 == null) {
                return 1;
            }

            if (var6 == null) {
                return -1;
            }

            int var7 = StatsScreen.method_1106(this.field_1339.field_1337).getStatLevel(var5);
            int var8 = StatsScreen.method_1106(this.field_1339.field_1337).getStatLevel(var6);
            if (var7 != var8) {
                return (var7 - var8) * this.field_1339.field_1344;
            }
        }

        return var3 - var4;
    }
}

