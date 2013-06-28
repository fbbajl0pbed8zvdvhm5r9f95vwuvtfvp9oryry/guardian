package net.minecraft.client.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public class ServerEntry {
    private String name;
    private String address;
    private long time;

    public ServerEntry(String var1, String var2) {
        this.name = var1;
        this.address = var2;
        this.time = MinecraftClient.getTime();
    }

    public String getName() {
        return this.name;
    }

    public String getAddress() {
        return this.address;
    }

    public void updateTime() {
        this.time = MinecraftClient.getTime();
    }
}

