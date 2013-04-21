package net.minecraft.stat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

final class Stat__8242981 implements StatFormatter {
    @Environment(EnvType.CLIENT)
    @Override
    public String format(int var1) {
        return Stat.m_9360021().format(var1 * 0.1);
    }
}

