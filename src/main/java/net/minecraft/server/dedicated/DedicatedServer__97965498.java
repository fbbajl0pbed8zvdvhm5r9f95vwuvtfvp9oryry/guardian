package net.minecraft.server.dedicated;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class DedicatedServer__97965498 extends Thread {
    DedicatedServer__97965498(DedicatedServer var1, String var2) {
        super(var2);
        this.f_64085925 = var1;
    }

    @Override
    public void run() {
        BufferedReader var1 = new BufferedReader(new InputStreamReader(System.in));

        String var2;
        try {
            while (!this.f_64085925.hasStopped() && this.f_64085925.isRunning() && (var2 = var1.readLine()) != null) {
                this.f_64085925.queueCommand(var2, this.f_64085925);
            }
        } catch (IOException var4) {
            DedicatedServer.getLogger().error("Exception handling console input", var4);
        }
    }
}

