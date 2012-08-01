package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class LanServer {
    private String motd;
    private String port;
    private long lastPingTime;

    public LanServer(String var1, String var2) {
        this.motd = var1;
        this.port = var2;
        this.lastPingTime = Minecraft.getTime();
    }

    public String getMotd() {
        return this.motd;
    }

    public String getPort() {
        return this.port;
    }

    public void ping() {
        this.lastPingTime = Minecraft.getTime();
    }
}

