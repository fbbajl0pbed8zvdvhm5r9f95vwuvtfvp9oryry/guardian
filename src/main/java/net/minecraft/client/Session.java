package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Session {
    public String username;
    public String id;

    public Session(String var1, String var2) {
        this.username = var1;
        this.id = var2;
    }
}

