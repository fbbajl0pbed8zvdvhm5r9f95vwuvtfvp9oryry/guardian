package net.minecraft.server.dedicated.gui;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.DedicatedServer;

@Environment(EnvType.SERVER)
final class DedicatedServerGui__8050545 extends WindowAdapter {
    DedicatedServerGui__8050545(DedicatedServer var1) {
        this.f_0555831 = var1;
    }

    @Override
    public void windowClosing(WindowEvent var1) {
        this.f_0555831.stop();

        while (!this.f_0555831.hasStopped()) {
            try {
                Thread.sleep(100L);
            } catch (InterruptedException var3) {
                var3.printStackTrace();
            }
        }

        System.exit(0);
    }
}

