package net.minecraft.server.dedicated.gui;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.DedicatedServer;

@Environment(EnvType.SERVER)
final class DedicatedServerGui__02519014 extends WindowAdapter {
    DedicatedServerGui__02519014(DedicatedServer var1) {
        this.f_66262917 = var1;
    }

    @Override
    public void windowClosing(WindowEvent var1) {
        this.f_66262917.stop();

        while (!this.f_66262917.hasStopped()) {
            try {
                Thread.sleep(100L);
            } catch (InterruptedException var3) {
                var3.printStackTrace();
            }
        }

        System.exit(0);
    }
}

