package com.mojang.realmsclient.dto;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;

@Environment(EnvType.CLIENT)
public class RealmsWorldResetDto extends C_41700214 {
    private final String f_73126426;
    private final long f_80482692;
    private final int f_46014448;
    private final boolean f_43279636;

    public RealmsWorldResetDto(String string, long l, int i, boolean bl) {
        this.f_73126426 = string;
        this.f_80482692 = l;
        this.f_46014448 = i;
        this.f_43279636 = bl;
    }
}

