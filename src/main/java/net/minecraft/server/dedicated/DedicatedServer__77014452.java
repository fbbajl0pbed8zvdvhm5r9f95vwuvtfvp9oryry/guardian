package net.minecraft.server.dedicated;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class DedicatedServer__77014452 implements Callable {
    DedicatedServer__77014452(DedicatedServer var1) {
        this.f_70340643 = var1;
    }

    public String call() {
        String var1 = this.f_70340643.getServerModName();
        return !var1.equals("vanilla") ? "Definitely; Server brand changed to '" + var1 + "'" : "Unknown (can't tell)";
    }
}

