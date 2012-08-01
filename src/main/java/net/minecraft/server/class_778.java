package net.minecraft.server;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;

@Environment(EnvType.SERVER)
final class class_778 extends WindowAdapter {
    class_778(MinecraftDedicatedServer var1) {
        this.field_2755 = var1;
    }

    @Override
    public void windowClosing(WindowEvent var1) {
        this.field_2755.stopRunning();

        while (!this.field_2755.isStopped()) {
            try {
                Thread.sleep(100L);
            } catch (InterruptedException var3) {
                var3.printStackTrace();
            }
        }

        System.exit(0);
    }
}

