package net.minecraft.client.main;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RunArgs__Game {
    public final boolean demo;
    public final String version;

    public RunArgs__Game(boolean var1, String var2) {
        this.demo = var1;
        this.version = var2;
    }
}

