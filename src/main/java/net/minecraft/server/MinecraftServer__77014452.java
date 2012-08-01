package net.minecraft.server;

import java.util.concurrent.Callable;

public class MinecraftServer__77014452 implements Callable {
    public MinecraftServer__77014452(MinecraftServer var1) {
        this.f_70340643 = var1;
    }

    public String call() {
        String var1 = this.f_70340643.getServerModName();
        return !var1.equals("vanilla") ? "Definitely; '" + var1 + "'" : "Unknown (can't tell)";
    }
}

