package net.minecraft.server;

import java.util.concurrent.Callable;

public class MinecraftServer__4445819 implements Callable {
    public MinecraftServer__4445819(MinecraftServer var1) {
        this.f_8603226 = var1;
    }

    public String call() {
        String var1 = this.f_8603226.getServerModName();
        return !var1.equals("vanilla") ? "Definitely; '" + var1 + "'" : "Unknown (can't tell)";
    }
}

