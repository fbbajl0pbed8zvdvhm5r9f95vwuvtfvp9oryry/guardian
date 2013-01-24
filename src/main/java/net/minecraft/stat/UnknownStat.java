package net.minecraft.stat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UnknownStat extends Stat {
    public UnknownStat(int var1) {
        super(var1, "Unknown stat");
    }
}

