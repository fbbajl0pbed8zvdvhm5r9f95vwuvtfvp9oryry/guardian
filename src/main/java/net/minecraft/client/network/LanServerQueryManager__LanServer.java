package net.minecraft.client.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class LanServerQueryManager__LanServer {
    private String motd;
    private String port;
    private long lastTickTime;

    public LanServerQueryManager__LanServer(String var1, String var2) {
        this.motd = var1;
        this.port = var2;
        this.lastTickTime = Minecraft.getTime();
    }

    public String getMotd() {
        return this.motd;
    }

    public String getPort() {
        return this.port;
    }

    public void tick() {
        this.lastTickTime = Minecraft.getTime();
    }
}

