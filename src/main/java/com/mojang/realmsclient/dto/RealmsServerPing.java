package com.mojang.realmsclient.dto;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_0192857;

@Environment(EnvType.CLIENT)
public class RealmsServerPing extends C_0192857 {
    public volatile String nrOfPlayers = "0";
    public volatile String playerList = "";
}

