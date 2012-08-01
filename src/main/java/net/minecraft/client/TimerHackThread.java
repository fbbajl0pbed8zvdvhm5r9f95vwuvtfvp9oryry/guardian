package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TimerHackThread extends Thread {
    public TimerHackThread(Minecraft var1, String var2) {
        super(var2);
        this.client = var1;
    }

    @Override
    public void run() {
        while (this.client.running) {
            try {
                Thread.sleep(2147483647L);
            } catch (InterruptedException var2) {
            }
        }
    }
}

