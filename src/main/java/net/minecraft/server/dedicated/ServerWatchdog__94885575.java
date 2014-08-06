package net.minecraft.server.dedicated;

import java.util.TimerTask;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class ServerWatchdog__94885575 extends TimerTask {
    ServerWatchdog__94885575(ServerWatchdog var1) {
        this.f_42225478 = var1;
    }

    @Override
    public void run() {
        Runtime.getRuntime().halt(1);
    }
}

