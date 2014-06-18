package net.minecraft.client.main;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RunArgs__Server {
    public final String ip;
    public final int port;

    public RunArgs__Server(String var1, int var2) {
        this.ip = var1;
        this.port = var2;
    }
}

