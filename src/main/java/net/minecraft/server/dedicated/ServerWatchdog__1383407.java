package net.minecraft.server.dedicated;

import java.util.TimerTask;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class ServerWatchdog__1383407 extends TimerTask {
    ServerWatchdog__1383407(ServerWatchdog var1) {
        this.f_5794204 = var1;
    }

    @Override
    public void run() {
        Runtime.getRuntime().halt(1);
    }
}

