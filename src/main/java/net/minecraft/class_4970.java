package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.stat.Stat;
import net.minecraft.stat.StatTypeProvider;

final class class_4970 implements StatTypeProvider {
    @Environment(EnvType.CLIENT)
    @Override
    public String formatValue(int var1) {
        double var2 = var1 / 100.0;
        double var4 = var2 / 1000.0;
        if (var4 > 0.5) {
            return Stat.getDefaultDecimalFormat().format(var4) + " km";
        } else {
            return var2 > 0.5 ? Stat.getDefaultDecimalFormat().format(var2) + " m" : var1 + " cm";
        }
    }
}

