package net.minecraft.server.dedicated;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class class_771 extends Thread {
    class_771(MinecraftDedicatedServer var1, String var2) {
        super(var2);
        this.field_2739 = var1;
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

