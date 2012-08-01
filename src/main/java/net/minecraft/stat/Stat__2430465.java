package net.minecraft.stat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

final class Stat__2430465 implements StatFormatter {
    @Environment(EnvType.CLIENT)
    @Override
    public String format(int var1) {
        return Stat.m_0669057().format(var1);
    }
}

