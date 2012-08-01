package net.minecraft.stat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface StatTypeProvider {
    @Environment(EnvType.CLIENT)
    String formatValue(int value);
}

