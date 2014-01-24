package net.minecraft.client.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class PlayerInfo {
    public final String name;
    private final String nameLowerCase;
    public int ping;

    public PlayerInfo(String var1) {
        this.name = var1;
        this.nameLowerCase = var1.toLowerCase();
    }
}

