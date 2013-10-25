package net.minecraft.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;

@Environment(EnvType.SERVER)
class class_2096 extends Thread {
    class_2096(MinecraftDedicatedServer var1, String var2) {
        super(var2);
        this.field_8872 = var1;
    }

    @Override
    public void run() {
        BufferedReader var1 = new BufferedReader(new InputStreamReader(System.in));

        String var2;
        try {
            while (!this.field_8872.isStopped() && this.field_8872.isRunning() && (var2 = var1.readLine()) != null) {
                this.field_8872.enqueueCommand(var2, this.field_8872);
            }
        } catch (IOException var4) {
            MinecraftDedicatedServer.method_8112().error("Exception handling console input", var4);
        }
    }
}

