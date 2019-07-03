package com.mojang.realmsclient.dto;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;

@Environment(EnvType.CLIENT)
public class RegionPingResult extends C_41700214 {
    private final String f_86419425;
    private final int f_20643348;

    public RegionPingResult(String string, int i) {
        this.f_86419425 = string;
        this.f_20643348 = i;
    }

    public int m_87695114() {
        return this.f_20643348;
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s --> %.2f ms", this.f_86419425, (float)this.f_20643348);
    }
}

