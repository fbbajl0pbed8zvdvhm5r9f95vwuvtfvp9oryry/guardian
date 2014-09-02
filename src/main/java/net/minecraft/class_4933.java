package net.minecraft;

import java.util.TimerTask;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.DedicatedServerWatchdog;

@Environment(EnvType.SERVER)
class class_4933 extends TimerTask {
    class_4933(DedicatedServerWatchdog var1) {
        this.field_11755 = var1;
    }

    @Override
    public void run() {
        Runtime.getRuntime().halt(1);
    }
}

