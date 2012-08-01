package net.minecraft.stat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

final class class_820 implements StatTypeProvider {
    @Environment(EnvType.CLIENT)
    @Override
    public String formatValue(int var1) {
        return Stat.getDefaultNumberFormat().format(var1);
    }
}

