package net.minecraft.server;

import java.util.concurrent.Callable;

public class MinecraftServer__08098790 implements Callable<String> {
    public MinecraftServer__08098790(MinecraftServer var1) {
        this.f_74816687 = var1;
    }

    public String call() {
        return MinecraftServer.m_96337289(this.f_74816687).getCount()
            + " / "
            + MinecraftServer.m_96337289(this.f_74816687).getMaxCount()
            + "; "
            + MinecraftServer.m_96337289(this.f_74816687).players;
    }
}

