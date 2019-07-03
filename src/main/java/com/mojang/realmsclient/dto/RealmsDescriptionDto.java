package com.mojang.realmsclient.dto;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;

@Environment(EnvType.CLIENT)
public class RealmsDescriptionDto extends C_41700214 {
    public String f_26252503;
    public String f_78536999;

    public RealmsDescriptionDto(String string, String string2) {
        this.f_26252503 = string;
        this.f_78536999 = string2;
    }
}

