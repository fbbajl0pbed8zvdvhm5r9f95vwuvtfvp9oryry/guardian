package net.minecraft.server.dedicated;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class DedicatedServer__0695783 implements Callable {
    DedicatedServer__0695783(DedicatedServer var1) {
        this.f_9792703 = var1;
    }

    public String call() {
        return "Dedicated Server (map_server.txt)";
    }
}

