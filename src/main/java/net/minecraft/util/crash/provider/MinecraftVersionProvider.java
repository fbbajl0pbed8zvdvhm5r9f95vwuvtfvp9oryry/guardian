package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReport;

class MinecraftVersionProvider implements Callable {
    MinecraftVersionProvider(CrashReport var1) {
        this.crashReport = var1;
    }

    public String call() {
        return "1.7.10-pre3";
    }
}

