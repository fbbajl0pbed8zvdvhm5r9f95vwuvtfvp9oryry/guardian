package net.minecraft.stat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

final class Stat__67983403 implements StatFormatter {
    @Environment(EnvType.CLIENT)
    @Override
    public String format(int var1) {
        double var2 = var1 / 100.0;
        double var4 = var2 / 1000.0;
        if (var4 > 0.5) {
            return Stat.m_71029290().format(var4) + " km";
        } else {
            return var2 > 0.5 ? Stat.m_71029290().format(var2) + " m" : var1 + " cm";
        }
    }
}

