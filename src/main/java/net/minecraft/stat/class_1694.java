package net.minecraft.stat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

final class class_1694 implements StatTypeProvider {
    @Environment(EnvType.CLIENT)
    @Override
    public String formatValue(int var1) {
        return Stat.getDefaultDecimalFormat().format(var1 * 0.1);
    }
}

