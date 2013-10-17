package net.minecraft.server.dedicated;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class DedicatedServer__38655539 implements Callable {
    DedicatedServer__38655539(DedicatedServer var1) {
        this.f_76641327 = var1;
    }

    public String call() {
        return "Dedicated Server (map_server.txt)";
    }
}

