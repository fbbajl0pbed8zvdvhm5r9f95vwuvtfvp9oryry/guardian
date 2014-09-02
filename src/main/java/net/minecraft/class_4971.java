package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.stat.Stat;
import net.minecraft.stat.StatTypeProvider;

final class class_4971 implements StatTypeProvider {
    @Environment(EnvType.CLIENT)
    @Override
    public String formatValue(int var1) {
        return Stat.getDefaultDecimalFormat().format(var1 * 0.1);
    }
}

