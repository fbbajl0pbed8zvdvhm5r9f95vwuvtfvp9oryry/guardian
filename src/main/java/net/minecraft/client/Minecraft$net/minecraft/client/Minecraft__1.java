package net.minecraft.client.Minecraft$net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class Minecraft__1 extends Thread {
    Minecraft__1(Minecraft var1, String var2) {
        super(var2);
        this.f_0519636 = var1;
    }

    @Override
    public void run() {
        while (this.f_0519636.running) {
            try {
                Thread.sleep(2147483647L);
            } catch (InterruptedException var2) {
            }
        }
    }
}

