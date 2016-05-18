package net.minecraft.client.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class LanServerEntry {
    private final String motd;
    private final String address;
    private long pingTime;

    public LanServerEntry(String string, String string2) {
        this.motd = string;
        this.address = string2;
        this.pingTime = Minecraft.getTime();
    }

    public String getMotd() {
        return this.motd;
    }

    public String getAddress() {
        return this.address;
    }

    public void updatePingTime() {
        this.pingTime = Minecraft.getTime();
    }
}

