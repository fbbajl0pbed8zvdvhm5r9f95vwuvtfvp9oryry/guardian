package net.minecraft.server.dedicated;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class DedicatedServer__05307018 extends Thread {
    DedicatedServer__05307018(DedicatedServer var1, String var2) {
        super(var2);
        this.f_35688957 = var1;
        this.setDaemon(true);
        this.start();
    }

    @Override
    public void run() {
        while (true) {
            try {
                Thread.sleep(2147483647L);
            } catch (InterruptedException var2) {
            }
        }
    }
}

