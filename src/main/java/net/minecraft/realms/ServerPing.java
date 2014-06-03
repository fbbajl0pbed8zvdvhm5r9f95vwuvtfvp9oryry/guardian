package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ServerPing {
    public volatile String nrOfPlayers = "0";
    public volatile long lastPingSnapshot = 0L;
}

