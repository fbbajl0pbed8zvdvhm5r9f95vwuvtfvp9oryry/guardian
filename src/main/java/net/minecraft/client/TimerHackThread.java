package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class TimerHackThread extends Thread {
    TimerHackThread(MinecraftClient var1, String var2) {
        super(var2);
        this.field_913 = var1;
    }

    @Override
    public void run() {
        while (this.field_913.running) {
            try {
                Thread.sleep(2147483647L);
            } catch (InterruptedException var2) {
            }
        }
    }
}

