package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
class class_4725 extends Thread {
    class_4725(MinecraftClient var1, String var2) {
        super(var2);
        this.field_922 = var1;
    }

    @Override
    public void run() {
        while (this.field_922.running) {
            try {
                Thread.sleep(2147483647L);
            } catch (InterruptedException var2) {
            }
        }
    }
}

