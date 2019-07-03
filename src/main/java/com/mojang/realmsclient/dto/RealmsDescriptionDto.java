package com.mojang.realmsclient.dto;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_0192857;

@Environment(EnvType.CLIENT)
public class RealmsDescriptionDto extends C_0192857 {
    public String name;
    public String description;

    public RealmsDescriptionDto(String string, String string2) {
        this.name = string;
        this.description = string2;
    }
}

