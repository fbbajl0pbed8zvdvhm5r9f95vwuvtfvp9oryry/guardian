package com.mojang.realmsclient.dto;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;

@Environment(EnvType.CLIENT)
public class RealmsServerPing extends C_41700214 {
    public volatile String f_08977170 = "0";
    public volatile String f_35899672 = "";
}

