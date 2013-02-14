package net.minecraft.server;

import java.util.concurrent.Callable;

public class MinecraftServer__6199829 implements Callable<String> {
    public MinecraftServer__6199829(MinecraftServer var1) {
        this.f_0657502 = var1;
    }

    public String call() {
        return MinecraftServer.m_0911164(this.f_0657502).getCount()
            + " / "
            + MinecraftServer.m_0911164(this.f_0657502).getMaxCount()
            + "; "
            + MinecraftServer.m_0911164(this.f_0657502).players;
    }
}

